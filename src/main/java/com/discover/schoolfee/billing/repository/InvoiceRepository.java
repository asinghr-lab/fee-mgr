package com.discover.schoolfee.billing.repository;

import com.discover.schoolfee.billing.domain.*;
import com.discover.schoolfee.billing.dto.BillingListResponses.InvoiceListResponse;
import com.discover.schoolfee.school.domain.FeeFrequency;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
	Optional<Invoice> findByInvoiceNumber(String number);

	@Query("select case when count(i)>0 then true else false end from Invoice i where i.student.id=:studentId and i.academicYear.id=:academicYearId and i.frequency=:frequency and i.billingYear=:year and ((:month is null and i.billingMonth is null) or i.billingMonth=:month) and ((:quarter is null and i.billingQuarter is null) or i.billingQuarter=:quarter) and ((:half is null and i.billingHalf is null) or i.billingHalf=:half) and i.status=com.discover.schoolfee.billing.domain.InvoiceStatus.ISSUED")
	boolean existsIssuedPeriod(@Param("studentId") Long studentId, @Param("academicYearId") Long academicYearId,
			@Param("frequency") FeeFrequency frequency, @Param("year") Integer year, @Param("month") Integer month,
			@Param("quarter") Integer quarter, @Param("half") Integer half);

	boolean existsByStudentIdAndAcademicYearIdAndFrequencyAndStatus(Long studentId, Long academicYearId,
			FeeFrequency frequency, InvoiceStatus status);

	@Query("select new com.discover.schoolfee.billing.dto.BillingListResponses$InvoiceListResponse(i.id,i.invoiceNumber,s.id,s.admissionNumber,concat(s.firstName,' ',coalesce(s.lastName,'')),g.name,i.frequency,i.billingYear,i.billingMonth,i.billingQuarter,i.billingHalf,i.generationDate,i.grossAmount,i.discountAmount,i.netAmount,i.status,i.modifiedAt) from Invoice i join i.student s join i.grade g where (:search is null or :search='' or lower(i.invoiceNumber) like lower(concat('%',:search,'%')) or lower(s.admissionNumber) like lower(concat('%',:search,'%'))) and (:status is null or i.status=:status) order by i.modifiedAt desc,i.id desc")
	Page<InvoiceListResponse> search(String search, InvoiceStatus status, Pageable pageable);

	@Query("select i from Invoice i where i.id=:id")
	Optional<Invoice> findDetail(Long id);

	@Query("select i from Invoice i where i.student.id=:studentId and i.status=com.discover.schoolfee.billing.domain.InvoiceStatus.CANCELLED and i.replacementInvoice is null order by i.modifiedAt desc,i.id desc")
	List<Invoice> findUnlinkedCancelledForStudent(Long studentId);
}
