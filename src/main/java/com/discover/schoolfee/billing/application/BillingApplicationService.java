package com.discover.schoolfee.billing.application;

import com.discover.schoolfee.billing.domain.*;
import com.discover.schoolfee.billing.dto.*;
import com.discover.schoolfee.billing.dto.BillingListResponses.*;
import com.discover.schoolfee.billing.repository.*;
import com.discover.schoolfee.school.domain.*;
import com.discover.schoolfee.school.repository.*;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional
public class BillingApplicationService {
	private final InvoiceRepository invoices;
	private final InvoiceItemRepository items;
	private final InvoiceSequenceRepository sequences;
	private final DiscountRequestRepository discounts;
	private final DiscountRequestItemRepository discountItems;
	private final CancellationRequestRepository cancellations;
	private final StudentRepository students;
	private final StudentEnrollmentRepository enrollments;
	private final AcademicYearRepository years;
	private final GradeRepository grades;
	private final FeeStructureItemRepository structureItems;
	private final InvoicePaymentStatusPort paymentStatus;

	public BillingApplicationService(InvoiceRepository invoices, InvoiceItemRepository items,
			InvoiceSequenceRepository sequences, DiscountRequestRepository discounts,
			DiscountRequestItemRepository discountItems, CancellationRequestRepository cancellations,
			StudentRepository students, StudentEnrollmentRepository enrollments, AcademicYearRepository years,
			GradeRepository grades, FeeStructureItemRepository structureItems) {
		this(invoices, items, sequences, discounts, discountItems, cancellations, students, enrollments, years, grades, structureItems, InvoicePaymentStatusPort.NO_PAYMENTS);
	}

	@org.springframework.beans.factory.annotation.Autowired
	public BillingApplicationService(InvoiceRepository invoices, InvoiceItemRepository items,
			InvoiceSequenceRepository sequences, DiscountRequestRepository discounts,
			DiscountRequestItemRepository discountItems, CancellationRequestRepository cancellations,
			StudentRepository students, StudentEnrollmentRepository enrollments, AcademicYearRepository years,
			GradeRepository grades, FeeStructureItemRepository structureItems, InvoicePaymentStatusPort paymentStatus) {
		this.invoices = invoices;
		this.items = items;
		this.sequences = sequences;
		this.discounts = discounts;
		this.discountItems = discountItems;
		this.cancellations = cancellations;
		this.students = students;
		this.enrollments = enrollments;
		this.years = years;
		this.grades = grades;
		this.structureItems = structureItems;
		this.paymentStatus = paymentStatus;
	}

	public Page<InvoiceListResponse> invoices(String search, InvoiceStatus status, Pageable pageable) {
		return invoices.search(normalize(search), status, pageable);
	}

	@Transactional(readOnly = true)
	public BillingResponses.InvoiceResponse invoiceResponse(long id) {
		Invoice i = invoice(id);
		List<InvoiceItem> rows = items.findByInvoiceIdOrderByDisplayOrderAscIdAsc(id);
		List<BillingResponses.InvoiceItemResponse> itemResponses = rows.stream()
				.map(x -> new BillingResponses.InvoiceItemResponse(x.getId(), x.getFeeComponentId(),
						x.getFeeComponentCode(), x.getFeeComponentName(), x.getAmount(), x.getDiscountAmount(),
						x.getNetAmount(), x.getFrequency(), x.getDisplayOrder()))
				.toList();
		BillingResponses.DiscountRequestResponse dr = discounts.findByInvoiceId(id).map(this::discountResponse)
				.orElse(null);
		List<BillingResponses.CancellationRequestResponse> cr = cancellations
				.findByInvoiceIdOrderByRequestNumberDesc(id).stream()
				.map(x -> new BillingResponses.CancellationRequestResponse(x.getId(), x.getStatus(), x.getReason(),
						x.getCreatedBy(), x.getCreatedAt(), x.getApprovedBy(), x.getApprovedAt()))
				.toList();
		String studentName = (i.getStudent().getFirstName() + " "
				+ (i.getStudent().getLastName() == null ? "" : i.getStudent().getLastName())).trim();
		return new BillingResponses.InvoiceResponse(i.getId(), i.getInvoiceNumber(), i.getStudent().getId(),
				i.getStudent().getAdmissionNumber(), studentName, i.getGrade().getName(), i.getAcademicYear().getName(),
				i.getFeeStructureCode(), i.getFeeStructureName(), i.getFeeStructureVersion(), i.getFrequency(),
				i.getBillingYear(), i.getBillingMonth(), i.getBillingQuarter(), i.getBillingHalf(),
				i.getGenerationDate(), i.getStatus(), i.getGrossAmount(), i.getDiscountAmount(), i.getNetAmount(),
				i.getReplacementForInvoice() == null ? null : i.getReplacementForInvoice().getId(), itemResponses, dr,
				cr);
	}

	private BillingResponses.DiscountRequestResponse discountResponse(DiscountRequest r) {
		List<BillingResponses.DiscountRequestItemResponse> is = discountItems.findByRequestIdOrderByIdAsc(r.getId())
				.stream()
				.map(x -> new BillingResponses.DiscountRequestItemResponse(x.getId(), x.getInvoiceItem().getId(),
						x.getInvoiceItem().getFeeComponentName(), x.getRequestedAmount(), x.getApprovedAmount(),
						x.getStatus()))
				.toList();
		return new BillingResponses.DiscountRequestResponse(r.getId(), r.getStatus(), r.getReason(), r.getCreatedBy(),
				r.getCreatedAt(), r.getApprovedBy(), r.getApprovedAt(), is);
	}

	public BillingListResponses.GenerationSummary generate(BillingRequests.GenerateInvoiceRequest r) {
		validatePeriod(r);
		List<StudentEnrollment> candidates;
		if (r.admissionNumber() != null && !r.admissionNumber().isBlank()) {
			Student st = students.findByAdmissionNumber(r.admissionNumber().trim())
					.orElseThrow(() -> new BillingExceptions.NotFound("Student not found: " + r.admissionNumber()));
			candidates = enrollments.findActiveForStudent(st.getId());
		} else if (r.gradeId() != null) {
			grades.findById(r.gradeId())
					.orElseThrow(() -> new BillingExceptions.NotFound("Grade not found: " + r.gradeId()));
			candidates = enrollments.findActiveForGrade(r.gradeId());
		} else
			candidates = enrollments.findAllActive();
		List<GenerationRow> rows = new ArrayList<>();
		int generated = 0, skipped = 0;
		for (StudentEnrollment e : candidates) {
			try {
				GenerationRow row = generateForEnrollment(e, r);
				rows.add(row);
				if ("GENERATED".equals(row.status()))
					generated++;
				else
					skipped++;
			} catch (RuntimeException ex) {
				rows.add(new GenerationRow(e.getStudent().getAdmissionNumber(), studentName(e.getStudent()),
						e.getGrade().getName(), "SKIPPED", ex.getMessage(), null));
				skipped++;
			}
		}
		return new BillingListResponses.GenerationSummary(generated, skipped, rows);
	}

	private GenerationRow generateForEnrollment(StudentEnrollment e, BillingRequests.GenerateInvoiceRequest r) {
		Grade g = e.getGrade();
		FeeStructureVersion v = g.getFeeStructureVersion();
		if (v == null)
			throw new IllegalStateException("No fee structure version is linked to grade " + g.getName());
		if (!g.isActive() || e.getStatus() != EnrollmentStatus.ACTIVE
				|| e.getStudent().getStatus() != StudentStatus.ACTIVE)
			throw new IllegalStateException("Student enrollment is not eligible.");
		int year = r.billingYear();
		Integer month = null, quarter = null, half = null;
		if (r.frequency() == FeeFrequency.MONTHLY)
			month = r.billingMonth();
		if (r.frequency() == FeeFrequency.QUARTERLY)
			quarter = r.billingQuarter();
		if (r.frequency() == FeeFrequency.HALF_YEARLY)
			half = r.billingHalf();
		boolean duplicate = r.frequency() == FeeFrequency.ONE_TIME
				? invoices.existsByStudentIdAndAcademicYearIdAndFrequencyAndStatus(e.getStudent().getId(),
						e.getAcademicYear().getId(), r.frequency(), InvoiceStatus.ISSUED)
				: invoices.existsIssuedPeriod(e.getStudent().getId(), e.getAcademicYear().getId(), r.frequency(), year,
						month, quarter, half);
		if (duplicate)
			return new GenerationRow(e.getStudent().getAdmissionNumber(), studentName(e.getStudent()), g.getName(),
					"SKIPPED", "An ISSUED invoice already exists for this student and billing period.", null);
		List<FeeStructureItem> applicable = structureItems
				.findByFeeStructureVersionIdOrderByDisplayOrderAscIdAsc(v.getId()).stream()
				.filter(x -> x.getFrequency() == r.frequency()).toList();
		if (applicable.isEmpty())
			return new GenerationRow(e.getStudent().getAdmissionNumber(), studentName(e.getStudent()), g.getName(),
					"SKIPPED", "No fee components in the linked fee structure match this frequency.", null);
		String number = nextInvoiceNumber(LocalDate.now().getYear());
		Invoice invoice = new Invoice(number, e.getStudent(), e.getAcademicYear(), g, v, r.frequency(), year, month,
				quarter, half, LocalDate.now());
		invoices.save(invoice);
		BigDecimal gross = BigDecimal.ZERO;
		for (FeeStructureItem x : applicable) {
			InvoiceItem ii = items.save(new InvoiceItem(invoice, x.getFeeComponent().getId(),
					x.getFeeComponent().getCode(), x.getFeeComponent().getName(), x.getId(), x.getAmount(),
					x.getFrequency(), x.getDisplayOrder()));
			gross = gross.add(x.getAmount());
		}
		invoice.setAmounts(gross, BigDecimal.ZERO);
		return new GenerationRow(e.getStudent().getAdmissionNumber(), studentName(e.getStudent()), g.getName(),
				"GENERATED", "Invoice generated successfully.", number);
	}

	private String nextInvoiceNumber(int year) {
		InvoiceSequence seq = sequences.findForUpdate(year)
				.orElseGet(() -> sequences.saveAndFlush(new InvoiceSequence(year)));
		long n = seq.consume();
		sequences.save(seq);
		return String.format("INV-%d-%06d", year, n);
	}

	public Invoice invoice(long id) {
		return invoices.findById(id).orElseThrow(() -> new BillingExceptions.NotFound("Invoice not found: " + id));
	}

	public DiscountRequest createDiscountRequest(BillingRequests.DiscountRequestCreate r) {
		Invoice i = invoice(r.invoiceId());
		ensureIssued(i);
		if (discounts.existsByInvoiceId(i.getId()))
			throw new BillingExceptions.Conflict("A discount request already exists for this invoice.");
		if (paymentStatus.hasAnyAllocation(i.getId()))
			throw new BillingExceptions.Conflict("Discount request is not allowed after payment has been allocated to this invoice.");
//		if (cancellations
//				.findByInvoiceId(i.getId()).map(x -> x.getStatus() == CancellationStatus.PENDING)
//				.orElse(false))
//			throw new BillingExceptions.Conflict("A cancellation request is already pending for this invoice.");
//		
		
		
		if (cancellations.findByInvoiceIdAndStatus(
		        i.getId(),
		        CancellationStatus.PENDING
		).isPresent()) {
		    throw new BillingExceptions.Conflict(
		            "A cancellation request is already pending for this invoice.");
		}
		List<InvoiceItem> invoiceItems = items.findByInvoiceIdOrderByDisplayOrderAscIdAsc(i.getId());
		Map<Long, InvoiceItem> byId = invoiceItems.stream()
				.collect(java.util.stream.Collectors.toMap(InvoiceItem::getId, x -> x));
		DiscountRequest d = discounts.save(new DiscountRequest(i, r.reason()));
		Set<Long> seen = new HashSet<>();
		int added = 0;
		for (BillingRequests.DiscountItemRequest x : r.items()) {
			if (x.requestedAmount() == null || x.requestedAmount().signum() == 0)
				continue;
			if (!seen.add(x.invoiceItemId()))
				throw new BillingExceptions.Conflict("Duplicate invoice item in discount request.");
			InvoiceItem item = byId.get(x.invoiceItemId());
			if (item == null)
				throw new BillingExceptions.NotFound(
						"Invoice item does not belong to this invoice: " + x.invoiceItemId());
			BigDecimal remaining = item.getAmount().subtract(item.getDiscountAmount());
			if (x.requestedAmount().compareTo(remaining) > 0)
				throw new IllegalArgumentException("Requested discount cannot exceed invoice item amount.");
			discountItems.save(new DiscountRequestItem(d, item, x.requestedAmount()));
			added++;
		}
		if (added == 0)
			throw new IllegalArgumentException("At least one positive discount amount is required.");
		return d;
	}

	public DiscountRequest decideDiscount(BillingRequests.DiscountDecisionRequest r) {
		DiscountRequest d = discounts.findById(r.requestId())
				.orElseThrow(() -> new BillingExceptions.NotFound("Discount request not found: " + r.requestId()));
		if (d.getStatus() != RequestStatus.PENDING)
			throw new BillingExceptions.Conflict("Discount request has already been decided.");
		List<DiscountRequestItem> all = discountItems.findByRequestIdOrderByIdAsc(d.getId());
		Map<Long, Boolean> decisions = r.items().stream().collect(java.util.stream.Collectors.toMap(
				BillingRequests.DiscountDecisionItem::invoiceItemId, BillingRequests.DiscountDecisionItem::approve));
		if (decisions.size() != all.size()
				|| all.stream().anyMatch(x -> !decisions.containsKey(x.getInvoiceItem().getId())))
			throw new IllegalArgumentException("A decision is required for every requested invoice item.");
		int approved = 0;
		for (DiscountRequestItem x : all) {
			if (Boolean.TRUE.equals(decisions.get(x.getInvoiceItem().getId()))) {
				x.approve();
				x.getInvoiceItem().applyDiscount(x.getApprovedAmount());
				approved++;
			} else
				x.reject();
		}
		RequestStatus status = approved == all.size() ? RequestStatus.APPROVED
				: (approved == 0 ? RequestStatus.REJECTED : RequestStatus.PARTIALLY_APPROVED);
		String by = currentUser();
		d.decide(status, by);
		BigDecimal total = all.stream().map(DiscountRequestItem::getApprovedAmount).reduce(BigDecimal.ZERO,
				BigDecimal::add);
		d.getInvoice().applyDiscount(total);
		return d;
	}

	public DiscountRequest discountRequest(long id) {
		return discounts.findById(id)
				.orElseThrow(() -> new BillingExceptions.NotFound("Discount request not found: " + id));
	}

	public long invoiceForDiscountRequest(long id) {
		return discountRequest(id).getInvoice().getId();
	}

	public long invoiceForCancellationRequest(long id) {
		return cancellations.findById(id)
				.orElseThrow(() -> new BillingExceptions.NotFound("Cancellation request not found: " + id)).getInvoice()
				.getId();
	}

	public BillingResponses.DiscountRequestResponse toDiscountResponse(DiscountRequest r) {
		return discountResponse(r);
	}

	public BillingResponses.CancellationRequestResponse toCancellationResponse(CancellationRequest x) {
		return new BillingResponses.CancellationRequestResponse(x.getId(), x.getStatus(), x.getReason(),
				x.getCreatedBy(), x.getCreatedAt(), x.getApprovedBy(), x.getApprovedAt());
	}

	public CancellationRequest createCancellationRequest(BillingRequests.CancellationRequestCreate r) {
		Invoice i = invoice(r.invoiceId());
		ensureIssued(i);
		if (paymentStatus.hasAnyAllocation(i.getId()))
			throw new BillingExceptions.Conflict("Cancellation request is blocked because payment has already been allocated to this invoice.");
		if (cancellations.existsByInvoiceIdAndStatus(i.getId(), CancellationStatus.PENDING))
			throw new BillingExceptions.Conflict("A cancellation request is already pending for this invoice.");
		if (discounts.findByInvoiceId(i.getId()).map(x -> x.getStatus() == RequestStatus.PENDING).orElse(false))
			throw new BillingExceptions.Conflict("A discount request is already pending for this invoice.");
		int next = cancellations.findTopByInvoiceIdOrderByRequestNumberDesc(i.getId())
				.map(x -> x.getRequestNumber() + 1).orElse(1);
		return cancellations.save(new CancellationRequest(i, r.reason(), next));
	}

	public CancellationRequest decideCancellation(BillingRequests.CancellationDecisionRequest r) {
		CancellationRequest c = cancellations.findById(r.requestId())
				.orElseThrow(() -> new BillingExceptions.NotFound("Cancellation request not found: " + r.requestId()));
		if (c.getStatus() != CancellationStatus.PENDING)
			throw new BillingExceptions.Conflict("Cancellation request has already been decided.");
		String by = currentUser();
		if (r.approve()) {
			c.getInvoice().cancel();
			c.decide(CancellationStatus.APPROVED, by);
		} else
			c.decide(CancellationStatus.REJECTED, by);
		return c;
	}

	public void linkReplacement(BillingRequests.ReplacementLinkRequest r) {
		Invoice issued = invoice(r.issuedInvoiceId());
		Invoice cancelled = invoice(r.cancelledInvoiceId());
		if (cancelled.getStatus() != InvoiceStatus.CANCELLED)
			throw new IllegalArgumentException("Only cancelled invoices can be selected as replacement source.");
		if (cancelled.getReplacementInvoice() != null)
			throw new BillingExceptions.Conflict("The cancelled invoice is already linked.");
		issued.linkReplacementFor(cancelled);
	}

	public List<BillingResponses.InvoiceResponse> unlinkedCancelled(long studentId) {
		return invoices.findUnlinkedCancelledForStudent(studentId).stream().map(i -> invoiceResponse(i.getId()))
				.toList();
	}

	private void ensureIssued(Invoice i) {
		if (i.getStatus() != InvoiceStatus.ISSUED)
			throw new BillingExceptions.Conflict("Only ISSUED invoices can be used for this request.");
	}

	private String currentUser() {
		return SecurityContextHolder.getContext().getAuthentication() == null ? "SYSTEM"
				: SecurityContextHolder.getContext().getAuthentication().getName();
	}

	private String studentName(Student s) {
		return (s.getFirstName() + " " + (s.getLastName() == null ? "" : s.getLastName())).trim();
	}

	private String normalize(String s) {
		return s == null || s.isBlank() ? null : s.trim();
	}

	private void validatePeriod(BillingRequests.GenerateInvoiceRequest r) {
		switch (r.frequency()) {
		case MONTHLY -> {
			if (r.billingMonth() == null || r.billingMonth() < 1 || r.billingMonth() > 12)
				throw new IllegalArgumentException("Monthly generation requires a billing month from 1 to 12.");
		}
		case QUARTERLY -> {
			if (r.billingQuarter() == null || r.billingQuarter() < 1 || r.billingQuarter() > 4)
				throw new IllegalArgumentException("Quarterly generation requires a billing quarter from 1 to 4.");
		}
		case HALF_YEARLY -> {
			if (r.billingHalf() == null || r.billingHalf() < 1 || r.billingHalf() > 2)
				throw new IllegalArgumentException("Half-yearly generation requires H1 or H2.");
		}
		case ANNUAL -> {
		}
		case ONE_TIME -> {
			if (r.billingMonth() != null || r.billingQuarter() != null || r.billingHalf() != null)
				throw new IllegalArgumentException(
						"One-time generation does not require a billing month, quarter or half.");
		}
		}
	}

	public static class BillingExceptions {
		public static class NotFound extends RuntimeException {
			public NotFound(String m) {
				super(m);
			}
		}

		public static class Conflict extends RuntimeException {
			public Conflict(String m) {
				super(m);
			}
		}
	}
}
