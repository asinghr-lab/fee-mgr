package com.discover.schoolfee.reporting.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class MonthlyReportDtos {
    private MonthlyReportDtos() {}

    public record MonthOption(Integer value, String name) {}

    public record GradeCollectionRow(
            Long gradeId,
            String grade,
            BigDecimal monthlyDue,
            BigDecimal collected,
            BigDecimal outstanding,
            BigDecimal allocationPending) {}

    public record GradeAmountProjection(Long gradeId, String grade, BigDecimal amount) {}

    public record GradeCollectionReport(
            Long academicYearId,
            String academicYear,
            Integer billingYear,
            Integer billingMonth,
            String billingMonthName,
            List<GradeCollectionRow> grades,
            BigDecimal totalMonthlyDue,
            BigDecimal totalCollected,
            BigDecimal totalOutstanding,
            BigDecimal totalAllocationPending) {}

    public record StudentCollectionAggregate(
            Long studentId,
            String admissionNumber,
            String studentName,
            BigDecimal monthlyDue,
            BigDecimal collected,
            BigDecimal allocationPendingRaw,
            LocalDateTime modifiedAt) {}

    public record StudentCollectionRow(
            Long studentId,
            String admissionNumber,
            String studentName,
            BigDecimal monthlyDue,
            BigDecimal collected,
            BigDecimal outstanding,
            BigDecimal allocationPending,
            LocalDateTime modifiedAt) {}

    public record GradeCollectionDetailPage(
            Long academicYearId,
            String academicYear,
            Long gradeId,
            String grade,
            Integer billingYear,
            Integer billingMonth,
            String billingMonthName,
            CursorPage<StudentCollectionRow> students,
            BigDecimal totalMonthlyDue,
            BigDecimal totalCollected,
            BigDecimal totalOutstanding,
            BigDecimal totalAllocationPending,
            String requestBefore,
            String requestAfter) {}

    public record StudentMonthlyAggregate(
            Integer billingYear,
            Integer billingMonth,
            BigDecimal monthlyInvoiced,
            BigDecimal discounts,
            BigDecimal invoicedNet) {}

    public record StudentPaymentMonthlyAggregate(
            Integer paymentYear,
            Integer paymentMonth,
            BigDecimal collected) {}

    public record StudentCollectionMonth(
            Integer billingYear,
            Integer billingMonth,
            String monthName,
            BigDecimal monthlyInvoiced,
            BigDecimal discounts,
            BigDecimal invoicedNet,
            BigDecimal collected,
            BigDecimal outstanding) {}

    public record StudentIdentity(String admissionNumber, String studentName) {}

    public record StudentCollectionReport(
            Long academicYearId,
            String academicYear,
            Long studentId,
            String admissionNumber,
            String studentName,
            List<StudentCollectionMonth> months,
            BigDecimal yearlyMonthlyInvoiced,
            BigDecimal yearlyDiscounts,
            BigDecimal yearlyInvoicedNet,
            BigDecimal yearlyCollected,
            BigDecimal yearlyOutstanding,
            Long gradeId,
            String grade,
            Integer returnBillingMonth,
            String returnBefore,
            String returnAfter) {}

    public record CursorPage<T>(
            List<T> items,
            boolean hasPrevious,
            boolean hasNext,
            String previousCursor,
            String nextCursor) {}
}
