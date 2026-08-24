package com.discover.schoolfee.reporting.application;

import com.discover.schoolfee.billing.domain.InvoiceStatus;
import com.discover.schoolfee.reporting.dto.ReportingDtos.*;
import com.discover.schoolfee.reporting.repository.ReportingRepository;
import com.discover.schoolfee.school.domain.AcademicYear;
import com.discover.schoolfee.school.repository.AcademicYearRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import java.util.Base64;

@Service
@Transactional(readOnly = true)
public class ReportingApplicationService {
	private static final BigDecimal ZERO = BigDecimal.ZERO;
	private final ReportingRepository repository;
	private final AcademicYearRepository academicYears;

	public ReportingApplicationService(ReportingRepository repository, AcademicYearRepository academicYears) {
		this.repository = repository;
		this.academicYears = academicYears;
	}

	public DashboardResponse dashboard(Long academicYearId, LocalDate today) {
		AcademicYear year = academicYear(academicYearId);
		LocalDate from = year.getStartDate();
		LocalDate to = today.isBefore(year.getEndDate()) ? today : year.getEndDate();
		BigDecimal todayCollection = repository.collectionOn(today);
		BigDecimal monthCollection = repository.collectionBetween(today.withDayOfMonth(1), today);
		BigDecimal ytd = repository.collectionBetween(from, to);
		BigDecimal invoiced = repository.invoiceNetBetween(InvoiceStatus.ISSUED, from, to);
		BigDecimal allocated = repository.allocatedBetween(InvoiceStatus.ISSUED, from, to);
		BigDecimal received = repository.paymentsBetween(from, to);
		BigDecimal paymentAllocated = repository.allocationsBetween(from, to);
		BigDecimal due = maxZero(invoiced.subtract(allocated));
		BigDecimal surplus = maxZero(received.subtract(invoiced));
		BigDecimal pending = maxZero(received.subtract(paymentAllocated));
		Object[] inv = repository.invoiceSummary(from, to);
		Object[] pay = repository.paymentSummary(from, to);
		InvoiceSummary invoiceSummary = new InvoiceSummary(((Number) inv[0]).longValue(), bd(inv[1]), bd(inv[2]),
				bd(inv[3]), bd(inv[4]), maxZero(bd(inv[3]).subtract(bd(inv[4]))));
		PaymentSummary paymentSummary = new PaymentSummary(((Number) pay[0]).longValue(), bd(pay[1]), bd(pay[2]),
				maxZero(bd(pay[1]).subtract(bd(pay[2]))));
		List<GradeMetrics> grades = gradeMetrics(year, from, to);
		LocalDate monthStart = today.withDayOfMonth(1);
		List<FrequencySummary> frequencies = repository.frequencySummary(monthStart, today);
		Object[] totals = repository.generationTotals(monthStart, today);
		InvoiceGenerationSummary generation = new InvoiceGenerationSummary(((Number) totals[3]).longValue(),
				bd(totals[0]), bd(totals[1]), bd(totals[2]), frequencies);
		return new DashboardResponse(new MoneyMetrics(todayCollection, monthCollection, ytd), due, surplus, pending,
				invoiceSummary, paymentSummary, grades, generation,
				recent(InvoiceStatus.ISSUED, null, null, null, null, null),
				recent(InvoiceStatus.CANCELLED, null, null, null, null, null));
	}

	private List<GradeMetrics> gradeMetrics(AcademicYear year, LocalDate from, LocalDate to) {
		Map<Long, GradeAccumulator> map = new LinkedHashMap<>();
		for (Object[] r : repository.gradeStudents(year.getId()))
			map.put((Long) r[0], new GradeAccumulator((Long) r[0], (String) r[1], ((Number) r[2]).longValue()));
		for (Object[] r : repository.gradeInvoices(from, to))
			map.computeIfAbsent((Long) r[0], k -> new GradeAccumulator(k, "", 0)).invoiced = bd(r[1]);
		for (Object[] r : repository.gradeAllocations(from, to))
			map.computeIfAbsent((Long) r[0], k -> new GradeAccumulator(k, "", 0)).allocated = bd(r[1]);
		for (Object[] r : repository.gradePayments(year.getId(), from, to)) {
			GradeAccumulator a = map.computeIfAbsent((Long) r[0], k -> new GradeAccumulator(k, "", 0));
			a.received = bd(r[1]);
		}
		for (Object[] r : repository.gradePaymentAllocations(year.getId(), from, to)) {
			GradeAccumulator a = map.computeIfAbsent((Long) r[0], k -> new GradeAccumulator(k, "", 0));
			a.paymentAllocated = bd(r[1]);
		}
		return map.values().stream().map(a -> {
			BigDecimal due = maxZero(a.invoiced.subtract(a.allocated));
			BigDecimal surplus = maxZero(a.received.subtract(a.invoiced));
			BigDecimal pending = maxZero(a.received.subtract(a.paymentAllocated));
			return new GradeMetrics(a.id, a.name, a.students, a.invoiced, a.allocated, due, surplus, pending);
		}).toList();
	}

	private static final class GradeAccumulator {
		Long id;
		String name;
		long students;
		BigDecimal invoiced = ZERO, allocated = ZERO, received = ZERO, paymentAllocated = ZERO;

		GradeAccumulator(Long id, String name, long students) {
			this.id = id;
			this.name = name;
			this.students = students;
		}
	}

	public StudentYtdReport studentYtd(Long studentId, Long academicYearId, LocalDate today) {
		AcademicYear year = academicYear(academicYearId);
		LocalDate from = year.getStartDate();
		LocalDate to = today.isBefore(year.getEndDate()) ? today : year.getEndDate();
		Object[] identity = repository.studentIdentity(studentId);
		if (identity == null)
			throw new IllegalArgumentException("Student not found: " + studentId);
		List<YtdComponent> rows = repository.ytdComponents(studentId, from, to);
		BigDecimal net = rows.stream().map(YtdComponent::netInvoiced).reduce(ZERO, BigDecimal::add);
		BigDecimal allocated = repository.allocatedForStudent(studentId, from, to);
		BigDecimal received = repository.collectionBetweenForStudent(studentId, from, to);
		BigDecimal due = maxZero(net.subtract(allocated));
		BigDecimal surplus = maxZero(received.subtract(net));
		BigDecimal pending = maxZero(received.subtract(allocated));
		return new StudentYtdReport((Long) identity[0], (String) identity[1], (String) identity[2], year.getName(),
				from, to, rows, net, allocated, due, surplus, pending);
	}

	public List<com.discover.schoolfee.reporting.dto.ReportingApiDtos.AcademicYearOption> academicYears() {
		return academicYears.findAll().stream().sorted(Comparator.comparing(AcademicYear::getStartDate).reversed())
				.map(y -> new com.discover.schoolfee.reporting.dto.ReportingApiDtos.AcademicYearOption(y.getId(),
						y.getCode(), y.getName(), y.getStartDate(), y.getEndDate()))
				.toList();
	}

	public CursorPage<RecentInvoice> recent(InvoiceStatus status, Long gradeId, Integer month, String search,
			String before, String after) {
		Cursor cursorBefore = decode(before);
		Cursor cursorAfter = decode(after);
		List<RecentInvoice> list;
		if (cursorAfter != null) {
			list = repository.recentBefore(status, gradeId, month, search, cursorAfter.modifiedAt(), cursorAfter.id(),
					org.springframework.data.domain.PageRequest.of(0, 11));
			Collections.reverse(list);
		} else {
			list = repository.recentAfter(status, gradeId, month, search,
					cursorBefore == null ? null : cursorBefore.modifiedAt(),
					cursorBefore == null ? null : cursorBefore.id(),
					org.springframework.data.domain.PageRequest.of(0, 11));
		}
		if (list.size() > 10)
			list = new ArrayList<>(list.subList(0, 10));
		if (list.isEmpty())
			return new CursorPage<>(List.of(), false, false, null, null);
		RecentInvoice first = list.get(0), last = list.get(list.size() - 1);
		boolean hasPrevious = repository.existsNewer(status, gradeId, month, search, first.modifiedAt(), first.id());
		boolean hasNext = repository.existsOlder(status, gradeId, month, search, last.modifiedAt(), last.id());
		return new CursorPage<>(list, hasPrevious, hasNext, encode(first), encode(last));
	}

	private Cursor decode(String value) {
		if (value == null || value.isBlank())
			return null;
		try {
			String[] p = new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8).split("\\|", -1);
			return new Cursor(LocalDateTime.parse(p[0]), Long.valueOf(p[1]));
		} catch (Exception e) {
			throw new IllegalArgumentException("Invalid pagination cursor.");
		}
	}

	private String encode(RecentInvoice r) {
		return Base64.getUrlEncoder().withoutPadding()
				.encodeToString((r.modifiedAt() + "|" + r.id()).getBytes(StandardCharsets.UTF_8));
	}

	private record Cursor(LocalDateTime modifiedAt, Long id) {
	}

	private AcademicYear academicYear(Long id) {
		return academicYears.findById(id == null ? activeAcademicYearId() : id)
				.orElseThrow(() -> new IllegalArgumentException("Academic year not found."));
	}

	private Long activeAcademicYearId() {
		return academicYears.findAll().stream().filter(AcademicYear::isActive).map(AcademicYear::getId).findFirst()
				.orElseThrow(() -> new IllegalArgumentException("No active academic year configured."));
	}

	private static BigDecimal bd(Object o) {
		return o == null ? ZERO : (BigDecimal) o;
	}

	private static BigDecimal maxZero(BigDecimal v) {
		return v.signum() < 0 ? ZERO : v;
	}
}
