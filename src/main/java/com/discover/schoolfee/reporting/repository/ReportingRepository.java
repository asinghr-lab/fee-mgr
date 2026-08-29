package com.discover.schoolfee.reporting.repository;

import com.discover.schoolfee.billing.domain.InvoiceStatus;
import com.discover.schoolfee.reporting.dto.ReportingDtos.*;
import com.discover.schoolfee.billing.domain.Invoice;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ReportingRepository extends JpaRepository<Invoice, Long> {
	@Query("select coalesce(sum(p.amount),0) from com.discover.schoolfee.collection.domain.Payment p where p.paymentDate=:date")
	BigDecimal collectionOn(@Param("date") LocalDate date);

	@Query("select coalesce(sum(p.amount),0) from com.discover.schoolfee.collection.domain.Payment p where p.paymentDate between :from and :to")
	BigDecimal collectionBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

	@Query("select coalesce(sum(p.amount),0) from com.discover.schoolfee.collection.domain.Payment p where p.student.id=:studentId and p.paymentDate between :from and :to")
	BigDecimal collectionBetweenForStudent(@Param("studentId") Long studentId, @Param("from") LocalDate from,
			@Param("to") LocalDate to);

	@Query("select coalesce(sum(i.netAmount),0) from Invoice i where i.status=:status and i.generationDate between :from and :to")
	BigDecimal invoiceNetBetween(@Param("status") InvoiceStatus status, @Param("from") LocalDate from,
			@Param("to") LocalDate to);

	@Query("select coalesce(sum(a.amount),0) from com.discover.schoolfee.collection.domain.PaymentAllocation a where a.invoice.status=:status and a.invoice.generationDate between :from and :to")
	BigDecimal allocatedBetween(@Param("status") InvoiceStatus status, @Param("from") LocalDate from,
			@Param("to") LocalDate to);

	@Query("select coalesce(sum(p.amount),0) from com.discover.schoolfee.collection.domain.Payment p where p.paymentDate between :from and :to")
	BigDecimal paymentsBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

	@Query("select coalesce(sum(a.amount),0) from com.discover.schoolfee.collection.domain.PaymentAllocation a where a.payment.paymentDate between :from and :to")
	BigDecimal allocationsBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

	@Query("select new com.discover.schoolfee.reporting.dto.ReportingDtos$GenerationTotalsProjection(coalesce(sum(i.grossAmount),0), coalesce(sum(i.discountAmount),0), coalesce(sum(i.netAmount),0), count(i)) from Invoice i where i.status=com.discover.schoolfee.billing.domain.InvoiceStatus.ISSUED and i.generationDate between :from and :to")
	GenerationTotalsProjection generationTotals(@Param("from") LocalDate from, @Param("to") LocalDate to);

	@Query("select new com.discover.schoolfee.reporting.dto.ReportingDtos$GradeStudentProjection(g.id,g.name,count(distinct e.student.id)) from com.discover.schoolfee.school.domain.Grade g left join com.discover.schoolfee.school.domain.StudentEnrollment e on e.grade.id=g.id and e.academicYear.id=:academicYearId and e.status=com.discover.schoolfee.school.domain.EnrollmentStatus.ACTIVE where g.active=true group by g.id,g.name,g.displayOrder order by g.displayOrder")
	List<GradeStudentProjection> gradeStudents(@Param("academicYearId") Long academicYearId);

	@Query("select new com.discover.schoolfee.reporting.dto.ReportingDtos$GradeAmountProjection(g.id,coalesce(sum(i.netAmount),0)) from Invoice i join i.grade g where i.status=com.discover.schoolfee.billing.domain.InvoiceStatus.ISSUED and i.generationDate between :from and :to group by g.id")
	List<GradeAmountProjection> gradeInvoices(@Param("from") LocalDate from, @Param("to") LocalDate to);

	@Query("select new com.discover.schoolfee.reporting.dto.ReportingDtos$GradeAmountProjection(g.id,coalesce(sum(a.amount),0)) from com.discover.schoolfee.collection.domain.PaymentAllocation a join a.invoice i join i.grade g where i.status=com.discover.schoolfee.billing.domain.InvoiceStatus.ISSUED and i.generationDate between :from and :to group by g.id")
	List<GradeAmountProjection> gradeAllocations(@Param("from") LocalDate from, @Param("to") LocalDate to);

	@Query("select new com.discover.schoolfee.reporting.dto.ReportingDtos$GradeAmountProjection(e.grade.id,coalesce(sum(p.amount),0)) from com.discover.schoolfee.school.domain.StudentEnrollment e join com.discover.schoolfee.collection.domain.Payment p on p.student.id=e.student.id where e.academicYear.id=:academicYearId and e.status=com.discover.schoolfee.school.domain.EnrollmentStatus.ACTIVE and p.paymentDate between :from and :to group by e.grade.id")
	List<GradeAmountProjection> gradePayments(@Param("academicYearId") Long academicYearId,
			@Param("from") LocalDate from, @Param("to") LocalDate to);

	@Query("select new com.discover.schoolfee.reporting.dto.ReportingDtos$GradeAmountProjection(e.grade.id,coalesce(sum(a.amount),0)) from com.discover.schoolfee.school.domain.StudentEnrollment e join com.discover.schoolfee.collection.domain.Payment p on p.student.id=e.student.id join com.discover.schoolfee.collection.domain.PaymentAllocation a on a.payment.id=p.id where e.academicYear.id=:academicYearId and e.status=com.discover.schoolfee.school.domain.EnrollmentStatus.ACTIVE and p.paymentDate between :from and :to group by e.grade.id")
	List<GradeAmountProjection> gradePaymentAllocations(@Param("academicYearId") Long academicYearId,
			@Param("from") LocalDate from, @Param("to") LocalDate to);

	@Query("select new com.discover.schoolfee.reporting.dto.ReportingDtos$FrequencySummary(str(i.frequency),count(i),coalesce(sum(i.netAmount),0)) from Invoice i where i.status=com.discover.schoolfee.billing.domain.InvoiceStatus.ISSUED and i.generationDate between :from and :to group by i.frequency order by i.frequency")
	List<FrequencySummary> frequencySummary(@Param("from") LocalDate from, @Param("to") LocalDate to);

	@Query("select new com.discover.schoolfee.reporting.dto.ReportingDtos$RecentInvoice(i.id,i.invoiceNumber,s.admissionNumber,concat(s.firstName,' ',coalesce(s.lastName,'')),g.name,str(i.status),str(i.frequency),i.billingYear,i.billingMonth,i.generationDate,i.netAmount,i.modifiedAt) from Invoice i join i.student s join i.grade g where i.status=:status and (:gradeId is null or g.id=:gradeId) and (:month is null or i.billingMonth=:month) and (:search is null or :search='' or lower(i.invoiceNumber) like lower(concat('%',:search,'%')) or lower(s.admissionNumber) like lower(concat('%',:search,'%'))) and (:beforeDate is null or i.modifiedAt < :beforeDate or (i.modifiedAt=:beforeDate and i.id < :beforeId)) order by i.modifiedAt desc,i.id desc")
	List<RecentInvoice> recentAfter(@Param("status") InvoiceStatus status, @Param("gradeId") Long gradeId,
			@Param("month") Integer month, @Param("search") String search,
			@Param("beforeDate") LocalDateTime beforeDate, @Param("beforeId") Long beforeId, Pageable pageable);

	@Query("select new com.discover.schoolfee.reporting.dto.ReportingDtos$RecentInvoice(i.id,i.invoiceNumber,s.admissionNumber,concat(s.firstName,' ',coalesce(s.lastName,'')),g.name,str(i.status),str(i.frequency),i.billingYear,i.billingMonth,i.generationDate,i.netAmount,i.modifiedAt) from Invoice i join i.student s join i.grade g where i.status=:status and (:gradeId is null or g.id=:gradeId) and (:month is null or i.billingMonth=:month) and (:search is null or :search='' or lower(i.invoiceNumber) like lower(concat('%',:search,'%')) or lower(s.admissionNumber) like lower(concat('%',:search,'%'))) and (:afterDate is null or i.modifiedAt > :afterDate or (i.modifiedAt=:afterDate and i.id > :afterId)) order by i.modifiedAt asc,i.id asc")
	List<RecentInvoice> recentBefore(@Param("status") InvoiceStatus status, @Param("gradeId") Long gradeId,
			@Param("month") Integer month, @Param("search") String search, @Param("afterDate") LocalDateTime afterDate,
			@Param("afterId") Long afterId, Pageable pageable);

	@Query("select case when count(i)>0 then true else false end from Invoice i join i.grade g join i.student s where i.status=:status and (:gradeId is null or g.id=:gradeId) and (:month is null or i.billingMonth=:month) and (:search is null or :search='' or lower(i.invoiceNumber) like lower(concat('%',:search,'%')) or lower(s.admissionNumber) like lower(concat('%',:search,'%'))) and (i.modifiedAt>:date or (i.modifiedAt=:date and i.id>:id))")
	boolean existsNewer(@Param("status") InvoiceStatus status, @Param("gradeId") Long gradeId,
			@Param("month") Integer month, @Param("search") String search, @Param("date") LocalDateTime date,
			@Param("id") Long id);

	@Query("select case when count(i)>0 then true else false end from Invoice i join i.grade g join i.student s where i.status=:status and (:gradeId is null or g.id=:gradeId) and (:month is null or i.billingMonth=:month) and (:search is null or :search='' or lower(i.invoiceNumber) like lower(concat('%',:search,'%')) or lower(s.admissionNumber) like lower(concat('%',:search,'%'))) and (i.modifiedAt<:date or (i.modifiedAt=:date and i.id<:id))")
	boolean existsOlder(@Param("status") InvoiceStatus status, @Param("gradeId") Long gradeId,
			@Param("month") Integer month, @Param("search") String search, @Param("date") LocalDateTime date,
			@Param("id") Long id);

	@Query("select new com.discover.schoolfee.reporting.dto.ReportingDtos$YtdComponent"
			+ "(i.feeComponentCode,i.feeComponentName,sum(i.amount),sum(i.discountAmount),sum(i.netAmount)) "
			+ "from com.discover.schoolfee.billing.domain.InvoiceItem i where i.invoice.student.id=:studentId "
			+ "and i.invoice.status=com.discover.schoolfee.billing.domain.InvoiceStatus.ISSUED "
			+ "and i.invoice.generationDate between :from and :to group by i.feeComponentCode,i.feeComponentName "
			+ "order by i.feeComponentCode")
	List<YtdComponent> ytdComponents(@Param("studentId") Long studentId, @Param("from") LocalDate from,
			@Param("to") LocalDate to);

	@Query("select coalesce(sum(a.amount),0) from com.discover.schoolfee.collection.domain.PaymentAllocation a where a.payment.student.id=:studentId and a.invoice.status=com.discover.schoolfee.billing.domain.InvoiceStatus.ISSUED and a.invoice.generationDate between :from and :to")
	BigDecimal allocatedForStudent(@Param("studentId") Long studentId, @Param("from") LocalDate from,
			@Param("to") LocalDate to);

	@Query("select new com.discover.schoolfee.reporting.dto.ReportingDtos$InvoiceSummaryProjection(count(i),coalesce(sum(i.grossAmount),0),coalesce(sum(i.discountAmount),0),coalesce(sum(i.netAmount),0),coalesce((select sum(a.amount) from com.discover.schoolfee.collection.domain.PaymentAllocation a where a.invoice.status=com.discover.schoolfee.billing.domain.InvoiceStatus.ISSUED and a.invoice.generationDate between :from and :to),0)) from Invoice i where i.status=com.discover.schoolfee.billing.domain.InvoiceStatus.ISSUED and i.generationDate between :from and :to")
	InvoiceSummaryProjection invoiceSummary(@Param("from") LocalDate from, @Param("to") LocalDate to);

	@Query("select new com.discover.schoolfee.reporting.dto.ReportingDtos$PaymentSummaryProjection(count(p),coalesce(sum(p.amount),0),coalesce((select sum(a.amount) from com.discover.schoolfee.collection.domain.PaymentAllocation a where a.payment.paymentDate between :from and :to),0)) from com.discover.schoolfee.collection.domain.Payment p where p.paymentDate between :from and :to")
	PaymentSummaryProjection paymentSummary(@Param("from") LocalDate from, @Param("to") LocalDate to);

	@Query("select new com.discover.schoolfee.reporting.dto.ReportingDtos$StudentIdentityProjection(s.id,s.admissionNumber,concat(s.firstName,' ',coalesce(s.lastName,''))) from com.discover.schoolfee.school.domain.Student s where s.id=:studentId")
	StudentIdentityProjection studentIdentity(@Param("studentId") Long studentId);
}
