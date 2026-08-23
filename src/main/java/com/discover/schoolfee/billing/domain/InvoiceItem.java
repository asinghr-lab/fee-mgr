package com.discover.schoolfee.billing.domain;

import com.discover.schoolfee.school.domain.FeeFrequency;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity @Table(name="invoice_items")
public class InvoiceItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="invoice_id",nullable=false) private Invoice invoice;
 @Column(name="fee_component_id",nullable=false) private Long feeComponentId;
 @Column(name="fee_component_code",nullable=false,length=40) private String feeComponentCode;
 @Column(name="fee_component_name",nullable=false,length=150) private String feeComponentName;
 @Column(name="fee_structure_item_id") private Long feeStructureItemId;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal amount;
 @Column(name="discount_amount",nullable=false,precision=12,scale=2) private BigDecimal discountAmount=BigDecimal.ZERO;
 @Column(name="net_amount",nullable=false,precision=12,scale=2) private BigDecimal netAmount;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private FeeFrequency frequency;
 @Column(nullable=false) private Integer displayOrder;
 protected InvoiceItem(){}
 public InvoiceItem(Invoice invoice,Long componentId,String code,String name,Long structureItemId,BigDecimal amount,FeeFrequency frequency,Integer order){this.invoice=invoice;this.feeComponentId=componentId;this.feeComponentCode=code;this.feeComponentName=name;this.feeStructureItemId=structureItemId;this.amount=amount;this.netAmount=amount;this.frequency=frequency;this.displayOrder=order;}
 public Long getId(){return id;} public Invoice getInvoice(){return invoice;} public Long getFeeComponentId(){return feeComponentId;} public String getFeeComponentCode(){return feeComponentCode;} public String getFeeComponentName(){return feeComponentName;} public Long getFeeStructureItemId(){return feeStructureItemId;} public BigDecimal getAmount(){return amount;} public BigDecimal getDiscountAmount(){return discountAmount;} public BigDecimal getNetAmount(){return netAmount;} public FeeFrequency getFrequency(){return frequency;} public Integer getDisplayOrder(){return displayOrder;}
 public void applyDiscount(BigDecimal d){ if(d.signum()<0 || d.compareTo(amount.subtract(discountAmount))>0) throw new IllegalArgumentException("Discount cannot exceed the remaining item amount."); discountAmount=discountAmount.add(d); netAmount=amount.subtract(discountAmount); }
}
