package com.discover.schoolfee.collection.repository;

import com.discover.schoolfee.collection.domain.PaymentAllocation;
import com.discover.schoolfee.collection.dto.CollectionResponses.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.*;

public interface PaymentAllocationRepository extends JpaRepository<PaymentAllocation,Long> {
    @Query("select coalesce(sum(a.amount),0) from PaymentAllocation a where a.invoice.id=:invoiceId")
    BigDecimal sumForInvoice(@Param("invoiceId") Long invoiceId);
    @Query("select coalesce(sum(a.amount),0) from PaymentAllocation a where a.payment.id=:paymentId")
    BigDecimal sumForPayment(@Param("paymentId") Long paymentId);
    java.util.Optional<PaymentAllocation> findByPaymentIdAndInvoiceId(Long paymentId,Long invoiceId);
    @Query("select coalesce(sum(a.amount),0) from PaymentAllocation a where a.payment.student.id=:studentId")
    BigDecimal sumAllocatedForStudent(@Param("studentId") Long studentId);
    @Query("select new com.discover.schoolfee.collection.dto.CollectionResponses$PaymentAllocationResponse(a.id,a.payment.id,a.payment.receiptNumber,a.invoice.id,a.invoice.invoiceNumber,a.amount) from PaymentAllocation a where a.payment.id=:paymentId order by a.id asc")
    List<PaymentAllocationResponse> findResponsesForPayment(@Param("paymentId") Long paymentId);
    @Query("select new com.discover.schoolfee.collection.dto.CollectionResponses$PaymentAllocationResponse(a.id,a.payment.id,a.payment.receiptNumber,a.invoice.id,a.invoice.invoiceNumber,a.amount) from PaymentAllocation a where a.invoice.id=:invoiceId order by a.id asc")
    List<PaymentAllocationResponse> findResponsesForInvoice(@Param("invoiceId") Long invoiceId);
}
