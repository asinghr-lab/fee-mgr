package com.discover.schoolfee.billing.domain;
import com.discover.schoolfee.common.domain.AuditableEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="discount_requests", uniqueConstraints=@UniqueConstraint(name="uk_discount_request_invoice",columnNames="invoice_id"))
public class DiscountRequest extends AuditableEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="invoice_id",nullable=false,unique=true) private Invoice invoice;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private RequestStatus status=RequestStatus.PENDING;
 @Column(length=500) private String reason;
 @Column(name="approved_by",length=100) private String approvedBy;
 @Column(name="approved_at") private LocalDateTime approvedAt;
 protected DiscountRequest(){} public DiscountRequest(Invoice invoice,String reason){this.invoice=invoice;this.reason=reason;}
 public Long getId(){return id;} public Invoice getInvoice(){return invoice;} public RequestStatus getStatus(){return status;} public String getReason(){return reason;} public String getApprovedBy(){return approvedBy;} public LocalDateTime getApprovedAt(){return approvedAt;}
 public void decide(RequestStatus s,String by){if(s==RequestStatus.PENDING) throw new IllegalArgumentException("Final decision is required."); status=s; approvedBy=by; approvedAt=LocalDateTime.now();}
}
