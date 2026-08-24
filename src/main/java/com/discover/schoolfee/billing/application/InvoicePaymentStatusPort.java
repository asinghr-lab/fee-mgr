package com.discover.schoolfee.billing.application;

import java.math.BigDecimal;

/** Read-only boundary implemented by Collection. Billing does not own payment state. */
public interface InvoicePaymentStatusPort {
    InvoicePaymentStatusPort NO_PAYMENTS = invoiceId -> BigDecimal.ZERO;
    BigDecimal allocatedAmount(Long invoiceId);
    default boolean hasAnyAllocation(Long invoiceId){ return allocatedAmount(invoiceId).signum() > 0; }
}
