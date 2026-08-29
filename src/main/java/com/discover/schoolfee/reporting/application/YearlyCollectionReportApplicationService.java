package com.discover.schoolfee.reporting.application;

import com.discover.schoolfee.billing.domain.InvoiceStatus;
import com.discover.schoolfee.reporting.dto.YearlyCollectionReportDtos.*;
import com.discover.schoolfee.reporting.repository.YearlyCollectionReportRepository;
import com.discover.schoolfee.school.domain.AcademicYear;
import com.discover.schoolfee.school.domain.EnrollmentStatus;
import com.discover.schoolfee.school.repository.AcademicYearRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class YearlyCollectionReportApplicationService {
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final YearlyCollectionReportRepository repository;
    private final AcademicYearRepository academicYears;
    private final String schoolName;

    public YearlyCollectionReportApplicationService(
            YearlyCollectionReportRepository repository,
            AcademicYearRepository academicYears,
            @Value("${school.name:School}") String schoolName) {
        this.repository = repository;
        this.academicYears = academicYears;
        this.schoolName = schoolName;
    }

    public YearlyCollectionReport report(Long academicYearId) {
        AcademicYear year = academicYears.findById(academicYearId)
                .orElseThrow(() -> new IllegalArgumentException("Academic year not found."));

        List<GradeYearlyCollectionAggregate> source = repository.gradeRows(
                year.getId(),
                InvoiceStatus.ISSUED,
                EnrollmentStatus.ACTIVE,
                year.getStartDate(),
                year.getEndDate(),
                year.getStartDate().getYear(),
                year.getStartDate().getMonthValue(),
                year.getEndDate().getYear(),
                year.getEndDate().getMonthValue());

        List<GradeYearlyCollectionRow> rows = source.stream()
                .map(this::calculateRow)
                .toList();

        BigDecimal oneTime = sum(rows, GradeYearlyCollectionRow::oneTimeDue);
        BigDecimal yearly = sum(rows, GradeYearlyCollectionRow::yearlyDue);
        BigDecimal halfYearly = sum(rows, GradeYearlyCollectionRow::halfYearlyDue);
        BigDecimal quarterly = sum(rows, GradeYearlyCollectionRow::quarterlyDue);
        BigDecimal monthly = sum(rows, GradeYearlyCollectionRow::monthlyDue);
        BigDecimal due = oneTime.add(yearly).add(halfYearly).add(quarterly).add(monthly);
        BigDecimal collected = sum(rows, GradeYearlyCollectionRow::collected);

        return new YearlyCollectionReport(
                year.getId(),
                year.getName(),
                schoolName,
                rows,
                oneTime,
                yearly,
                halfYearly,
                quarterly,
                monthly,
                due,
                collected,
                due.subtract(collected));
    }

    private GradeYearlyCollectionRow calculateRow(GradeYearlyCollectionAggregate row) {
        BigDecimal oneTime = money(row.oneTimeDue());
        BigDecimal yearly = money(row.yearlyDue());
        BigDecimal halfYearly = money(row.halfYearlyDue());
        BigDecimal quarterly = money(row.quarterlyDue());
        BigDecimal monthly = money(row.monthlyDue());
        BigDecimal collected = money(row.collected());
        BigDecimal totalDue = oneTime.add(yearly).add(halfYearly).add(quarterly).add(monthly);
        return new GradeYearlyCollectionRow(row.gradeId(), row.grade(), oneTime, yearly, halfYearly,
                quarterly, monthly, totalDue, collected, totalDue.subtract(collected));
    }

    private static BigDecimal sum(List<GradeYearlyCollectionRow> rows,
                                  java.util.function.Function<GradeYearlyCollectionRow, BigDecimal> value) {
        return rows.stream().map(value).map(YearlyCollectionReportApplicationService::money)
                .reduce(ZERO, BigDecimal::add);
    }

    private static BigDecimal money(BigDecimal value) {
        return value == null ? ZERO : value;
    }
}
