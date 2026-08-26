package com.discover.schoolfee.collection.web;

import com.discover.schoolfee.collection.application.PaymentApplicationService;
import com.discover.schoolfee.collection.domain.PaymentMethod;
import com.discover.schoolfee.collection.dto.CollectionRequests;
import com.discover.schoolfee.collection.dto.CollectionRequests.PaymentAllocationRequest;
import com.discover.schoolfee.collection.dto.CollectionListResponses.PaymentListResponse;
import com.discover.schoolfee.school.application.SchoolApplicationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/ui/collection")
public class CollectionWebController {
    private static final int SIZE=10;
    private final PaymentApplicationService payments;
    private final SchoolApplicationService school;
    public CollectionWebController(PaymentApplicationService payments,SchoolApplicationService school){this.payments=payments;this.school=school;}

    @GetMapping("/payments")
    public String payments(@RequestParam(defaultValue="") String search,@RequestParam(defaultValue="0") int page,Model m){
        m.addAttribute("payments",payments.payments(search,PageRequest.of(Math.max(page,0),SIZE)));
        m.addAttribute("search",search); return "collection/payments";
    }

    @GetMapping("/payments/{id}") public String payment(@PathVariable long id,Model m){var payment=payments.paymentResponse(id);m.addAttribute("payment",payment);m.addAttribute("ledger",payments.ledger(payment.admissionNumber()));return "collection/payment-detail";}

    @GetMapping("/collect")
    public String collect(@RequestParam(required=false) String admissionNumber,Model m){
        m.addAttribute("methods", PaymentMethod.values());
        m.addAttribute("paymentDate", LocalDate.now());
        m.addAttribute("admissionNumber", admissionNumber==null?"":admissionNumber);
        if(admissionNumber!=null&&!admissionNumber.isBlank()){
            try { m.addAttribute("ledger",payments.ledger(admissionNumber)); }
            catch(RuntimeException e){m.addAttribute("error",e.getMessage());}
        }
        return "collection/payment-form";
    }

    @PostMapping("/payments")
    public String create(@RequestParam String admissionNumber,@RequestParam BigDecimal amount,@RequestParam LocalDate paymentDate,
                         @RequestParam PaymentMethod paymentMethod,@RequestParam(required=false) String referenceNumber,
                         @RequestParam(required=false) String remarks,@RequestParam(name="invoiceId",required=false) List<Long> invoiceIds,
                         @RequestParam(name="allocationAmount",required=false) List<BigDecimal> allocationAmounts,RedirectAttributes ra){
    	System.out.println("inside create !!");
        try{
            List<PaymentAllocationRequest> alloc=new ArrayList<>();
            if(invoiceIds!=null&&allocationAmounts!=null) 
            	for(int i=0;i<Math.min(invoiceIds.size(),allocationAmounts.size());i++)
                if(invoiceIds.get(i)!=null&&allocationAmounts.get(i)!=null&&allocationAmounts.get(i).signum()>0) alloc.add(new PaymentAllocationRequest(invoiceIds.get(i),allocationAmounts.get(i)));
            var p=payments.createPayment(new CollectionRequests.PaymentCreateRequest(admissionNumber,amount,paymentDate,paymentMethod,referenceNumber,remarks,alloc));
            ra.addFlashAttribute("success","Payment recorded. Receipt: "+p.getReceiptNumber());
            return "redirect:/ui/collection/payments/"+p.getId();
        }catch(RuntimeException e){ra.addFlashAttribute("error",e.getMessage());return "redirect:/ui/collection/collect?admissionNumber="+admissionNumber;}
    }

    @PostMapping("/payments/{id}/allocations")
    public String allocate(@PathVariable long id,@RequestParam(name="invoiceId") List<Long> invoiceIds,@RequestParam(name="allocationAmount") List<BigDecimal> amounts,RedirectAttributes ra){
    	System.out.println("inside allocate !!");
        try{
            List<PaymentAllocationRequest> req=new ArrayList<>();
            for(int i=0;i<Math.min(invoiceIds.size(),amounts.size());i++) 
            	req.add(new PaymentAllocationRequest(invoiceIds.get(i),amounts.get(i)));
            payments.allocatePayment(new CollectionRequests.AllocatePaymentRequest(id,req));
            ra.addFlashAttribute("success","Payment allocation saved.");
        }catch(RuntimeException e){ra.addFlashAttribute("error",e.getMessage());}
        return "redirect:/ui/collection/payments/"+id;
    }

    @GetMapping("/student-ledger/{admissionNumber}")
    public String ledger(@PathVariable String admissionNumber,Model m){m.addAttribute("ledger",payments.ledger(admissionNumber));return "collection/student-ledger";}
}
