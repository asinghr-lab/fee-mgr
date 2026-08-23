package com.discover.schoolfee.school.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "fee_structure_items",
       uniqueConstraints = @UniqueConstraint(name = "uk_fee_structure_version_component",
           columnNames = {"fee_structure_version_id", "fee_component_id"}))
public class FeeStructureItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fee_structure_version_id", nullable = false)
    private FeeStructureVersion feeStructureVersion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fee_component_id", nullable = false)
    private FeeComponent feeComponent;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FeeFrequency frequency;

    @Column(nullable = false)
    private Integer displayOrder;

    protected FeeStructureItem() {}

    public FeeStructureItem(FeeStructureVersion version, FeeComponent component,
                            BigDecimal amount, FeeFrequency frequency, int displayOrder) {
        this.feeStructureVersion = version;
        this.feeComponent = component;
        this.amount = amount;
        this.frequency = frequency;
        this.displayOrder = displayOrder;
    }

    public Long getId() { return id; }
    public FeeStructureVersion getFeeStructureVersion() { return feeStructureVersion; }
    public FeeComponent getFeeComponent() { return feeComponent; }
    public BigDecimal getAmount() { return amount; }
    public FeeFrequency getFrequency() { return frequency; }
    public Integer getDisplayOrder() { return displayOrder; }
}
