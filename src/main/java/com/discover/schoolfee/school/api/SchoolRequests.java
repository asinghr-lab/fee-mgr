package com.discover.schoolfee.school.api;

import com.discover.schoolfee.school.domain.FeeFrequency;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class SchoolRequests {
    private SchoolRequests() {}
    public record AcademicYearRequest(@NotBlank String code,@NotBlank String name,@NotNull LocalDate startDate,@NotNull LocalDate endDate,boolean active) {}
    public record GradeRequest(@NotBlank String code,@NotBlank String name,@NotNull @Min(0) Integer displayOrder,boolean active) {}
    public record FeeComponentRequest(@NotBlank String code,@NotBlank String name,@NotNull FeeFrequency frequency,boolean active) {}
    public record FeeItemRequest(@NotNull Long componentId,@NotNull @DecimalMin("0.00") BigDecimal amount,boolean discountAllowed) {}
    public record FeeStructureRequest(@NotNull Long academicYearId,@NotNull Long gradeId,@NotBlank String name,boolean active,@NotNull List<FeeItemRequest> items) {}
    public record StudentRequest(@NotBlank String admissionNumber,@NotBlank String firstName,String lastName,String fatherName,String motherName,LocalDate dateOfBirth,String gender,String mobileNumber,String addressLine1,String addressLine2,String city,String state) {}
    public record EnrollmentRequest(@NotNull Long studentId,@NotNull Long academicYearId,@NotNull Long gradeId,@NotNull LocalDate enrollmentDate) {}
}
