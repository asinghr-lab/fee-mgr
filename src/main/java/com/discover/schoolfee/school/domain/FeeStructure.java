package com.discover.schoolfee.school.domain;

import com.discover.schoolfee.common.domain.AuditableEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "fee_structures",
       uniqueConstraints = @UniqueConstraint(name = "uk_fee_structure_code", columnNames = "code"))
public class FeeStructure extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String code;

    /** Current display name. Historical versions retain their own name snapshot. */
    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 500)
    private String description;

    protected FeeStructure() {}

    public FeeStructure(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }

    public void updateDescription(String description) { this.description = description; }
    public void updateName(String name) { this.name = name; }
}
