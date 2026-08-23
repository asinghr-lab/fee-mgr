package com.discover.schoolfee.school.dto;

import com.discover.schoolfee.school.domain.EnrollmentStatus;
import com.discover.schoolfee.school.domain.FeeFrequency;
import com.discover.schoolfee.school.domain.StudentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class SchoolListResponses {
    private SchoolListResponses() {}

    public record AcademicYearListResponse(Long id, String code, String name,
                                            LocalDate startDate, LocalDate endDate,
                                            boolean active, LocalDateTime modifiedAt) {}

    public record GradeListResponse(Long id, String code, String name, Integer displayOrder,
                                    String section, boolean active,
                                    Long feeStructureVersionId, String feeStructureCode,
                                    String feeStructureName, Integer feeStructureVersion,
                                    LocalDateTime modifiedAt) {}

    public record FeeComponentListResponse(Long id, String code, String name,
                                            String description, boolean active,
                                            LocalDateTime modifiedAt) {}

    public record FeeStructureListResponse(Long id, String code, String name,
                                           String description, Integer latestVersionNumber,
                                           LocalDateTime modifiedAt) {}

    public record FeeStructureVersionOption(Long id, Long feeStructureId,
                                            String feeStructureCode, String feeStructureName,
                                            Integer versionNumber) {}

    public record FeeStructureVersionListResponse(Long id, Long feeStructureId,
                                                  String structureCode, String structureName,
                                                  Integer versionNumber,
                                                  LocalDateTime createdAt,
                                                  String createdBy,
                                                  LocalDateTime modifiedAt) {}

    public record StudentListResponse(Long id, String admissionNumber, String firstName,
                                      String lastName, String fatherName, String mobileNumber,
                                      StudentStatus status, LocalDateTime modifiedAt) {}

    public record EnrollmentListResponse(Long id, Long studentId, String admissionNumber,
                                         String studentName, Long academicYearId,
                                         String academicYear, Long gradeId, String grade,
                                         LocalDate enrollmentDate, EnrollmentStatus status,
                                         LocalDateTime modifiedAt) {}

    public record FeeItemListResponse(Long id, Long versionId, Long componentId,
                                      String componentCode, String componentName,
                                      BigDecimal amount, FeeFrequency frequency,
                                      Integer displayOrder) {}
}
