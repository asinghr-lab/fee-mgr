package com.discover.schoolfee.billing.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "discount_request_items", uniqueConstraints = @UniqueConstraint(name = "uk_discount_request_item", columnNames = {
		"discount_request_id", "invoice_item_id" }))
public class DiscountRequestItem {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "discount_request_id", nullable = false)
	private DiscountRequest request;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "invoice_item_id", nullable = false)
	private InvoiceItem invoiceItem;
	@Column(name = "requested_amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal requestedAmount;
	@Column(name = "approved_amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal approvedAmount = BigDecimal.ZERO;
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private DiscountItemStatus status = DiscountItemStatus.PENDING;

	protected DiscountRequestItem() {
	}

	public DiscountRequestItem(DiscountRequest r, InvoiceItem i, BigDecimal requested) {
		this.request = r;
		this.invoiceItem = i;
		this.requestedAmount = requested;
	}

	public Long getId() {
		return id;
	}

	public DiscountRequest getRequest() {
		return request;
	}

	public InvoiceItem getInvoiceItem() {
		return invoiceItem;
	}

	public BigDecimal getRequestedAmount() {
		return requestedAmount;
	}

	public BigDecimal getApprovedAmount() {
		return approvedAmount;
	}

	public DiscountItemStatus getStatus() {
		return status;
	}

	public void approve() {
		approvedAmount = requestedAmount;
		status = DiscountItemStatus.APPROVED;
	}

	public void reject() {
		approvedAmount = BigDecimal.ZERO;
		status = DiscountItemStatus.REJECTED;
	}
}
