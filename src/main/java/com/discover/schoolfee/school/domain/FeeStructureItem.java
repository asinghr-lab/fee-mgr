package com.discover.schoolfee.school.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="fee_structure_items", uniqueConstraints=@UniqueConstraint(name="uk_fee_structure_component", columnNames={"fee_structure_id","fee_component_id"}))
public class FeeStructureItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="fee_structure_id",nullable=false) private FeeStructure feeStructure;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="fee_component_id",nullable=false) private FeeComponent feeComponent;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal amount;
    @Column(nullable=false) private boolean discountAllowed;
    protected FeeStructureItem() {}
    public FeeStructureItem(FeeStructure feeStructure,FeeComponent feeComponent,BigDecimal amount,boolean discountAllowed){this.feeStructure=feeStructure;this.feeComponent=feeComponent;this.amount=amount;this.discountAllowed=discountAllowed;}
    public Long getId(){return id;} public FeeStructure getFeeStructure(){return feeStructure;} public FeeComponent getFeeComponent(){return feeComponent;} public BigDecimal getAmount(){return amount;} public boolean isDiscountAllowed(){return discountAllowed;}
}
