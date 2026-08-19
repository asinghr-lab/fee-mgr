package com.discover.schoolfee.school.application;

import com.discover.schoolfee.school.api.SchoolRequests.*;
import com.discover.schoolfee.school.domain.*;
import com.discover.schoolfee.school.infrastructure.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional
public class SchoolApplicationService {
 private final AcademicYearRepository years; private final GradeRepository grades; private final FeeComponentRepository components; private final FeeStructureRepository structures; private final StudentRepository students; private final StudentEnrollmentRepository enrollments;
 public SchoolApplicationService(AcademicYearRepository years,GradeRepository grades,FeeComponentRepository components,FeeStructureRepository structures,StudentRepository students,StudentEnrollmentRepository enrollments){this.years=years;this.grades=grades;this.components=components;this.structures=structures;this.students=students;this.enrollments=enrollments;}
 public List<AcademicYear> years(){return years.findAllByOrderByStartDateDesc();}
 public AcademicYear createYear(AcademicYearRequest r){if(years.findByCode(r.code()).isPresent())throw new SchoolExceptions.Duplicate("Academic year code already exists: "+r.code());return years.save(new AcademicYear(r.code(),r.name(),r.startDate(),r.endDate(),r.active()));}
 public AcademicYear year(long id){return years.findById(id).orElseThrow(()->new SchoolExceptions.NotFound("Academic year not found: "+id));}
 public void updateYear(long id,AcademicYearRequest r){AcademicYear y=year(id);years.findByCode(r.code()).filter(x->!x.getId().equals(id)).ifPresent(x->{throw new SchoolExceptions.Duplicate("Academic year code already exists: "+r.code());});y.update(r.code(),r.name(),r.startDate(),r.endDate(),r.active());}
 public List<Grade> grades(){return grades.findAllByOrderByDisplayOrderAscNameAsc();}
 public Grade createGrade(GradeRequest r){if(grades.findByCode(r.code()).isPresent())throw new SchoolExceptions.Duplicate("Grade code already exists: "+r.code());return grades.save(new Grade(r.code(),r.name(),r.displayOrder(),r.active()));}
 public Grade grade(long id){return grades.findById(id).orElseThrow(()->new SchoolExceptions.NotFound("Grade not found: "+id));}
 public void updateGrade(long id,GradeRequest r){Grade g=grade(id);grades.findByCode(r.code()).filter(x->!x.getId().equals(id)).ifPresent(x->{throw new SchoolExceptions.Duplicate("Grade code already exists: "+r.code());});g.update(r.code(),r.name(),r.displayOrder(),r.active());}
 public List<FeeComponent> components(){return components.findAllByOrderByNameAsc();}
 public FeeComponent createComponent(FeeComponentRequest r){if(components.findByCode(r.code()).isPresent())throw new SchoolExceptions.Duplicate("Fee component code already exists: "+r.code());return components.save(new FeeComponent(r.code(),r.name(),r.frequency(),r.active()));}
 public FeeComponent component(long id){return components.findById(id).orElseThrow(()->new SchoolExceptions.NotFound("Fee component not found: "+id));}
 public void updateComponent(long id,FeeComponentRequest r){FeeComponent c=component(id);components.findByCode(r.code()).filter(x->!x.getId().equals(id)).ifPresent(x->{throw new SchoolExceptions.Duplicate("Fee component code already exists: "+r.code());});c.update(r.code(),r.name(),r.frequency(),r.active());}
 public List<FeeStructure> structures(){return structures.findAllByOrderByIdDesc();}
 public FeeStructure structure(long id){return structures.findWithItemsById(id).orElseThrow(()->new SchoolExceptions.NotFound("Fee structure not found: "+id));}
 public FeeStructure saveStructure(FeeStructureRequest r){years.findById(r.academicYearId()).orElseThrow(()->new SchoolExceptions.NotFound("Academic year not found"));grades.findById(r.gradeId()).orElseThrow(()->new SchoolExceptions.NotFound("Grade not found"));if(structures.findByAcademicYearIdAndGradeId(r.academicYearId(),r.gradeId()).isPresent())throw new SchoolExceptions.Duplicate("Fee structure already exists for selected academic year and grade");FeeStructure s=new FeeStructure(year(r.academicYearId()),grade(r.gradeId()),r.name(),r.active());addItems(s,r.items());return structures.save(s);}
 public void updateStructure(long id,FeeStructureRequest r){FeeStructure s=structure(id);if(!s.getAcademicYear().getId().equals(r.academicYearId())||!s.getGrade().getId().equals(r.gradeId())){structures.findByAcademicYearIdAndGradeId(r.academicYearId(),r.gradeId()).filter(x->!x.getId().equals(id)).ifPresent(x->{throw new SchoolExceptions.Duplicate("Fee structure already exists for selected academic year and grade");});}s.update(year(r.academicYearId()),grade(r.gradeId()),r.name(),r.active());s.clearItems();addItems(s,r.items());}
 private void addItems(FeeStructure s,List<FeeItemRequest> items){Set<Long> seen=new HashSet<>();for(FeeItemRequest i:items){if(!seen.add(i.componentId()))throw new SchoolExceptions.Duplicate("Duplicate fee component in structure");s.addItem(component(i.componentId()),i.amount(),i.discountAllowed());}}
 public List<Student> students(){return students.findAllByOrderByFirstNameAscLastNameAsc();}
 public Student student(long id){return students.findById(id).orElseThrow(()->new SchoolExceptions.NotFound("Student not found: "+id));}
 public Student createStudent(StudentRequest r){if(students.findByAdmissionNumber(r.admissionNumber()).isPresent())throw new SchoolExceptions.Duplicate("Admission number already exists: "+r.admissionNumber());return students.save(new Student(r.admissionNumber(),r.firstName(),r.lastName(),r.fatherName(),r.motherName(),r.dateOfBirth(),r.gender(),r.mobileNumber(),r.addressLine1(),r.addressLine2(),r.city(),r.state()));}
 public void updateStudent(long id,StudentRequest r){Student s=student(id);students.findByAdmissionNumber(r.admissionNumber()).filter(x->!x.getId().equals(id)).ifPresent(x->{throw new SchoolExceptions.Duplicate("Admission number already exists: "+r.admissionNumber());});s.update(r.admissionNumber(),r.firstName(),r.lastName(),r.fatherName(),r.motherName(),r.dateOfBirth(),r.gender(),r.mobileNumber(),r.addressLine1(),r.addressLine2(),r.city(),r.state());}
 public List<StudentEnrollment> enrollments(){return enrollments.findAllByOrderByEnrollmentDateDesc();}
 public StudentEnrollment enroll(EnrollmentRequest r){if(enrollments.existsByStudentIdAndAcademicYearId(r.studentId(),r.academicYearId()))throw new SchoolExceptions.Duplicate("Student is already enrolled for this academic year");return enrollments.save(new StudentEnrollment(student(r.studentId()),year(r.academicYearId()),grade(r.gradeId()),r.enrollmentDate()));}
 public List<StudentEnrollment> enrollments(long yearId,long gradeId){return enrollments.findByAcademicYearIdAndGradeId(yearId,gradeId);}
 public StudentEnrollment enrollment(long id){return enrollments.findById(id).orElseThrow(()->new SchoolExceptions.NotFound("Enrollment not found: "+id));}
 public void withdrawEnrollment(long id){enrollment(id).withdraw();}
}
