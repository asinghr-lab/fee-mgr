package com.discover.schoolfee.reporting;

import com.discover.schoolfee.billing.domain.InvoiceStatus;
import com.discover.schoolfee.reporting.application.YearlyReportApplicationService;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.YearlyGradeCollectionReport;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.YearlyGradeCollectionAggregate;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.YearlyGradeTotals;
import com.discover.schoolfee.reporting.repository.MonthlyReportRepository;
import com.discover.schoolfee.school.domain.AcademicYear;
import com.discover.schoolfee.school.domain.EnrollmentStatus;
import com.discover.schoolfee.school.domain.Grade;
import com.discover.schoolfee.school.repository.AcademicYearRepository;
import com.discover.schoolfee.school.repository.GradeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class YearlyReportApplicationServiceTest {
    @Test
    void calculatesYearlyGradeTotalsAndStudentOutstanding() {
        MonthlyReportRepository repository = mock(MonthlyReportRepository.class);
        AcademicYearRepository years = mock(AcademicYearRepository.class);
        GradeRepository grades = mock(GradeRepository.class);
        AcademicYear year = mock(AcademicYear.class);
        Grade grade = mock(Grade.class);

        when(years.findById(1L)).thenReturn(Optional.of(year));
        when(year.getId()).thenReturn(1L);
        when(year.getName()).thenReturn("2026-27");
        when(year.getStartDate()).thenReturn(LocalDate.of(2026, 4, 1));
        when(year.getEndDate()).thenReturn(LocalDate.of(2027, 3, 31));
        when(grades.findById(10L)).thenReturn(Optional.of(grade));
        when(grade.getName()).thenReturn("Grade1");

        LocalDateTime modified = LocalDateTime.of(2026, 8, 1, 10, 0);
        when(repository.yearlyStudentsAfter(eq(1L), eq(10L), eq(EnrollmentStatus.ACTIVE), eq(InvoiceStatus.ISSUED),
                any(), any(), anyInt(), anyInt(), anyInt(), anyInt(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(List.of(new YearlyGradeCollectionAggregate(100L, "ADM001", "Student1",
                        bd("1000"), bd("100"), bd("200"), bd("300"), bd("1000"), bd("1500"), modified)));
        when(repository.existsOlderYearlyStudent(anyLong(), anyLong(), any(), any(), any(), anyLong())).thenReturn(false);
        when(repository.existsNewerYearlyStudent(anyLong(), anyLong(), any(), any(), any(), anyLong())).thenReturn(false);
        when(repository.yearlyGradeTotals(eq(1L), eq(10L), eq(EnrollmentStatus.ACTIVE), eq(InvoiceStatus.ISSUED),
                any(), any(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(new YearlyGradeTotals(bd("1000"), bd("100"), bd("200"), bd("300"), bd("1000"), bd("1500")));

        YearlyGradeCollectionReport report = new YearlyReportApplicationService(repository, years, grades)
                .gradeReport(1L, 10L, null, null);

        var row = report.students().items().get(0);
        assertEquals(bd("2600"), row.totalDue());
        assertEquals(bd("1100"), row.outstanding());
        assertEquals(bd("2600"), report.totalDue());
        assertEquals(bd("1500"), report.totalCollected());
        assertEquals(bd("1100"), report.totalOutstanding());
    }

    private static BigDecimal bd(String value) { return new BigDecimal(value); }
}
