package com.discover.schoolfee.school.domain;

import com.discover.schoolfee.common.domain.AuditableEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "fee_components",
       uniqueConstraints = @UniqueConstraint(name = "uk_fee_component_code", columnNames = "code"))
public class FeeComponent extends AuditableEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private boolean active;

    protected FeeComponent() {}

    public FeeComponent(String code, String name, String description, boolean active) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.active = active;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isActive() { return active; }

    /** Code and name are immutable. Description and active state may change. */
    public void updateDetails(String description, boolean active) {
        this.description = description;
        this.active = active;
    }
}
