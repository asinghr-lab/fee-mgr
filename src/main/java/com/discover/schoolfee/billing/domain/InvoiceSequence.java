package com.discover.schoolfee.billing.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "invoice_sequences")
public class InvoiceSequence {
	@Id
	@Column(name = "sequence_year")
	private Integer year;
	@Column(name = "next_number", nullable = false)
	private Long nextValue;

	protected InvoiceSequence() {
	}

	public InvoiceSequence(Integer year) {
		this.year = year;
		this.nextValue = 1L;
	}

	public Integer getYear() {
		return year;
	}

	public Long getNextValue() {
		return nextValue;
	}

	public long consume() {
		return nextValue++;
	}
}
