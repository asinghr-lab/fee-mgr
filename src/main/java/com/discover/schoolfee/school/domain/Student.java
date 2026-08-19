package com.discover.schoolfee.school.domain;

import com.discover.schoolfee.common.domain.AuditableEntity;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="students", uniqueConstraints=@UniqueConstraint(name="uk_student_admission_number",columnNames="admission_number"))
public class Student extends AuditableEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="admission_number",nullable=false,length=50) private String admissionNumber;
    @Column(nullable=false,length=100) private String firstName;
    @Column(length=100) private String lastName;
    @Column(length=100) private String fatherName;
    @Column(length=100) private String motherName;
    private LocalDate dateOfBirth;
    @Column(length=20) private String gender;
    @Column(length=20) private String mobileNumber;
    @Column(length=255) private String addressLine1;
    @Column(length=255) private String addressLine2;
    @Column(length=100) private String city;
    @Column(length=100) private String state;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private StudentStatus status=StudentStatus.ACTIVE;
    protected Student() {}
    public Student(String admissionNumber,String firstName,String lastName,String fatherName,String motherName,LocalDate dateOfBirth,String gender,String mobileNumber,String addressLine1,String addressLine2,String city,String state){this.admissionNumber=admissionNumber;this.firstName=firstName;this.lastName=lastName;this.fatherName=fatherName;this.motherName=motherName;this.dateOfBirth=dateOfBirth;this.gender=gender;this.mobileNumber=mobileNumber;this.addressLine1=addressLine1;this.addressLine2=addressLine2;this.city=city;this.state=state;}
    public Long getId(){return id;} public String getAdmissionNumber(){return admissionNumber;} public String getFirstName(){return firstName;} public String getLastName(){return lastName;} public String getFatherName(){return fatherName;} public String getMotherName(){return motherName;} public LocalDate getDateOfBirth(){return dateOfBirth;} public String getGender(){return gender;} public String getMobileNumber(){return mobileNumber;} public String getAddressLine1(){return addressLine1;} public String getAddressLine2(){return addressLine2;} public String getCity(){return city;} public String getState(){return state;} public StudentStatus getStatus(){return status;}
    public void update(String admissionNumber,String firstName,String lastName,String fatherName,String motherName,LocalDate dateOfBirth,String gender,String mobileNumber,String addressLine1,String addressLine2,String city,String state){this.admissionNumber=admissionNumber;this.firstName=firstName;this.lastName=lastName;this.fatherName=fatherName;this.motherName=motherName;this.dateOfBirth=dateOfBirth;this.gender=gender;this.mobileNumber=mobileNumber;this.addressLine1=addressLine1;this.addressLine2=addressLine2;this.city=city;this.state=state;}
    public void deactivate(){status=StudentStatus.INACTIVE;} public void activate(){status=StudentStatus.ACTIVE;}
}
