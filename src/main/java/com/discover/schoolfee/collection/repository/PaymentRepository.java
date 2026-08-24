package com.discover.schoolfee.collection.repository;

import com.discover.schoolfee.collection.domain.Payment;
import com.discover.schoolfee.collection.dto.CollectionListResponses.PaymentListResponse;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.*;

public interface PaymentRepository extends JpaRepository<Payment,Long> {
    Optional<Payment> findByReceiptNumber(String receiptNumber);
    @Query("select new com.discover.schoolfee.collection.dto.CollectionListResponses$PaymentListResponse(p.id,p.receiptNumber,s.id,s.admissionNumber,concat(s.firstName,' ',coalesce(s.lastName,'')),p.amount,p.paymentDate,p.paymentMethod,p.referenceNumber,p.createdAt,p.modifiedAt) from Payment p join p.student s where (:search is null or :search='' or lower(p.receiptNumber) like lower(concat('%',:search,'%')) or lower(s.admissionNumber) like lower(concat('%',:search,'%'))) order by p.modifiedAt desc,p.id desc")
    Page<PaymentListResponse> search(@Param("search") String search, Pageable pageable);
    @Query("select coalesce(sum(p.amount),0) from Payment p where p.student.id=:studentId")
    BigDecimal sumReceived(@Param("studentId") Long studentId);
    @Query("select coalesce(sum(a.amount),0) from PaymentAllocation a where a.payment.student.id=:studentId")
    BigDecimal sumAllocated(@Param("studentId") Long studentId);
    @Query("select coalesce(sum(p.amount),0) from Payment p where p.student.id=:studentId and p.id=:paymentId")
    BigDecimal paymentAmount(@Param("studentId") Long studentId,@Param("paymentId") Long paymentId);
}
