package com.discover.schoolfee.reporting;

import com.discover.schoolfee.billing.domain.InvoiceStatus;
import com.discover.schoolfee.reporting.application.MonthlyReportApplicationService;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.GradeAmountProjection;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.GradeCollectionReport;
import com.discover.schoolfee.reporting.repository.MonthlyReportRepository;
import com.discover.schoolfee.school.domain.AcademicYear;
import com.discover.schoolfee.school.domain.Grade;
import com.discover.schoolfee.school.domain.EnrollmentStatus;
import com.discover.schoolfee.school.repository.AcademicYearRepository;
import com.discover.schoolfee.school.repository.GradeRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MonthlyReportApplicationServiceTest {

    @Test
    void gradeReportCalculatesDueCollectedOutstandingAndAllocationPending() {
        MonthlyReportRepository repository = mock(MonthlyReportRepository.class);
        AcademicYearRepository years = mock(AcademicYearRepository.class);
        GradeRepository grades = mock(GradeRepository.class);

        AcademicYear year = mock(AcademicYear.class);
        when(year.getId()).thenReturn(1L);
        when(year.getName()).thenReturn("2026-27");
        when(year.getStartDate()).thenReturn(LocalDate.of(2026, 4, 1));
        when(year.getEndDate()).thenReturn(LocalDate.of(2027, 3, 31));
        when(years.findById(1L)).thenReturn(Optional.of(year));

        Grade grade = mock(Grade.class);
        when(grade.getId()).thenReturn(10L);
        when(grade.getName()).thenReturn("Grade1");
        when(grade.getDisplayOrder()).thenReturn(1);
        when(grade.isActive()).thenReturn(true);
        when(grades.findAll(any(org.springframework.data.domain.Sort.class))).thenReturn(List.of(grade));

        when(repository.monthlyInvoices(InvoiceStatus.ISSUED, 1L, 2026, 8))
                .thenReturn(List.of(new GradeAmountProjection(10L, "Grade1", new BigDecimal("4000"))));
        when(repository.monthlyAllocations(InvoiceStatus.ISSUED, 1L, 2026, 8))
                .thenReturn(List.of(new GradeAmountProjection(10L, "Grade1", new BigDecimal("3400"))));
        when(repository.studentPaymentsByGrade(eq(1L), eq(EnrollmentStatus.ACTIVE), any(LocalDate.class)))
                .thenReturn(List.of(new GradeAmountProjection(10L, "Grade1", new BigDecimal("4000"))));
        when(repository.validAllocatedPaymentsByGrade(eq(1L), eq(EnrollmentStatus.ACTIVE), any(LocalDate.class), eq(InvoiceStatus.ISSUED)))
                .thenReturn(List.of(new GradeAmountProjection(10L, "Grade1", new BigDecimal("3500"))));

        MonthlyReportApplicationService service = new MonthlyReportApplicationService(repository, years, grades);

        GradeCollectionReport report = service.gradeReport(1L, 8);

        assertEquals(new BigDecimal("4000"), report.totalMonthlyDue());
        assertEquals(new BigDecimal("3400"), report.totalCollected());
        assertEquals(new BigDecimal("600"), report.totalOutstanding());
        assertEquals(new BigDecimal("500"), report.totalAllocationPending());
    }
}
