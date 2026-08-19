package com.discover.schoolfee.school.domain;

import com.discover.schoolfee.common.domain.AuditableEntity;
import jakarta.persistence.*;

@Entity
@Table(name="fee_components", uniqueConstraints=@UniqueConstraint(name="uk_fee_component_code", columnNames="code"))
public class FeeComponent extends AuditableEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=30) private String code;
    @Column(nullable=false,length=120) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private FeeFrequency frequency;
    @Column(nullable=false) private boolean active;
    protected FeeComponent() {}
    public FeeComponent(String code,String name,FeeFrequency frequency,boolean active){this.code=code;this.name=name;this.frequency=frequency;this.active=active;}
    public Long getId(){return id;} public String getCode(){return code;} public String getName(){return name;} public FeeFrequency getFrequency(){return frequency;} public boolean isActive(){return active;}
    public void update(String code,String name,FeeFrequency frequency,boolean active){this.code=code;this.name=name;this.frequency=frequency;this.active=active;}
}
