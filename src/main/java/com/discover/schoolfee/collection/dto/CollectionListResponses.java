package com.discover.schoolfee.collection.dto;

import com.discover.schoolfee.collection.domain.PaymentMethod;
import java.math.BigDecimal;
import java.time.*;

public final class CollectionListResponses { private CollectionListResponses(){}
 public record PaymentListResponse(Long id,String receiptNumber,Long studentId,String admissionNumber,String studentName,
        BigDecimal amount,LocalDate paymentDate,PaymentMethod paymentMethod,String referenceNumber,LocalDateTime createdAt,LocalDateTime modifiedAt){}
 public record LedgerInvoiceRow(Long id,String invoiceNumber,LocalDate generationDate,Integer billingYear,Integer billingMonth,
        Integer billingQuarter,Integer billingHalf,BigDecimal netAmount,BigDecimal allocatedAmount,BigDecimal outstandingAmount,String status,LocalDateTime modifiedAt){}
 public record LedgerPaymentRow(Long id,String receiptNumber,BigDecimal amount,LocalDate paymentDate,PaymentMethod paymentMethod,BigDecimal allocatedAmount,BigDecimal unallocatedAmount,LocalDateTime modifiedAt){}
 public record LedgerCancelledInvoiceRow(Long id,String invoiceNumber,BigDecimal netAmount,LocalDate generationDate,Long replacementInvoiceId,LocalDateTime modifiedAt){}
 public record YtdComponentRow(String componentCode,String componentName,BigDecimal invoicedAmount,BigDecimal discountAmount,BigDecimal netAmount){}
}
