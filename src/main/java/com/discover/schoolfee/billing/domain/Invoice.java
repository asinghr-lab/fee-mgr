package com.discover.schoolfee.billing.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

import com.discover.schoolfee.common.domain.AuditableEntity;
import com.discover.schoolfee.school.domain.AcademicYear;
import com.discover.schoolfee.school.domain.FeeFrequency;
import com.discover.schoolfee.school.domain.FeeStructureVersion;
import com.discover.schoolfee.school.domain.Grade;
import com.discover.schoolfee.school.domain.Student;


@Entity
@Table(name = "invoices", indexes = { @Index(name = "idx_invoice_number", columnList = "invoice_number", unique = true),
		@Index(name = "idx_invoice_student_period", columnList = "student_id,billing_year,billing_month,billing_quarter,billing_half,frequency,status") })
public class Invoice extends AuditableEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(name = "invoice_number", nullable = false, length = 30, unique = true)
	private String invoiceNumber;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "student_id", nullable = false)
	private Student student;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "academic_year_id", nullable = false)
	private AcademicYear academicYear;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "grade_id", nullable = false)
	private Grade grade;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "fee_structure_version_id", nullable = false)
	private FeeStructureVersion feeStructureVersionEntity;
	@Column(name = "fee_structure_code", nullable = false, length = 40)
	private String feeStructureCode;
	@Column(name = "fee_structure_name", nullable = false, length = 150)
	private String feeStructureName;
	@Column(name = "fee_structure_version", nullable = false)
	private Integer feeStructureVersion;
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private FeeFrequency frequency;
	@Column(name = "billing_year", nullable = false)
	private Integer billingYear;
	@Column(name = "billing_month")
	private Integer billingMonth;
	@Column(name = "billing_quarter")
	private Integer billingQuarter;
	@Column(name = "billing_half")
	private Integer billingHalf;
	@Column(name = "generation_date", nullable = false)
	private LocalDate generationDate;
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private InvoiceStatus status = InvoiceStatus.ISSUED;
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal grossAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal discountAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal netAmount = BigDecimal.ZERO;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "replacement_for_invoice_id")
	private Invoice replacementForInvoice;
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "replacement_invoice_id")
	private Invoice replacementInvoice;

	protected Invoice() {
	}

	public Invoice(String number, Student student, AcademicYear academicYear, Grade grade, FeeStructureVersion version,
			FeeFrequency frequency, int billingYear, Integer month, Integer quarter, Integer half,
			LocalDate generationDate) {
		this.invoiceNumber = number;
		this.student = student;
		this.academicYear = academicYear;
		this.grade = grade;
		this.feeStructureVersionEntity = version;
		this.feeStructureCode = version.getFeeStructure().getCode();
		this.feeStructureName = version.getName();
		this.feeStructureVersion = version.getVersionNumber();
		this.frequency = frequency;
		this.billingYear = billingYear;
		this.billingMonth = month;
		this.billingQuarter = quarter;
		this.billingHalf = half;
		this.generationDate = generationDate;
	}

	public Long getId() {
		return id;
	}

	public String getInvoiceNumber() {
		return invoiceNumber;
	}

	public Student getStudent() {
		return student;
	}

	public AcademicYear getAcademicYear() {
		return academicYear;
	}

	public Grade getGrade() {
		return grade;
	}

	public FeeStructureVersion getFeeStructureVersionEntity() {
		return feeStructureVersionEntity;
	}

	public String getFeeStructureCode() {
		return feeStructureCode;
	}

	public String getFeeStructureName() {
		return feeStructureName;
	}

	public Integer getFeeStructureVersion() {
		return feeStructureVersion;
	}

	public FeeFrequency getFrequency() {
		return frequency;
	}

	public Integer getBillingYear() {
		return billingYear;
	}

	public Integer getBillingMonth() {
		return billingMonth;
	}

	public Integer getBillingQuarter() {
		return billingQuarter;
	}

	public Integer getBillingHalf() {
		return billingHalf;
	}

	public LocalDate getGenerationDate() {
		return generationDate;
	}

	public InvoiceStatus getStatus() {
		return status;
	}

	public BigDecimal getGrossAmount() {
		return grossAmount;
	}

	public BigDecimal getDiscountAmount() {
		return discountAmount;
	}

	public BigDecimal getNetAmount() {
		return netAmount;
	}

	public Invoice getReplacementForInvoice() {
		return replacementForInvoice;
	}

	public Invoice getReplacementInvoice() {
		return replacementInvoice;
	}

	public void setAmounts(BigDecimal gross, BigDecimal discount) {
		this.grossAmount = gross;
		this.discountAmount = discount;
		this.netAmount = gross.subtract(discount);
	}

	public void applyDiscount(BigDecimal amount) {
		this.discountAmount = this.discountAmount.add(amount);
		this.netAmount = this.grossAmount.subtract(this.discountAmount);
	}

	public void cancel() {
		if (status == InvoiceStatus.CANCELLED)
			throw new IllegalStateException("Invoice is already cancelled.");
		status = InvoiceStatus.CANCELLED;
	}

	public void linkReplacementFor(Invoice cancelled) {
		if (status != InvoiceStatus.ISSUED)
			throw new IllegalStateException("Replacement linking is allowed only on an ISSUED invoice.");
		if (cancelled == null || cancelled.status != InvoiceStatus.CANCELLED)
			throw new IllegalArgumentException("Only a CANCELLED invoice can be linked as replacement source.");
		if (cancelled.replacementInvoice != null)
			throw new IllegalArgumentException("The cancelled invoice is already linked to a replacement invoice.");
		if (!student.getId().equals(cancelled.student.getId()))
			throw new IllegalArgumentException("Replacement invoice must belong to the same student.");
		this.replacementForInvoice = cancelled;
		cancelled.replacementInvoice = this;
	}
}
