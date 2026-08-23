package com.discover.schoolfee.school.domain;

import com.discover.schoolfee.common.domain.AuditableEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "fee_structure_versions",
       uniqueConstraints = @UniqueConstraint(name = "uk_fee_structure_version",
           columnNames = {"fee_structure_id", "version_number"}))
public class FeeStructureVersion extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fee_structure_id", nullable = false)
    private FeeStructure feeStructure;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;

    @Column(nullable = false, length = 150)
    private String name;

    protected FeeStructureVersion() {}

    public FeeStructureVersion(int versionNumber, String name, FeeStructure feeStructure) {
        this.versionNumber = versionNumber;
        this.name = name;
        this.feeStructure = feeStructure;
    }

    public Long getId() { return id; }
    public FeeStructure getFeeStructure() { return feeStructure; }
    public Integer getVersionNumber() { return versionNumber; }
    public String getName() { return name; }
}
