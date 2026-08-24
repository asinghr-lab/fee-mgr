package com.discover.schoolfee.collection.domain;

import com.discover.schoolfee.common.domain.AuditableEntity;
import com.discover.schoolfee.school.domain.Student;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name="payments", indexes={
        @Index(name="idx_payment_receipt", columnList="receipt_number", unique=true),
        @Index(name="idx_payment_student", columnList="student_id,created_at"),
        @Index(name="idx_payment_creation", columnList="created_at")
})
public class Payment extends AuditableEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="receipt_number", nullable=false, unique=true, length=40)
    private String receiptNumber;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="student_id", nullable=false)
    private Student student;
    @Column(nullable=false, precision=12, scale=2)
    private BigDecimal amount;
    @Column(name="payment_date", nullable=false)
    private LocalDate paymentDate;
    @Enumerated(EnumType.STRING) @Column(name="payment_method", nullable=false, length=30)
    private PaymentMethod paymentMethod;
    @Column(length=100) private String referenceNumber;
    @Column(length=500) private String remarks;

    protected Payment() {}

    public Payment(String receiptNumber, Student student, BigDecimal amount, LocalDate paymentDate,
                   PaymentMethod paymentMethod, String referenceNumber, String remarks) {
        this.receiptNumber=receiptNumber; this.student=student; this.amount=amount;
        this.paymentDate=paymentDate; this.paymentMethod=paymentMethod;
        this.referenceNumber=referenceNumber; this.remarks=remarks;
    }
    public Long getId(){return id;} public String getReceiptNumber(){return receiptNumber;}
    public Student getStudent(){return student;} public BigDecimal getAmount(){return amount;}
    public LocalDate getPaymentDate(){return paymentDate;} public PaymentMethod getPaymentMethod(){return paymentMethod;}
    public String getReferenceNumber(){return referenceNumber;} public String getRemarks(){return remarks;}
}
