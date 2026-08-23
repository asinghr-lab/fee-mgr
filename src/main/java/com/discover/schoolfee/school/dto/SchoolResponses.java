package com.discover.schoolfee.school.dto;

import com.discover.schoolfee.school.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class SchoolResponses {
    private SchoolResponses() {}

    public record AcademicYearResponse(Long id, String code, String name, LocalDate startDate,
                                       LocalDate endDate, boolean active, LocalDateTime modifiedAt) {}

    public record GradeResponse(Long id, String code, String name, Integer displayOrder,
                                String section, boolean active, Long feeStructureVersionId,
                                String feeStructureCode, String feeStructureName,
                                Integer feeStructureVersion, LocalDateTime modifiedAt) {}

    public record FeeComponentResponse(Long id, String code, String name, String description,
                                       boolean active, LocalDateTime modifiedAt) {}

    public record FeeItemResponse(Long id, Long componentId, String componentCode,
                                  String componentName, BigDecimal amount, FeeFrequency frequency,
                                  Integer displayOrder) {}

    public record FeeStructureVersionResponse(Long id, Integer versionNumber, String name,
                                              LocalDateTime createdAt, String createdBy,
                                              LocalDateTime modifiedAt,
                                              List<FeeItemResponse> items) {}

    public record FeeStructureResponse(Long id, String code, String name, String description,
                                       List<FeeStructureVersionResponse> versions) {}

    public record StudentResponse(Long id, String admissionNumber, String firstName,
                                  String lastName, String fatherName, String motherName,
                                  LocalDate dateOfBirth, String gender, String mobileNumber,
                                  String addressLine1, String addressLine2, String city,
                                  String state, StudentStatus status, LocalDateTime modifiedAt) {}

    public record EnrollmentResponse(Long id, Long studentId, String admissionNumber,
                                     String studentName, Long academicYearId, String academicYear,
                                     Long gradeId, String grade, LocalDate enrollmentDate,
                                     EnrollmentStatus status, LocalDateTime modifiedAt) {}

    public static AcademicYearResponse year(AcademicYear x) {
        return new AcademicYearResponse(x.getId(), x.getCode(), x.getName(), x.getStartDate(),
                x.getEndDate(), x.isActive(), x.getModifiedAt());
    }

    public static GradeResponse grade(Grade x) {
        FeeStructureVersion v = x.getFeeStructureVersion();
        return new GradeResponse(x.getId(), x.getCode(), x.getName(), x.getDisplayOrder(),
                x.getSection(), x.isActive(), v == null ? null : v.getId(),
                v == null ? null : v.getFeeStructure().getCode(),
                v == null ? null : v.getName(),
                v == null ? null : v.getVersionNumber(), x.getModifiedAt());
    }

    public static FeeComponentResponse component(FeeComponent x) {
        return new FeeComponentResponse(x.getId(), x.getCode(), x.getName(), x.getDescription(),
                x.isActive(), x.getModifiedAt());
    }

    public static StudentResponse student(Student x) {
        return new StudentResponse(x.getId(), x.getAdmissionNumber(), x.getFirstName(), x.getLastName(),
                x.getFatherName(), x.getMotherName(), x.getDateOfBirth(), x.getGender(),
                x.getMobileNumber(), x.getAddressLine1(), x.getAddressLine2(), x.getCity(),
                x.getState(), x.getStatus(), x.getModifiedAt());
    }

    public static EnrollmentResponse enrollment(StudentEnrollment x) {
        String studentName = (x.getStudent().getFirstName() + " " +
                (x.getStudent().getLastName() == null ? "" : x.getStudent().getLastName())).trim();
        return new EnrollmentResponse(x.getId(), x.getStudent().getId(), x.getStudent().getAdmissionNumber(),
                studentName, x.getAcademicYear().getId(), x.getAcademicYear().getName(),
                x.getGrade().getId(), x.getGrade().getName(), x.getEnrollmentDate(),
                x.getStatus(), x.getModifiedAt());
    }
}
