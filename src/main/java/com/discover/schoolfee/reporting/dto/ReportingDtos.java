package com.discover.schoolfee.reporting.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class ReportingDtos {
    private ReportingDtos() {}

    public record MoneyMetrics(BigDecimal today, BigDecimal currentMonth, BigDecimal academicYtd) {}
    public record DashboardResponse(
            MoneyMetrics collection,
            BigDecimal outstanding,
            BigDecimal ledgerSurplus,
            BigDecimal allocationPending,
            InvoiceSummary invoiceSummary,
            PaymentSummary paymentSummary,
            List<GradeMetrics> gradeMetrics,
            InvoiceGenerationSummary invoiceGeneration,
            List<RecentInvoice> recentIssued,
            List<RecentInvoice> recentCancelled) {}

    public record GradeMetrics(Long gradeId, String grade, long students,
                               BigDecimal invoiced, BigDecimal collected,
                               BigDecimal due, BigDecimal surplus, BigDecimal allocationPending) {}

    public record InvoiceSummary(long count, BigDecimal gross, BigDecimal discount,
                                 BigDecimal net, BigDecimal allocated, BigDecimal outstanding) {}
    public record PaymentSummary(long count, BigDecimal received, BigDecimal allocated, BigDecimal unallocated) {}
    public record InvoiceGenerationSummary(long generated, BigDecimal gross, BigDecimal discount,
                                           BigDecimal net, List<FrequencySummary> frequencies) {}
    public record FrequencySummary(String frequency, long count, BigDecimal netAmount) {}

    public record RecentInvoice(Long id, String invoiceNumber, String admissionNumber,
                                String studentName, String grade, String status,
                                String frequency, Integer billingYear, Integer billingMonth,
                                LocalDate generationDate, BigDecimal netAmount,
                                LocalDateTime modifiedAt) {}

    public record CursorPage<T>(List<T> items, boolean hasPrevious, boolean hasNext,
                                String previousCursor, String nextCursor) {}

    public record YtdComponent(String componentCode, String componentName,
                               BigDecimal invoiced, BigDecimal discount,
                               BigDecimal netInvoiced) {}

    public record StudentYtdReport(Long studentId, String admissionNumber, String studentName,
                                   String academicYear, LocalDate from, LocalDate to,
                                   List<YtdComponent> components,
                                   BigDecimal totalNetInvoiced, BigDecimal totalAllocated,
                                   BigDecimal due, BigDecimal surplus, BigDecimal allocationPending) {}
}
