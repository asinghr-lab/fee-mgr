package com.discover.schoolfee.billing.dto;
import com.discover.schoolfee.billing.domain.*; import com.discover.schoolfee.school.domain.FeeFrequency; import java.math.BigDecimal; import java.time.*; import java.util.List;
public final class BillingResponses { private BillingResponses(){}
 public record InvoiceItemResponse(Long id,Long componentId,String componentCode,String componentName,BigDecimal amount,BigDecimal discountAmount,BigDecimal netAmount,FeeFrequency frequency,Integer displayOrder){}
 public record DiscountRequestItemResponse(Long id,Long invoiceItemId,String componentName,BigDecimal requestedAmount,BigDecimal approvedAmount,DiscountItemStatus status){}
 public record DiscountRequestResponse(Long id,RequestStatus status,String reason,String createdBy,LocalDateTime createdAt,String approvedBy,LocalDateTime approvedAt,List<DiscountRequestItemResponse> items){}
 public record CancellationRequestResponse(Long id,CancellationStatus status,String reason,String createdBy,LocalDateTime createdAt,String approvedBy,LocalDateTime approvedAt){}
 public record InvoiceResponse(Long id,String invoiceNumber,Long studentId,String admissionNumber,String studentName,String grade,String academicYear,String feeStructureCode,String feeStructureName,Integer feeStructureVersion,FeeFrequency frequency,Integer billingYear,Integer billingMonth,Integer billingQuarter,Integer billingHalf,LocalDate generationDate,InvoiceStatus status,BigDecimal grossAmount,BigDecimal discountAmount,BigDecimal netAmount,Long replacementForInvoiceId,List<InvoiceItemResponse> items,DiscountRequestResponse discountRequest,List<CancellationRequestResponse> cancellationRequests){}
}
