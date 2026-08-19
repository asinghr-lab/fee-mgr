package com.discover.schoolfee.school.domain;

import com.discover.schoolfee.common.domain.AuditableEntity;
import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name="fee_structures", uniqueConstraints=@UniqueConstraint(name="uk_fee_structure_year_grade", columnNames={"academic_year_id","grade_id"}))
public class FeeStructure extends AuditableEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="academic_year_id",nullable=false) private AcademicYear academicYear;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="grade_id",nullable=false) private Grade grade;
    @Column(nullable=false,length=120) private String name;
    @Column(nullable=false) private boolean active;
    @OneToMany(mappedBy="feeStructure",cascade=CascadeType.ALL,orphanRemoval=true) private List<FeeStructureItem> items=new ArrayList<>();
    protected FeeStructure() {}
    public FeeStructure(AcademicYear academicYear,Grade grade,String name,boolean active){this.academicYear=academicYear;this.grade=grade;this.name=name;this.active=active;}
    public Long getId(){return id;} public AcademicYear getAcademicYear(){return academicYear;} public Grade getGrade(){return grade;} public String getName(){return name;} public boolean isActive(){return active;} public List<FeeStructureItem> getItems(){return items;}
    public void update(AcademicYear academicYear, Grade grade, String name, boolean active){this.academicYear=academicYear;this.grade=grade;this.name=name;this.active=active;}
    public void addItem(FeeComponent component,java.math.BigDecimal amount,boolean discountAllowed){items.add(new FeeStructureItem(this,component,amount,discountAllowed));}
    public void clearItems(){items.clear();}
}
