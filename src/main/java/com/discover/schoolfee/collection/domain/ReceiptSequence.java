package com.discover.schoolfee.collection.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "receipt_sequences", uniqueConstraints = @UniqueConstraint(name = "uk_receipt_sequence_period", columnNames = {
		"year", "month" }))
public class ReceiptSequence {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(name = "sequence_year", nullable = false)
	private Integer year;
	@Column(name = "sequence_month", nullable = false)
	private Integer month;
	@Column(name = "next_number", nullable = false)
	private Long nextNumber = 1L;

	protected ReceiptSequence() {
	}

	public ReceiptSequence(Integer year, Integer month) {
		this.year = year;
		this.month = month;
	}

	public Long getId() {
		return id;
	}

	public Integer getYear() {
		return year;
	}

	public Integer getMonth() {
		return month;
	}

	public long consume() {
		return nextNumber++;
	}
}
