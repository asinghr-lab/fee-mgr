package com.discover.schoolfee.collection.repository;

import com.discover.schoolfee.collection.dto.CollectionListResponses.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface CollectionLedgerRepository extends Repository<com.discover.schoolfee.billing.domain.Invoice, Long> {
    @Query("select coalesce(sum(i.netAmount),0) from com.discover.schoolfee.billing.domain.Invoice i where i.student.id=:studentId and i.status=com.discover.schoolfee.billing.domain.InvoiceStatus.ISSUED")
    BigDecimal sumIssuedNet(@Param("studentId") Long studentId);
    @Query("select new com.discover.schoolfee.collection.dto.CollectionListResponses$LedgerInvoiceRow(i.id,i.invoiceNumber,i.generationDate,i.billingYear,i.billingMonth,i.billingQuarter,i.billingHalf,i.netAmount,coalesce((select sum(a.amount) from com.discover.schoolfee.collection.domain.PaymentAllocation a where a.invoice.id=i.id),0),i.netAmount-coalesce((select sum(a2.amount) from com.discover.schoolfee.collection.domain.PaymentAllocation a2 where a2.invoice.id=i.id),0),str(i.status),i.modifiedAt) from com.discover.schoolfee.billing.domain.Invoice i where i.student.id=:studentId and i.status=com.discover.schoolfee.billing.domain.InvoiceStatus.ISSUED order by i.modifiedAt desc,i.id desc")
    Page<LedgerInvoiceRow> issuedInvoices(@Param("studentId") Long studentId, Pageable pageable);
    @Query("select new com.discover.schoolfee.collection.dto.CollectionListResponses$LedgerPaymentRow(p.id,p.receiptNumber,p.amount,p.paymentDate,p.paymentMethod,coalesce((select sum(a.amount) from com.discover.schoolfee.collection.domain.PaymentAllocation a where a.payment.id=p.id),0),p.amount-coalesce((select sum(a2.amount) from com.discover.schoolfee.collection.domain.PaymentAllocation a2 where a2.payment.id=p.id),0),p.modifiedAt) from com.discover.schoolfee.collection.domain.Payment p where p.student.id=:studentId order by p.modifiedAt desc,p.id desc")
    Page<LedgerPaymentRow> payments(@Param("studentId") Long studentId, Pageable pageable);
    @Query("select new com.discover.schoolfee.collection.dto.CollectionListResponses$LedgerCancelledInvoiceRow(i.id,i.invoiceNumber,i.netAmount,i.generationDate,case when i.replacementInvoice is null then null else i.replacementInvoice.id end,i.modifiedAt) from com.discover.schoolfee.billing.domain.Invoice i where i.student.id=:studentId and i.status=com.discover.schoolfee.billing.domain.InvoiceStatus.CANCELLED order by i.modifiedAt desc,i.id desc")
    Page<LedgerCancelledInvoiceRow> cancelledInvoices(@Param("studentId") Long studentId, Pageable pageable);
    @Query("select new com.discover.schoolfee.collection.dto.CollectionListResponses$YtdComponentRow(i.feeComponentCode,i.feeComponentName,sum(i.amount),sum(i.discountAmount),sum(i.netAmount)) from com.discover.schoolfee.billing.domain.InvoiceItem i where i.invoice.student.id=:studentId and i.invoice.status=com.discover.schoolfee.billing.domain.InvoiceStatus.ISSUED and i.invoice.billingYear=:year group by i.feeComponentCode,i.feeComponentName order by i.feeComponentCode")
    List<YtdComponentRow> ytdComponents(@Param("studentId") Long studentId,@Param("year") Integer year);
    @Query("select g.name from com.discover.schoolfee.billing.domain.Invoice i join i.grade g where i.student.id=:studentId and i.status=com.discover.schoolfee.billing.domain.InvoiceStatus.ISSUED order by i.modifiedAt desc")
    List<String> latestGradeNames(@Param("studentId") Long studentId);
}
