package com.discover.schoolfee.collection.dto;

import com.discover.schoolfee.collection.domain.PaymentMethod;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

public final class CollectionResponses { private CollectionResponses(){}
 public record PaymentAllocationResponse(Long id,Long paymentId,String receiptNumber,Long invoiceId,String invoiceNumber,BigDecimal amount){}
 public record PaymentResponse(Long id,String receiptNumber,Long studentId,String admissionNumber,String studentName,BigDecimal amount,
        LocalDate paymentDate,PaymentMethod paymentMethod,String referenceNumber,String remarks,BigDecimal allocatedAmount,
        BigDecimal unallocatedAmount,List<PaymentAllocationResponse> allocations,LocalDateTime createdAt){}
 public record LedgerSummary(BigDecimal invoicesIssued,BigDecimal paymentsReceived,BigDecimal paymentsAllocated,
        BigDecimal ledgerSurplus,BigDecimal ledgerDue,BigDecimal allocationPending){}
 public record StudentLedgerResponse(Long studentId,String admissionNumber,String studentName,String grade,LedgerSummary summary,
        List<CollectionListResponses.LedgerInvoiceRow> issuedInvoices,List<CollectionListResponses.LedgerPaymentRow> payments,
        List<CollectionListResponses.LedgerCancelledInvoiceRow> cancelledInvoices,List<CollectionListResponses.YtdComponentRow> ytdComponents){}
}
