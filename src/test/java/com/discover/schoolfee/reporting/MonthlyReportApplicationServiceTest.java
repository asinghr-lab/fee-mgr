package com.discover.schoolfee.reporting;

import com.discover.schoolfee.billing.domain.InvoiceStatus;
import com.discover.schoolfee.reporting.application.MonthlyReportApplicationService;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.GradeAmountProjection;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.GradeCollectionReport;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.StudentCollectionReport;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.StudentMonthlyAggregate;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.StudentInvoiceFrequencyAggregate;
import com.discover.schoolfee.school.domain.FeeFrequency;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.StudentPaymentMonthlyAggregate;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.StudentIdentity;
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

    @Test
    void studentReportUsesFrequencyRulesAndPaymentDateForCollection() {
        MonthlyReportRepository repository = mock(MonthlyReportRepository.class);
        AcademicYearRepository years = mock(AcademicYearRepository.class);
        GradeRepository grades = mock(GradeRepository.class);

        AcademicYear year = mock(AcademicYear.class);
        when(year.getId()).thenReturn(1L);
        when(year.getName()).thenReturn("2026-27");
        when(year.getStartDate()).thenReturn(LocalDate.of(2026, 4, 1));
        when(year.getEndDate()).thenReturn(LocalDate.of(2027, 3, 31));
        when(years.findById(1L)).thenReturn(Optional.of(year));

        when(repository.studentIdentity(100L)).thenReturn(Optional.of(new StudentIdentity("ADM001", "Student1")));
        when(repository.gradeName(10L)).thenReturn(Optional.of("Grade1"));
        when(repository.studentBelongsToGradeInAcademicYear(100L, 1L, 10L)).thenReturn(true);

        when(repository.studentMonthlyInvoices(100L, 1L, InvoiceStatus.ISSUED)).thenReturn(List.of(
                new StudentMonthlyAggregate(2026, 4, new BigDecimal("1000"), new BigDecimal("0"), new BigDecimal("1000")),
                new StudentMonthlyAggregate(2026, 5, new BigDecimal("1000"), new BigDecimal("500"), new BigDecimal("500"))));

        when(repository.studentNonMonthlyInvoicesByGenerationMonth(eq(100L), eq(1L), eq(InvoiceStatus.ISSUED),
                eq(LocalDate.of(2026, 4, 1)), eq(LocalDate.of(2027, 3, 31)))).thenReturn(List.of(
                new StudentInvoiceFrequencyAggregate(2026, 5, FeeFrequency.ONE_TIME, new BigDecimal("1000"), BigDecimal.ZERO),
                new StudentInvoiceFrequencyAggregate(2026, 5, FeeFrequency.ANNUAL, new BigDecimal("12000"), new BigDecimal("1000")),
                new StudentInvoiceFrequencyAggregate(2026, 6, FeeFrequency.HALF_YEARLY, new BigDecimal("5000"), new BigDecimal("500")),
                new StudentInvoiceFrequencyAggregate(2026, 7, FeeFrequency.QUARTERLY, new BigDecimal("1500"), new BigDecimal("100"))));

        when(repository.studentPaymentsByMonth(eq(100L), eq(LocalDate.of(2026, 4, 1)), eq(LocalDate.of(2027, 3, 31)))).thenReturn(List.of(
                new StudentPaymentMonthlyAggregate(2026, 4, new BigDecimal("700")),
                new StudentPaymentMonthlyAggregate(2026, 5, new BigDecimal("600"))));

        MonthlyReportApplicationService service = new MonthlyReportApplicationService(repository, years, grades);
        StudentCollectionReport report = service.studentReport(1L, 10L, 100L, 4, null, null);

        assertEquals(new BigDecimal("1000"), report.months().get(0).monthlyInvoices());
        assertEquals(new BigDecimal("1000"), report.months().get(1).oneTimeInvoices());
        assertEquals(new BigDecimal("12000"), report.months().get(1).yearlyInvoices());
        assertEquals(new BigDecimal("1000"), report.months().get(1).yearlyDiscounts());
        assertEquals(new BigDecimal("500"), report.months().get(1).monthlyDiscounts());
        assertEquals(new BigDecimal("12500"), report.months().get(1).invoicedNet());
        assertEquals(new BigDecimal("600"), report.months().get(1).collected());
        assertEquals(new BigDecimal("11900"), report.months().get(1).outstanding());
        assertEquals(new BigDecimal("5000"), report.months().get(2).halfYearlyInvoices());
        assertEquals(new BigDecimal("500"), report.months().get(2).halfYearlyDiscounts());
        assertEquals(new BigDecimal("1500"), report.months().get(3).quarterlyInvoices());
        assertEquals(new BigDecimal("100"), report.months().get(3).quarterlyDiscounts());
        assertEquals(new BigDecimal("21500"), report.yearlyOneTimeInvoices().add(report.yearlyYearlyInvoices())
                .add(report.yearlyHalfYearlyInvoices()).add(report.yearlyQuarterlyInvoices()).add(report.yearlyMonthlyInvoices()));
        assertEquals(new BigDecimal("1300"), report.yearlyCollected());
        assertEquals(report.yearlyInvoicedNet().subtract(report.yearlyCollected()), report.yearlyOutstanding());
    }


}

