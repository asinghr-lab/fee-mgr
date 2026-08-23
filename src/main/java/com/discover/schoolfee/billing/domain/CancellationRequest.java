package com.discover.schoolfee.billing.domain;

import com.discover.schoolfee.common.domain.AuditableEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "cancellation_requests")
public class CancellationRequest extends AuditableEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "invoice_id", nullable = false, unique = true)
	private Invoice invoice;
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private CancellationStatus status = CancellationStatus.PENDING;
	@Column(nullable = false, length = 500)
	private String reason;
	@Column(name = "approved_by", length = 100)
	private String approvedBy;
	@Column(name = "approved_at")
	private LocalDateTime approvedAt;
	@Column(name = "request_number", nullable = false)
	private Integer requestNumber;

	protected CancellationRequest() {
	}

	public CancellationRequest(Invoice i, String r, Integer requestNumber) {
		invoice = i;
		reason = r;
		this.requestNumber = requestNumber;
	}

	public Long getId() {
		return id;
	}

	public Invoice getInvoice() {
		return invoice;
	}

	public Integer getRequestNumber() {
		return requestNumber;
	}

	public CancellationStatus getStatus() {
		return status;
	}

	public String getReason() {
		return reason;
	}

	public String getApprovedBy() {
		return approvedBy;
	}

	public LocalDateTime getApprovedAt() {
		return approvedAt;
	}

	public void decide(CancellationStatus s, String by) {
		status = s;
		approvedBy = by;
		approvedAt = LocalDateTime.now();
	}
}
