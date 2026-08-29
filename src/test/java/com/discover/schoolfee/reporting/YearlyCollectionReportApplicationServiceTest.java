package com.discover.schoolfee.reporting;

import com.discover.schoolfee.billing.domain.InvoiceStatus;
import com.discover.schoolfee.reporting.application.YearlyCollectionReportApplicationService;
import com.discover.schoolfee.reporting.dto.YearlyCollectionReportDtos.GradeYearlyCollectionAggregate;
import com.discover.schoolfee.reporting.repository.YearlyCollectionReportRepository;
import com.discover.schoolfee.school.domain.AcademicYear;
import com.discover.schoolfee.school.domain.EnrollmentStatus;
import com.discover.schoolfee.school.repository.AcademicYearRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class YearlyCollectionReportApplicationServiceTest {
    @Mock YearlyCollectionReportRepository repository;
    @Mock AcademicYearRepository academicYears;

    @InjectMocks YearlyCollectionReportApplicationService service;

    @Test
    void calculatesGradeTotalsAndOutstanding() {
        AcademicYear year = new AcademicYear("2026-27", "2026-27",
                LocalDate.of(2026, 4, 1), LocalDate.of(2027, 3, 31), true);
        setId(year, 7L);
        when(academicYears.findById(7L)).thenReturn(Optional.of(year));
        when(repository.gradeRows(eq(7L), eq(InvoiceStatus.ISSUED), eq(EnrollmentStatus.ACTIVE),
                eq(year.getStartDate()), eq(year.getEndDate()), eq(2026), eq(4), eq(2027), eq(3)))
                .thenReturn(List.of(new GradeYearlyCollectionAggregate(
                        1L, "Grade1",
                        bd("1000"), bd("100"), bd("200"), bd("300"), bd("400"), bd("500"))));

        var report = service.report(7L);

        assertThat(report.grades()).hasSize(1);
        assertThat(report.grades().get(0).totalDue()).isEqualByComparingTo("2000");
        assertThat(report.grades().get(0).outstanding()).isEqualByComparingTo("1500");
        assertThat(report.totalDue()).isEqualByComparingTo("2000");
        assertThat(report.totalCollected()).isEqualByComparingTo("500");
        assertThat(report.totalOutstanding()).isEqualByComparingTo("1500");
    }

    private static BigDecimal bd(String value) { return new BigDecimal(value); }

    private static void setId(AcademicYear year, Long id) {
        try {
            var field = AcademicYear.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(year, id);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
