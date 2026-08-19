package com.discover.schoolfee.school.domain;

import com.discover.schoolfee.common.domain.AuditableEntity;
import jakarta.persistence.*;

@Entity
@Table(name="grades", uniqueConstraints=@UniqueConstraint(name="uk_grade_code", columnNames="code"))
public class Grade extends AuditableEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=30) private String code;
    @Column(nullable=false,length=100) private String name;
    @Column(nullable=false) private Integer displayOrder;
    @Column(nullable=false) private boolean active;
    protected Grade() {}
    public Grade(String code,String name,Integer displayOrder,boolean active){this.code=code;this.name=name;this.displayOrder=displayOrder;this.active=active;}
    public Long getId(){return id;} public String getCode(){return code;} public String getName(){return name;} public Integer getDisplayOrder(){return displayOrder;} public boolean isActive(){return active;}
    public void update(String code,String name,Integer displayOrder,boolean active){this.code=code;this.name=name;this.displayOrder=displayOrder;this.active=active;}
}
