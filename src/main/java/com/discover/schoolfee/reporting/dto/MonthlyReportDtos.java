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

    public record StudentInvoiceFrequencyAggregate(
            Integer reportYear,
            Integer reportMonth,
            com.discover.schoolfee.school.domain.FeeFrequency frequency,
            BigDecimal grossAmount,
            BigDecimal discountAmount) {}

    public record StudentPaymentMonthlyAggregate(
            Integer paymentYear,
            Integer paymentMonth,
            BigDecimal collected) {}

    public record StudentCollectionMonth(
            Integer billingYear,
            Integer billingMonth,
            String monthName,
            BigDecimal oneTimeInvoices,
            BigDecimal oneTimeDiscounts,
            BigDecimal yearlyInvoices,
            BigDecimal yearlyDiscounts,
            BigDecimal halfYearlyInvoices,
            BigDecimal halfYearlyDiscounts,
            BigDecimal quarterlyInvoices,
            BigDecimal quarterlyDiscounts,
            BigDecimal monthlyInvoices,
            BigDecimal monthlyDiscounts,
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
            BigDecimal yearlyOneTimeInvoices,
            BigDecimal yearlyOneTimeDiscounts,
            BigDecimal yearlyYearlyInvoices,
            BigDecimal yearlyYearlyDiscounts,
            BigDecimal yearlyHalfYearlyInvoices,
            BigDecimal yearlyHalfYearlyDiscounts,
            BigDecimal yearlyQuarterlyInvoices,
            BigDecimal yearlyQuarterlyDiscounts,
            BigDecimal yearlyMonthlyInvoices,
            BigDecimal yearlyMonthlyDiscounts,
            BigDecimal yearlyInvoicedNet,
            BigDecimal yearlyCollected,
            BigDecimal yearlyOutstanding,
            Long gradeId,
            String grade,
            Integer returnBillingMonth,
            String returnBefore,
            String returnAfter,
            String returnContext) {}


    public record YearlyGradeCollectionAggregate(
            Long studentId,
            String admissionNumber,
            String studentName,
            BigDecimal oneTimeDue,
            BigDecimal yearlyDue,
            BigDecimal halfYearlyDue,
            BigDecimal quarterlyDue,
            BigDecimal monthlyDue,
            BigDecimal collected,
            LocalDateTime modifiedAt) {}

    public record YearlyGradeCollectionRow(
            Long studentId,
            String admissionNumber,
            String studentName,
            BigDecimal oneTimeDue,
            BigDecimal yearlyDue,
            BigDecimal halfYearlyDue,
            BigDecimal quarterlyDue,
            BigDecimal monthlyDue,
            BigDecimal totalDue,
            BigDecimal collected,
            BigDecimal outstanding,
            LocalDateTime modifiedAt) {}

    public record YearlyGradeTotals(
            BigDecimal oneTimeDue,
            BigDecimal yearlyDue,
            BigDecimal halfYearlyDue,
            BigDecimal quarterlyDue,
            BigDecimal monthlyDue,
            BigDecimal collected) {}

    public record YearlyGradeCollectionReport(
            Long academicYearId,
            String academicYear,
            Long gradeId,
            String grade,
            CursorPage<YearlyGradeCollectionRow> students,
            BigDecimal totalOneTimeDue,
            BigDecimal totalYearlyDue,
            BigDecimal totalHalfYearlyDue,
            BigDecimal totalQuarterlyDue,
            BigDecimal totalMonthlyDue,
            BigDecimal totalDue,
            BigDecimal totalCollected,
            BigDecimal totalOutstanding) {}

    public record CursorPage<T>(
            List<T> items,
            boolean hasPrevious,
            boolean hasNext,
            String previousCursor,
            String nextCursor) {}
}
