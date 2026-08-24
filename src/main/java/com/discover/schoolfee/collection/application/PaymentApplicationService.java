package com.discover.schoolfee.collection.application;

import com.discover.schoolfee.billing.application.InvoicePaymentStatusPort;
import com.discover.schoolfee.billing.domain.*;
import com.discover.schoolfee.billing.repository.InvoiceRepository;
import com.discover.schoolfee.collection.domain.*;
import com.discover.schoolfee.collection.dto.*;
import com.discover.schoolfee.collection.dto.CollectionListResponses.*;
import com.discover.schoolfee.collection.dto.CollectionResponses.*;
import com.discover.schoolfee.collection.repository.*;
import com.discover.schoolfee.school.domain.Student;
import com.discover.schoolfee.school.repository.StudentRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.TextStyle;
import java.util.*;

@Service
@Transactional
public class PaymentApplicationService implements InvoicePaymentStatusPort {
    private final PaymentRepository payments;
    private final PaymentAllocationRepository allocations;
    private final ReceiptSequenceRepository sequences;
    private final InvoiceRepository invoices;
    private final StudentRepository students;
    private final CollectionLedgerRepository ledgerQueries;

    public PaymentApplicationService(PaymentRepository payments, PaymentAllocationRepository allocations,
            ReceiptSequenceRepository sequences, InvoiceRepository invoices, StudentRepository students, CollectionLedgerRepository ledgerQueries){
        this.payments=payments; this.allocations=allocations; this.sequences=sequences; this.invoices=invoices; this.students=students; this.ledgerQueries=ledgerQueries;
    }

    @Override @Transactional(readOnly=true)
    public BigDecimal allocatedAmount(Long invoiceId){ return allocations.sumForInvoice(invoiceId); }

    public Page<PaymentListResponse> payments(String search, Pageable pageable){
        return payments.search(normalize(search), pageable);
    }

    @Transactional(readOnly=true)
    public PaymentResponse paymentResponse(long id){
        Payment p=payment(id); BigDecimal allocated=allocations.sumForPayment(id);
        return new PaymentResponse(p.getId(),p.getReceiptNumber(),p.getStudent().getId(),p.getStudent().getAdmissionNumber(),
            studentName(p.getStudent()),p.getAmount(),p.getPaymentDate(),p.getPaymentMethod(),p.getReferenceNumber(),p.getRemarks(),
            allocated,p.getAmount().subtract(allocated),allocations.findResponsesForPayment(id),p.getCreatedAt());
    }

    public Payment createPayment(CollectionRequests.PaymentCreateRequest r){
        Student student=students.findByAdmissionNumber(r.admissionNumber().trim())
                .orElseThrow(()->new CollectionExceptions.NotFound("Student not found: "+r.admissionNumber()));
        if(student.getStatus()!=com.discover.schoolfee.school.domain.StudentStatus.ACTIVE)
            throw new CollectionExceptions.Conflict("Payment cannot be recorded for an inactive student.");
        validateAllocations(r.allocations());
        LocalDateTime now=LocalDateTime.now();
        String receipt=nextReceiptNumber(now);
        Payment p=payments.save(new Payment(receipt,student,r.amount(),r.paymentDate(),r.paymentMethod(),r.referenceNumber(),r.remarks()));
        if(r.allocations()!=null) allocateInternal(p,r.allocations());
        return p;
    }

    public Payment allocatePayment(CollectionRequests.AllocatePaymentRequest r){
        Payment p=payment(r.paymentId());
        validateAllocations(r.allocations());
        allocateInternal(p,r.allocations());
        return p;
    }

    private void allocateInternal(Payment p,List<CollectionRequests.PaymentAllocationRequest> reqs){
        BigDecimal already=allocations.sumForPayment(p.getId());
        BigDecimal requested=reqs.stream().map(CollectionRequests.PaymentAllocationRequest::amount).reduce(BigDecimal.ZERO,BigDecimal::add);
        if(already.add(requested).compareTo(p.getAmount())>0)
            throw new CollectionExceptions.Conflict("Payment allocation cannot exceed payment amount.");
        Set<Long> seen=new HashSet<>();
        for(var r:reqs){
            if(!seen.add(r.invoiceId())) throw new CollectionExceptions.Conflict("An invoice can appear only once in an allocation request.");
            Invoice i=invoices.findById(r.invoiceId()).orElseThrow(()->new CollectionExceptions.NotFound("Invoice not found: "+r.invoiceId()));
            if(i.getStatus()!=InvoiceStatus.ISSUED) throw new CollectionExceptions.Conflict("Only ISSUED invoices can receive payment allocations.");
            if(!i.getStudent().getId().equals(p.getStudent().getId())) throw new CollectionExceptions.Conflict("Invoice belongs to a different student.");
            BigDecimal current=allocations.sumForInvoice(i.getId());
            BigDecimal outstanding=i.getNetAmount().subtract(current);
            if(r.amount().compareTo(outstanding)>0) throw new CollectionExceptions.Conflict("Allocation exceeds invoice outstanding amount for "+i.getInvoiceNumber());
            var existing = allocations.findByPaymentIdAndInvoiceId(p.getId(), i.getId());
            if (existing.isPresent()) existing.get().increase(r.amount());
            else allocations.save(new PaymentAllocation(p,i,r.amount()));
        }
    }

    private void validateAllocations(List<CollectionRequests.PaymentAllocationRequest> reqs){
        if(reqs==null) return;
        for(var r:reqs) if(r.amount()==null || r.amount().signum()<=0) throw new CollectionExceptions.Conflict("Allocation amount must be positive.");
    }

    @Transactional(readOnly=true)
    public StudentLedgerResponse ledger(String admissionNumber){
        Student s=students.findByAdmissionNumber(admissionNumber.trim()).orElseThrow(()->new CollectionExceptions.NotFound("Student not found: "+admissionNumber));
        BigDecimal received=payments.sumReceived(s.getId());
        BigDecimal allocated=payments.sumAllocated(s.getId());
        BigDecimal issued=ledgerQueries.sumIssuedNet(s.getId());
        BigDecimal surplus=received.subtract(issued).max(BigDecimal.ZERO);
        BigDecimal due=issued.subtract(received).max(BigDecimal.ZERO);
        BigDecimal pending=received.subtract(allocated).max(BigDecimal.ZERO);
        List<LedgerInvoiceRow> issuedRows=ledgerQueries.issuedInvoices(s.getId(),PageRequest.of(0,10)).getContent();
        List<LedgerPaymentRow> paymentRows=ledgerQueries.payments(s.getId(),PageRequest.of(0,10)).getContent();
        List<LedgerCancelledInvoiceRow> cancelled=ledgerQueries.cancelledInvoices(s.getId(),PageRequest.of(0,10)).getContent();
        int year=LocalDate.now().getYear();
        List<CollectionListResponses.YtdComponentRow> ytd=ledgerQueries.ytdComponents(s.getId(),year);
        String grade=ledgerQueries.latestGradeNames(s.getId()).stream().findFirst().orElse("");
        return new StudentLedgerResponse(s.getId(),s.getAdmissionNumber(),studentName(s),grade,
            new LedgerSummary(issued,received,allocated,surplus,due,pending),issuedRows,paymentRows,cancelled,ytd);
    }

    public Payment payment(long id){return payments.findById(id).orElseThrow(()->new CollectionExceptions.NotFound("Payment not found: "+id));}
    private String nextReceiptNumber(LocalDateTime now){
        int year=now.getYear(), month=now.getMonthValue();
        ReceiptSequence seq=sequences.findForUpdate(year,month).orElseGet(()->sequences.saveAndFlush(new ReceiptSequence(year,month)));
        long n=seq.consume(); sequences.save(seq);
        String mon=now.getMonth().getDisplayName(TextStyle.SHORT,Locale.ENGLISH).toUpperCase(Locale.ENGLISH);
        return String.format("REC-%d-%s-%06d",year,mon,n);
    }
    private String normalize(String v){return v==null||v.isBlank()?null:v.trim();}
    private String studentName(Student s){return (s.getFirstName()+" "+(s.getLastName()==null?"":s.getLastName())).trim();}
}
