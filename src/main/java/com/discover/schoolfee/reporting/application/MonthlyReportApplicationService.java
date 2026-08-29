package com.discover.schoolfee.reporting.application;

import com.discover.schoolfee.billing.domain.InvoiceStatus;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.*;
import com.discover.schoolfee.reporting.repository.MonthlyReportRepository;
import com.discover.schoolfee.school.domain.AcademicYear;
import com.discover.schoolfee.school.domain.EnrollmentStatus;
import com.discover.schoolfee.school.repository.AcademicYearRepository;
import com.discover.schoolfee.school.repository.GradeRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.Base64;

@Service
@Transactional(readOnly = true)
public class MonthlyReportApplicationService {
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final MonthlyReportRepository repository;
    private final AcademicYearRepository academicYears;
    private final GradeRepository grades;

    public MonthlyReportApplicationService(MonthlyReportRepository repository,
                                            AcademicYearRepository academicYears,
                                            GradeRepository grades) {
        this.repository = repository;
        this.academicYears = academicYears;
        this.grades = grades;
    }

    public List<MonthOption> months(Long academicYearId) {
        AcademicYear year = academicYear(academicYearId);
        List<MonthOption> result = new ArrayList<>();
        LocalDate cursor = year.getStartDate().withDayOfMonth(1);
        LocalDate end = year.getEndDate().withDayOfMonth(1);
        while (!cursor.isAfter(end)) {
            result.add(new MonthOption(cursor.getMonthValue(), cursor.getMonth().name().substring(0,1) + cursor.getMonth().name().substring(1).toLowerCase()));
            cursor = cursor.plusMonths(1);
        }
        return result;
    }

    public GradeCollectionReport gradeReport(Long academicYearId, Integer billingMonth) {
        AcademicYear year = academicYear(academicYearId);
        int month = validateMonth(year, billingMonth);
        int billingYear = billingYear(year, month);
        LocalDate monthEnd = LocalDate.of(billingYear, month, 1).withDayOfMonth(
                LocalDate.of(billingYear, month, 1).lengthOfMonth());

        Map<Long, MutableGrade> gradeMap = new LinkedHashMap<>();
        grades.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.ASC, "displayOrder"))
                .stream().filter(com.discover.schoolfee.school.domain.Grade::isActive)
                .forEach(g -> gradeMap.put(g.getId(), new MutableGrade(g.getId(), g.getName())));
        for (GradeAmountProjection r : repository.monthlyInvoices(InvoiceStatus.ISSUED, year.getId(), billingYear, month)) {
            gradeMap.computeIfAbsent(r.gradeId(), id -> new MutableGrade(r.gradeId(), r.grade())).monthlyDue = money(r.amount());
        }
        for (GradeAmountProjection r : repository.monthlyAllocations(InvoiceStatus.ISSUED, year.getId(), billingYear, month)) {
            gradeMap.computeIfAbsent(r.gradeId(), id -> new MutableGrade(r.gradeId(), r.grade())).collected = money(r.amount());
        }
        for (GradeAmountProjection r : repository.studentPaymentsByGrade(year.getId(), EnrollmentStatus.ACTIVE, monthEnd)) {
            gradeMap.computeIfAbsent(r.gradeId(), id -> new MutableGrade(r.gradeId(), r.grade())).payments = money(r.amount());
        }
        for (GradeAmountProjection r : repository.validAllocatedPaymentsByGrade(year.getId(), EnrollmentStatus.ACTIVE, monthEnd, InvoiceStatus.ISSUED)) {
            gradeMap.computeIfAbsent(r.gradeId(), id -> new MutableGrade(r.gradeId(), r.grade())).validAllocatedPayments = money(r.amount());
        }

        List<GradeCollectionRow> rows = gradeMap.values().stream()
                .map(MutableGrade::toRow)
                .toList();

        BigDecimal due = rows.stream().map(GradeCollectionRow::monthlyDue).reduce(ZERO, BigDecimal::add);
        BigDecimal collected = rows.stream().map(GradeCollectionRow::collected).reduce(ZERO, BigDecimal::add);
        BigDecimal outstanding = rows.stream().map(GradeCollectionRow::outstanding).reduce(ZERO, BigDecimal::add);
        BigDecimal pending = rows.stream().map(GradeCollectionRow::allocationPending).reduce(ZERO, BigDecimal::add);

        return new GradeCollectionReport(year.getId(), year.getName(), billingYear, month,
                monthName(month), rows, due, collected, outstanding, pending);
    }

    public GradeCollectionDetailPage gradeDetail(Long academicYearId, Long gradeId, Integer billingMonth,
                                                  String before, String after) {
        GradeCollectionReport summary = gradeReport(academicYearId, billingMonth);
        GradeCollectionRow grade = summary.grades().stream()
                .filter(r -> Objects.equals(r.gradeId(), gradeId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Grade not found for the selected academic year/month."));

        LocalDate monthEnd = LocalDate.of(summary.billingYear(), summary.billingMonth(), 1)
                .withDayOfMonth(LocalDate.of(summary.billingYear(), summary.billingMonth(), 1).lengthOfMonth());
        Cursor beforeCursor = decode(before);
        Cursor afterCursor = decode(after);

        List<StudentCollectionAggregate> raw;
        if (afterCursor != null) {
            raw = repository.studentsBefore(summary.academicYearId(), gradeId, EnrollmentStatus.ACTIVE, monthEnd,
                    summary.billingYear(), summary.billingMonth(), InvoiceStatus.ISSUED,
                    afterCursor.modifiedAt(), afterCursor.id(), PageRequest.of(0, 11));
            Collections.reverse(raw);
        } else {
            raw = repository.studentsAfter(summary.academicYearId(), gradeId, EnrollmentStatus.ACTIVE, monthEnd,
                    summary.billingYear(), summary.billingMonth(), InvoiceStatus.ISSUED,
                    beforeCursor == null ? null : beforeCursor.modifiedAt(),
                    beforeCursor == null ? null : beforeCursor.id(), PageRequest.of(0, 11));
        }
        if (raw.size() > 10) raw = new ArrayList<>(raw.subList(0, 10));

        List<StudentCollectionRow> rows = raw.stream().map(this::toStudentRow).toList();
        CursorPage<StudentCollectionRow> page;
        if (rows.isEmpty()) {
            page = new CursorPage<>(List.of(), false, false, null, null);
        } else {
            StudentCollectionRow first = rows.get(0);
            StudentCollectionRow last = rows.get(rows.size() - 1);
            boolean hasPrevious = repository.existsNewerStudent(summary.academicYearId(), gradeId,
                    EnrollmentStatus.ACTIVE, monthEnd, first.modifiedAt(), first.studentId());
            boolean hasNext = repository.existsOlderStudent(summary.academicYearId(), gradeId,
                    EnrollmentStatus.ACTIVE, monthEnd, last.modifiedAt(), last.studentId());
            page = new CursorPage<>(rows, hasPrevious, hasNext,
                    encode(first.modifiedAt(), first.studentId()), encode(last.modifiedAt(), last.studentId()));
        }

        return new GradeCollectionDetailPage(summary.academicYearId(), summary.academicYear(), gradeId, grade.grade(),
                summary.billingYear(), summary.billingMonth(), summary.billingMonthName(), page,
                grade.monthlyDue(), grade.collected(), grade.outstanding(), grade.allocationPending(), before, after);
    }

    public StudentCollectionReport studentReport(Long academicYearId, Long gradeId, Long studentId,
                                                 Integer returnBillingMonth, String returnBefore, String returnAfter) {
        return studentReport(academicYearId, gradeId, studentId, returnBillingMonth, returnBefore, returnAfter, "MONTHLY");
    }

    public StudentCollectionReport studentReport(Long academicYearId, Long gradeId, Long studentId,
                                                 Integer returnBillingMonth, String returnBefore, String returnAfter,
                                                 String returnContext) {
        AcademicYear year = academicYear(academicYearId);
        if (studentId == null) throw new IllegalArgumentException("Student is required.");
        if (gradeId == null) throw new IllegalArgumentException("Grade is required.");

        StudentIdentity identity = repository.studentIdentity(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found."));
        String gradeName = repository.gradeName(gradeId).orElse(null);
        if (gradeName == null) {
            throw new IllegalArgumentException("Grade not found.");
        }
        if (!repository.studentBelongsToGradeInAcademicYear(studentId, academicYearId, gradeId)) {
            throw new IllegalArgumentException("Student does not belong to the selected grade for this academic year.");
        }

        LocalDate start = year.getStartDate();
        LocalDate end = year.getEndDate();
        Map<String, StudentCollectionMonth> values = new LinkedHashMap<>();
        for (MonthOption option : months(year.getId())) {
            int m = option.value();
            int y = billingYear(year, m);
            values.put(y + "-" + m, emptyStudentCollectionMonth(y, m, option.name()));
        }

        // Monthly invoices are attributed by their billing month.
        for (StudentMonthlyAggregate r : repository.studentMonthlyInvoices(studentId, academicYearId, InvoiceStatus.ISSUED)) {
            String key = r.billingYear() + "-" + r.billingMonth();
            StudentCollectionMonth old = values.get(key);
            if (old != null) {
                values.put(key, withMonthlyAmounts(old, money(r.monthlyInvoiced()), money(r.discounts())));
            }
        }

        // All non-monthly invoices are attributed by invoice generation month.
        for (StudentInvoiceFrequencyAggregate r : repository.studentNonMonthlyInvoicesByGenerationMonth(
                studentId, academicYearId, InvoiceStatus.ISSUED, start, end)) {
            String key = r.reportYear() + "-" + r.reportMonth();
            StudentCollectionMonth old = values.get(key);
            if (old != null) {
                values.put(key, addFrequencyAmounts(old, r.frequency(), money(r.grossAmount()), money(r.discountAmount())));
            }
        }

        // Payments are always attributed by payment date, regardless of allocation.
        for (StudentPaymentMonthlyAggregate r : repository.studentPaymentsByMonth(studentId, start, end)) {
            String key = r.paymentYear() + "-" + r.paymentMonth();
            StudentCollectionMonth old = values.get(key);
            if (old != null) {
                BigDecimal collected = money(r.collected());
                values.put(key, withCollected(old, collected));
            }
        }

        List<StudentCollectionMonth> monthRows = new ArrayList<>(values.values());
        BigDecimal yearlyOneTimeInvoices = monthRows.stream().map(StudentCollectionMonth::oneTimeInvoices).reduce(ZERO, BigDecimal::add);
        BigDecimal yearlyOneTimeDiscounts = monthRows.stream().map(StudentCollectionMonth::oneTimeDiscounts).reduce(ZERO, BigDecimal::add);
        BigDecimal yearlyYearlyInvoices = monthRows.stream().map(StudentCollectionMonth::yearlyInvoices).reduce(ZERO, BigDecimal::add);
        BigDecimal yearlyYearlyDiscounts = monthRows.stream().map(StudentCollectionMonth::yearlyDiscounts).reduce(ZERO, BigDecimal::add);
        BigDecimal yearlyHalfYearlyInvoices = monthRows.stream().map(StudentCollectionMonth::halfYearlyInvoices).reduce(ZERO, BigDecimal::add);
        BigDecimal yearlyHalfYearlyDiscounts = monthRows.stream().map(StudentCollectionMonth::halfYearlyDiscounts).reduce(ZERO, BigDecimal::add);
        BigDecimal yearlyQuarterlyInvoices = monthRows.stream().map(StudentCollectionMonth::quarterlyInvoices).reduce(ZERO, BigDecimal::add);
        BigDecimal yearlyQuarterlyDiscounts = monthRows.stream().map(StudentCollectionMonth::quarterlyDiscounts).reduce(ZERO, BigDecimal::add);
        BigDecimal yearlyMonthlyInvoices = monthRows.stream().map(StudentCollectionMonth::monthlyInvoices).reduce(ZERO, BigDecimal::add);
        BigDecimal yearlyMonthlyDiscounts = monthRows.stream().map(StudentCollectionMonth::monthlyDiscounts).reduce(ZERO, BigDecimal::add);
        BigDecimal totalNet = monthRows.stream().map(StudentCollectionMonth::invoicedNet).reduce(ZERO, BigDecimal::add);
        BigDecimal totalCollected = monthRows.stream().map(StudentCollectionMonth::collected).reduce(ZERO, BigDecimal::add);
        BigDecimal totalOutstanding = totalNet.subtract(totalCollected);

        return new StudentCollectionReport(year.getId(), year.getName(), studentId, identity.admissionNumber(),
                identity.studentName(), monthRows,
                yearlyOneTimeInvoices, yearlyOneTimeDiscounts,
                yearlyYearlyInvoices, yearlyYearlyDiscounts,
                yearlyHalfYearlyInvoices, yearlyHalfYearlyDiscounts,
                yearlyQuarterlyInvoices, yearlyQuarterlyDiscounts,
                yearlyMonthlyInvoices, yearlyMonthlyDiscounts,
                totalNet, totalCollected, totalOutstanding,
                gradeId, gradeName, returnBillingMonth, returnBefore, returnAfter,
                returnContext == null || returnContext.isBlank() ? "MONTHLY" : returnContext);
    }

    private StudentCollectionMonth emptyStudentCollectionMonth(int year, int month, String monthName) {
        return new StudentCollectionMonth(year, month, monthName, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO);
    }

    private StudentCollectionMonth withMonthlyAmounts(StudentCollectionMonth old, BigDecimal gross, BigDecimal discounts) {
        return rebuild(old, old.oneTimeInvoices(), old.oneTimeDiscounts(), old.yearlyInvoices(), old.yearlyDiscounts(),
                old.halfYearlyInvoices(), old.halfYearlyDiscounts(), old.quarterlyInvoices(), old.quarterlyDiscounts(),
                gross, discounts, old.collected());
    }

    private StudentCollectionMonth addFrequencyAmounts(StudentCollectionMonth old,
                                                         com.discover.schoolfee.school.domain.FeeFrequency frequency,
                                                         BigDecimal gross, BigDecimal discounts) {
        BigDecimal oneTimeInvoices = old.oneTimeInvoices();
        BigDecimal oneTimeDiscounts = old.oneTimeDiscounts();
        BigDecimal yearlyInvoices = old.yearlyInvoices();
        BigDecimal yearlyDiscounts = old.yearlyDiscounts();
        BigDecimal halfYearlyInvoices = old.halfYearlyInvoices();
        BigDecimal halfYearlyDiscounts = old.halfYearlyDiscounts();
        BigDecimal quarterlyInvoices = old.quarterlyInvoices();
        BigDecimal quarterlyDiscounts = old.quarterlyDiscounts();

        switch (frequency) {
            case ONE_TIME -> { oneTimeInvoices = oneTimeInvoices.add(gross); oneTimeDiscounts = oneTimeDiscounts.add(discounts); }
            case ANNUAL -> { yearlyInvoices = yearlyInvoices.add(gross); yearlyDiscounts = yearlyDiscounts.add(discounts); }
            case HALF_YEARLY -> { halfYearlyInvoices = halfYearlyInvoices.add(gross); halfYearlyDiscounts = halfYearlyDiscounts.add(discounts); }
            case QUARTERLY -> { quarterlyInvoices = quarterlyInvoices.add(gross); quarterlyDiscounts = quarterlyDiscounts.add(discounts); }
            case MONTHLY -> throw new IllegalArgumentException("Monthly frequency must be processed by billing month.");
        }

        return rebuild(old, oneTimeInvoices, oneTimeDiscounts, yearlyInvoices, yearlyDiscounts,
                halfYearlyInvoices, halfYearlyDiscounts, quarterlyInvoices, quarterlyDiscounts,
                old.monthlyInvoices(), old.monthlyDiscounts(), old.collected());
    }

    private StudentCollectionMonth withCollected(StudentCollectionMonth old, BigDecimal collected) {
        return rebuild(old, old.oneTimeInvoices(), old.oneTimeDiscounts(), old.yearlyInvoices(), old.yearlyDiscounts(),
                old.halfYearlyInvoices(), old.halfYearlyDiscounts(), old.quarterlyInvoices(), old.quarterlyDiscounts(),
                old.monthlyInvoices(), old.monthlyDiscounts(), collected);
    }

    private StudentCollectionMonth rebuild(StudentCollectionMonth old,
                                            BigDecimal oneTimeInvoices, BigDecimal oneTimeDiscounts,
                                            BigDecimal yearlyInvoices, BigDecimal yearlyDiscounts,
                                            BigDecimal halfYearlyInvoices, BigDecimal halfYearlyDiscounts,
                                            BigDecimal quarterlyInvoices, BigDecimal quarterlyDiscounts,
                                            BigDecimal monthlyInvoices, BigDecimal monthlyDiscounts,
                                            BigDecimal collected) {
        BigDecimal net = oneTimeInvoices.add(yearlyInvoices).add(halfYearlyInvoices).add(quarterlyInvoices).add(monthlyInvoices)
                .subtract(oneTimeDiscounts).subtract(yearlyDiscounts).subtract(halfYearlyDiscounts)
                .subtract(quarterlyDiscounts).subtract(monthlyDiscounts);
        return new StudentCollectionMonth(old.billingYear(), old.billingMonth(), old.monthName(),
                oneTimeInvoices, oneTimeDiscounts, yearlyInvoices, yearlyDiscounts,
                halfYearlyInvoices, halfYearlyDiscounts, quarterlyInvoices, quarterlyDiscounts,
                monthlyInvoices, monthlyDiscounts, net, collected, net.subtract(collected));
    }

    private StudentCollectionRow toStudentRow(StudentCollectionAggregate r) {
        BigDecimal due = money(r.monthlyDue());
        BigDecimal collected = money(r.collected());
        BigDecimal outstanding = maxZero(due.subtract(collected));
        BigDecimal pending = maxZero(money(r.allocationPendingRaw()));
        return new StudentCollectionRow(r.studentId(), r.admissionNumber(), r.studentName(), due, collected,
                outstanding, pending, r.modifiedAt());
    }

    private AcademicYear academicYear(Long id) {
        Long selected = id == null ? activeAcademicYearId() : id;
        return academicYears.findById(selected)
                .orElseThrow(() -> new IllegalArgumentException("Academic year not found."));
    }

    private Long activeAcademicYearId() {
        return academicYears.findAll().stream().filter(AcademicYear::isActive).map(AcademicYear::getId)
                .findFirst().orElseThrow(() -> new IllegalArgumentException("No active academic year configured."));
    }

    private int validateMonth(AcademicYear year, Integer month) {
        if (month == null) throw new IllegalArgumentException("Billing month is required.");
        if (month < 1 || month > 12) throw new IllegalArgumentException("Billing month must be between 1 and 12.");
        boolean found = months(year.getId()).stream().anyMatch(m -> m.value().equals(month));
        if (!found) throw new IllegalArgumentException("Billing month is outside the selected academic year.");
        return month;
    }

    private int billingYear(AcademicYear year, int month) {
        int startMonth = year.getStartDate().getMonthValue();
        return month >= startMonth ? year.getStartDate().getYear() : year.getEndDate().getYear();
    }

    private String monthName(int month) {
        String name = java.time.Month.of(month).name();
        return name.substring(0, 1) + name.substring(1).toLowerCase();
    }

    private static BigDecimal money(BigDecimal value) { return value == null ? ZERO : value; }
    private static BigDecimal maxZero(BigDecimal value) { return value.signum() < 0 ? ZERO : value; }

    private String encode(LocalDateTime modifiedAt, Long id) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(
                (modifiedAt + "|" + id).getBytes(StandardCharsets.UTF_8));
    }

    private Cursor decode(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            String[] parts = new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8).split("\\|", -1);
            return new Cursor(LocalDateTime.parse(parts[0]), Long.valueOf(parts[1]));
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid pagination cursor.");
        }
    }

    private record Cursor(LocalDateTime modifiedAt, Long id) {}

    private static final class MutableGrade {
        private final Long gradeId;
        private final String grade;
        private BigDecimal monthlyDue = ZERO;
        private BigDecimal collected = ZERO;
        private BigDecimal payments = ZERO;
        private BigDecimal validAllocatedPayments = ZERO;

        private MutableGrade(Long gradeId, String grade) { this.gradeId = gradeId; this.grade = grade; }
        private Long gradeId() { return gradeId; }
        private String grade() { return grade; }
        private GradeCollectionRow toRow() {
            BigDecimal outstanding = maxZero(monthlyDue.subtract(collected));
            BigDecimal pending = maxZero(payments.subtract(validAllocatedPayments));
            return new GradeCollectionRow(gradeId, grade, monthlyDue, collected, outstanding, pending);
        }
    }
}
