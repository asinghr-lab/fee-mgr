package com.discover.schoolfee.collection.dto;

import com.discover.schoolfee.collection.domain.PaymentMethod;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class CollectionRequests { private CollectionRequests(){}
 public record PaymentCreateRequest(@NotBlank String admissionNumber,@NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotNull LocalDate paymentDate,@NotNull PaymentMethod paymentMethod,String referenceNumber,String remarks,
        List<PaymentAllocationRequest> allocations) {}
 public record PaymentAllocationRequest(@NotNull Long invoiceId,@NotNull @DecimalMin("0.01") BigDecimal amount) {}
 public record AllocatePaymentRequest(@NotNull Long paymentId,@NotEmpty List<PaymentAllocationRequest> allocations) {}
}
