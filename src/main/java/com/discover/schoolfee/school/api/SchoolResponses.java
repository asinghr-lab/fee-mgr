package com.discover.schoolfee.school.api;
import com.discover.schoolfee.school.domain.*;
import java.math.BigDecimal; import java.time.LocalDate; import java.util.*;
public final class SchoolResponses { private SchoolResponses(){}
 public record AcademicYearResponse(Long id,String code,String name,LocalDate startDate,LocalDate endDate,boolean active){}
 public record GradeResponse(Long id,String code,String name,Integer displayOrder,boolean active){}
 public record FeeComponentResponse(Long id,String code,String name,FeeFrequency frequency,boolean active){}
 public record FeeItemResponse(Long id,Long componentId,String componentCode,String componentName,BigDecimal amount,boolean discountAllowed){}
 public record FeeStructureResponse(Long id,Long academicYearId,String academicYear,Long gradeId,String grade,String name,boolean active,List<FeeItemResponse> items){}
 public record StudentResponse(Long id,String admissionNumber,String firstName,String lastName,String fatherName,String motherName,LocalDate dateOfBirth,String gender,String mobileNumber,String addressLine1,String addressLine2,String city,String state,StudentStatus status){}
 public record EnrollmentResponse(Long id,Long studentId,String admissionNumber,String studentName,Long academicYearId,String academicYear,Long gradeId,String grade,LocalDate enrollmentDate,EnrollmentStatus status){}
 public static AcademicYearResponse year(AcademicYear x){return new AcademicYearResponse(x.getId(),x.getCode(),x.getName(),x.getStartDate(),x.getEndDate(),x.isActive());}
 public static GradeResponse grade(Grade x){return new GradeResponse(x.getId(),x.getCode(),x.getName(),x.getDisplayOrder(),x.isActive());}
 public static FeeComponentResponse component(FeeComponent x){return new FeeComponentResponse(x.getId(),x.getCode(),x.getName(),x.getFrequency(),x.isActive());}
 public static FeeStructureResponse structure(FeeStructure x){return new FeeStructureResponse(x.getId(),x.getAcademicYear().getId(),x.getAcademicYear().getName(),x.getGrade().getId(),x.getGrade().getName(),x.getName(),x.isActive(),x.getItems().stream().map(i->new FeeItemResponse(i.getId(),i.getFeeComponent().getId(),i.getFeeComponent().getCode(),i.getFeeComponent().getName(),i.getAmount(),i.isDiscountAllowed())).toList());}
 public static StudentResponse student(Student x){return new StudentResponse(x.getId(),x.getAdmissionNumber(),x.getFirstName(),x.getLastName(),x.getFatherName(),x.getMotherName(),x.getDateOfBirth(),x.getGender(),x.getMobileNumber(),x.getAddressLine1(),x.getAddressLine2(),x.getCity(),x.getState(),x.getStatus());}
 public static EnrollmentResponse enrollment(StudentEnrollment x){String n=(x.getStudent().getFirstName()+" "+Optional.ofNullable(x.getStudent().getLastName()).orElse("")).trim();return new EnrollmentResponse(x.getId(),x.getStudent().getId(),x.getStudent().getAdmissionNumber(),n,x.getAcademicYear().getId(),x.getAcademicYear().getName(),x.getGrade().getId(),x.getGrade().getName(),x.getEnrollmentDate(),x.getStatus());}
}
