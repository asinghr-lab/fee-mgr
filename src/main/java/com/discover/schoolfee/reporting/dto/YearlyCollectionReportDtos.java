package com.discover.schoolfee.reporting.dto;

import java.math.BigDecimal;
import java.util.List;

public final class YearlyCollectionReportDtos {
    private YearlyCollectionReportDtos() {}

    public record GradeYearlyCollectionAggregate(
            Long gradeId,
            String grade,
            BigDecimal oneTimeDue,
            BigDecimal yearlyDue,
            BigDecimal halfYearlyDue,
            BigDecimal quarterlyDue,
            BigDecimal monthlyDue,
            BigDecimal collected) {}

    public record GradeYearlyCollectionRow(
            Long gradeId,
            String grade,
            BigDecimal oneTimeDue,
            BigDecimal yearlyDue,
            BigDecimal halfYearlyDue,
            BigDecimal quarterlyDue,
            BigDecimal monthlyDue,
            BigDecimal totalDue,
            BigDecimal collected,
            BigDecimal outstanding) {}

    public record YearlyCollectionReport(
            Long academicYearId,
            String academicYear,
            String schoolName,
            List<GradeYearlyCollectionRow> grades,
            BigDecimal totalOneTimeDue,
            BigDecimal totalYearlyDue,
            BigDecimal totalHalfYearlyDue,
            BigDecimal totalQuarterlyDue,
            BigDecimal totalMonthlyDue,
            BigDecimal totalDue,
            BigDecimal totalCollected,
            BigDecimal totalOutstanding) {}
}
