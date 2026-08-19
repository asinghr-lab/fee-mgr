package com.discover.schoolfee.school.domain;

import com.discover.schoolfee.common.domain.AuditableEntity;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="student_enrollments", uniqueConstraints=@UniqueConstraint(name="uk_student_year",columnNames={"student_id","academic_year_id"}))
public class StudentEnrollment extends AuditableEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="student_id",nullable=false) private Student student;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="academic_year_id",nullable=false) private AcademicYear academicYear;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="grade_id",nullable=false) private Grade grade;
    @Column(nullable=false) private LocalDate enrollmentDate;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private EnrollmentStatus status=EnrollmentStatus.ACTIVE;
    protected StudentEnrollment() {}
    public StudentEnrollment(Student student,AcademicYear academicYear,Grade grade,LocalDate enrollmentDate){this.student=student;this.academicYear=academicYear;this.grade=grade;this.enrollmentDate=enrollmentDate;}
    public Long getId(){return id;} public Student getStudent(){return student;} public AcademicYear getAcademicYear(){return academicYear;} public Grade getGrade(){return grade;} public LocalDate getEnrollmentDate(){return enrollmentDate;} public EnrollmentStatus getStatus(){return status;}
    public void update(Grade grade,LocalDate enrollmentDate){this.grade=grade;this.enrollmentDate=enrollmentDate;}
    public void withdraw(){status=EnrollmentStatus.WITHDRAWN;}
}
