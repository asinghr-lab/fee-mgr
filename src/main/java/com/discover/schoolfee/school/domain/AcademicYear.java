package com.discover.schoolfee.school.domain;

import com.discover.schoolfee.common.domain.AuditableEntity;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="academic_years", uniqueConstraints=@UniqueConstraint(name="uk_academic_year_code", columnNames="code"))
public class AcademicYear extends AuditableEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=20) private String code;
    @Column(nullable=false,length=100) private String name;
    @Column(nullable=false) private LocalDate startDate;
    @Column(nullable=false) private LocalDate endDate;
    @Column(nullable=false) private boolean active;
    protected AcademicYear() {}
    public AcademicYear(String code,String name,LocalDate startDate,LocalDate endDate,boolean active){this.code=code;this.name=name;this.startDate=startDate;this.endDate=endDate;this.active=active;}
    public Long getId(){return id;} public String getCode(){return code;} public String getName(){return name;} public LocalDate getStartDate(){return startDate;} public LocalDate getEndDate(){return endDate;} public boolean isActive(){return active;}
    public void update(String code,String name,LocalDate startDate,LocalDate endDate,boolean active){this.code=code;this.name=name;this.startDate=startDate;this.endDate=endDate;this.active=active;}
}
