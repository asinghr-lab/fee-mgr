package com.discover.schoolfee.billing.dto;
import com.discover.schoolfee.school.domain.FeeFrequency; import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.util.List;
public final class BillingRequests { private BillingRequests(){}
 public record GenerateInvoiceRequest(@NotNull FeeFrequency frequency,@Min(2000) int billingYear,Integer billingMonth,Integer billingQuarter,Integer billingHalf,Long gradeId,String admissionNumber){}
 public record DiscountItemRequest(@NotNull Long invoiceItemId,@NotNull @DecimalMin("0.01") BigDecimal requestedAmount){}
 public record DiscountRequestCreate(@NotNull Long invoiceId,String reason,@NotEmpty List<DiscountItemRequest> items){}
 public record DiscountDecisionItem(Long invoiceItemId,boolean approve){}
 public record DiscountDecisionRequest(@NotNull Long requestId,@NotEmpty List<DiscountDecisionItem> items){}
 public record CancellationRequestCreate(@NotNull Long invoiceId,@NotBlank String reason){}
 public record CancellationDecisionRequest(@NotNull Long requestId,boolean approve){}
 public record ReplacementLinkRequest(@NotNull Long issuedInvoiceId,@NotNull Long cancelledInvoiceId){}
}
