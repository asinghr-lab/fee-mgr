package com.discover.schoolfee.collection.domain;

import com.discover.schoolfee.billing.domain.Invoice;
import com.discover.schoolfee.common.domain.AuditableEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="payment_allocations", indexes={
        @Index(name="idx_allocation_payment", columnList="payment_id"),
        @Index(name="idx_allocation_invoice", columnList="invoice_id")
}, uniqueConstraints=@UniqueConstraint(name="uk_payment_invoice", columnNames={"payment_id","invoice_id"}))
public class PaymentAllocation extends AuditableEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="payment_id", nullable=false)
    private Payment payment;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="invoice_id", nullable=false)
    private Invoice invoice;
    @Column(nullable=false, precision=12, scale=2) private BigDecimal amount;

    protected PaymentAllocation() {}
    public PaymentAllocation(Payment payment, Invoice invoice, BigDecimal amount){this.payment=payment;this.invoice=invoice;this.amount=amount;}
    public void increase(BigDecimal additional){ if(additional==null||additional.signum()<=0) throw new IllegalArgumentException("Allocation amount must be positive."); amount=amount.add(additional); }
    public Long getId(){return id;} public Payment getPayment(){return payment;}
    public Invoice getInvoice(){return invoice;} public BigDecimal getAmount(){return amount;}
}
