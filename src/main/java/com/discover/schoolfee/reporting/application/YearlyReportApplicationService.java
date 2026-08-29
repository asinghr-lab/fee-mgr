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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Base64;

@Service
@Transactional(readOnly = true)
public class YearlyReportApplicationService {
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final int PAGE_SIZE = 10;

    private final MonthlyReportRepository repository;
    private final AcademicYearRepository academicYears;
    private final GradeRepository grades;

    public YearlyReportApplicationService(MonthlyReportRepository repository,
                                           AcademicYearRepository academicYears,
                                           GradeRepository grades) {
        this.repository = repository;
        this.academicYears = academicYears;
        this.grades = grades;
    }

    public YearlyGradeCollectionReport gradeReport(Long academicYearId, Long gradeId, String before, String after) {
        AcademicYear year = academicYears.findById(academicYearId)
                .orElseThrow(() -> new IllegalArgumentException("Academic year not found."));
        var grade = grades.findById(gradeId)
                .orElseThrow(() -> new IllegalArgumentException("Grade not found."));

        Cursor b = decode(before);
        Cursor a = decode(after);
        var pageRequest = PageRequest.of(0, PAGE_SIZE + 1);

        List<YearlyGradeCollectionAggregate> rows;
        boolean previous = b != null;
        if (b != null) {
            rows = repository.yearlyStudentsAfter(academicYearId, gradeId, EnrollmentStatus.ACTIVE, InvoiceStatus.ISSUED,
                    year.getStartDate(), year.getEndDate(), year.getStartDate().getYear(), year.getStartDate().getMonthValue(),
                    year.getEndDate().getYear(), year.getEndDate().getMonthValue(), b.modifiedAt, b.id, pageRequest);
        } else if (a != null) {
            rows = repository.yearlyStudentsBefore(academicYearId, gradeId, EnrollmentStatus.ACTIVE, InvoiceStatus.ISSUED,
                    year.getStartDate(), year.getEndDate(), year.getStartDate().getYear(), year.getStartDate().getMonthValue(),
                    year.getEndDate().getYear(), year.getEndDate().getMonthValue(), a.modifiedAt, a.id, pageRequest);
            java.util.Collections.reverse(rows);
        } else {
            rows = repository.yearlyStudentsAfter(academicYearId, gradeId, EnrollmentStatus.ACTIVE, InvoiceStatus.ISSUED,
                    year.getStartDate(), year.getEndDate(), year.getStartDate().getYear(), year.getStartDate().getMonthValue(),
                    year.getEndDate().getYear(), year.getEndDate().getMonthValue(), null, null, pageRequest);
        }

        boolean moreThanPage = rows.size() > PAGE_SIZE;
        if (moreThanPage) rows = new java.util.ArrayList<>(rows.subList(0, PAGE_SIZE));
        var converted = rows.stream().map(this::toRow).toList();
        boolean hasNext = false;
        boolean hasPrevious = false;
        if (!converted.isEmpty()) {
            var first = converted.get(0);
            var last = converted.get(converted.size() - 1);
            hasNext = repository.existsOlderYearlyStudent(academicYearId, gradeId, EnrollmentStatus.ACTIVE,
                    year.getEndDate(), last.modifiedAt(), last.studentId());
            hasPrevious = repository.existsNewerYearlyStudent(academicYearId, gradeId, EnrollmentStatus.ACTIVE,
                    year.getEndDate(), first.modifiedAt(), first.studentId());
        }
        if (b != null) hasPrevious = true;
        if (a != null) hasNext = true;

        String previousCursor = converted.isEmpty() ? null : encode(converted.get(0).modifiedAt(), converted.get(0).studentId());
        String nextCursor = converted.isEmpty() ? null : encode(converted.get(converted.size()-1).modifiedAt(), converted.get(converted.size()-1).studentId());
        YearlyGradeTotals totals = repository.yearlyGradeTotals(academicYearId, gradeId, EnrollmentStatus.ACTIVE, InvoiceStatus.ISSUED,
                year.getStartDate(), year.getEndDate(), year.getStartDate().getYear(), year.getStartDate().getMonthValue(),
                year.getEndDate().getYear(), year.getEndDate().getMonthValue());
        BigDecimal totalDue = money(totals.oneTimeDue()).add(money(totals.yearlyDue())).add(money(totals.halfYearlyDue()))
                .add(money(totals.quarterlyDue())).add(money(totals.monthlyDue()));
        BigDecimal totalCollected = money(totals.collected());

        return new YearlyGradeCollectionReport(academicYearId, year.getName(), gradeId, grade.getName(),
                new CursorPage<>(converted, hasPrevious, hasNext, previousCursor, nextCursor),
                money(totals.oneTimeDue()), money(totals.yearlyDue()), money(totals.halfYearlyDue()), money(totals.quarterlyDue()),
                money(totals.monthlyDue()), totalDue, totalCollected, totalDue.subtract(totalCollected));
    }

    private YearlyGradeCollectionRow toRow(YearlyGradeCollectionAggregate r) {
        BigDecimal one = money(r.oneTimeDue()), yearly = money(r.yearlyDue()), half = money(r.halfYearlyDue()),
                quarterly = money(r.quarterlyDue()), monthly = money(r.monthlyDue()), collected = money(r.collected());
        BigDecimal total = one.add(yearly).add(half).add(quarterly).add(monthly);
        return new YearlyGradeCollectionRow(r.studentId(), r.admissionNumber(), r.studentName(), one, yearly, half, quarterly,
                monthly, total, collected, total.subtract(collected), r.modifiedAt());
    }

    private String encode(LocalDateTime date, Long id) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString((date + "|" + id).getBytes(StandardCharsets.UTF_8));
    }
    private Cursor decode(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            String[] p = new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8).split("\\|", -1);
            return new Cursor(LocalDateTime.parse(p[0]), Long.valueOf(p[1]));
        } catch (Exception e) { throw new IllegalArgumentException("Invalid pagination cursor."); }
    }
    private record Cursor(LocalDateTime modifiedAt, Long id) {}
    private static BigDecimal money(BigDecimal v) { return v == null ? ZERO : v; }
}
