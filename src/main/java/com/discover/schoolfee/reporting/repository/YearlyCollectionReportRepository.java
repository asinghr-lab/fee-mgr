package com.discover.schoolfee.reporting.repository;

import com.discover.schoolfee.billing.domain.Invoice;
import com.discover.schoolfee.billing.domain.InvoiceStatus;
import com.discover.schoolfee.reporting.dto.YearlyCollectionReportDtos.GradeYearlyCollectionAggregate;
import com.discover.schoolfee.school.domain.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface YearlyCollectionReportRepository extends JpaRepository<Invoice, Long> {

    @Query("""
        select new com.discover.schoolfee.reporting.dto.YearlyCollectionReportDtos$GradeYearlyCollectionAggregate(
            g.id, g.name,
            coalesce((select sum(i1.netAmount) from com.discover.schoolfee.billing.domain.Invoice i1
                      where i1.grade.id = g.id and i1.academicYear.id = :academicYearId
                        and i1.status = :invoiceStatus
                        and i1.frequency = com.discover.schoolfee.school.domain.FeeFrequency.ONE_TIME
                        and i1.generationDate between :startDate and :endDate), 0),
            coalesce((select sum(i2.netAmount) from com.discover.schoolfee.billing.domain.Invoice i2
                      where i2.grade.id = g.id and i2.academicYear.id = :academicYearId
                        and i2.status = :invoiceStatus
                        and i2.frequency = com.discover.schoolfee.school.domain.FeeFrequency.ANNUAL
                        and i2.generationDate between :startDate and :endDate), 0),
            coalesce((select sum(i3.netAmount) from com.discover.schoolfee.billing.domain.Invoice i3
                      where i3.grade.id = g.id and i3.academicYear.id = :academicYearId
                        and i3.status = :invoiceStatus
                        and i3.frequency = com.discover.schoolfee.school.domain.FeeFrequency.HALF_YEARLY
                        and i3.generationDate between :startDate and :endDate), 0),
            coalesce((select sum(i4.netAmount) from com.discover.schoolfee.billing.domain.Invoice i4
                      where i4.grade.id = g.id and i4.academicYear.id = :academicYearId
                        and i4.status = :invoiceStatus
                        and i4.frequency = com.discover.schoolfee.school.domain.FeeFrequency.QUARTERLY
                        and i4.generationDate between :startDate and :endDate), 0),
            coalesce((select sum(i5.netAmount) from com.discover.schoolfee.billing.domain.Invoice i5
                      where i5.grade.id = g.id and i5.academicYear.id = :academicYearId
                        and i5.status = :invoiceStatus
                        and i5.frequency = com.discover.schoolfee.school.domain.FeeFrequency.MONTHLY
                        and ((i5.billingYear > :startYear and i5.billingYear < :endYear)
                          or (i5.billingYear = :startYear and i5.billingMonth >= :startMonth)
                          or (i5.billingYear = :endYear and i5.billingMonth <= :endMonth))), 0),
            coalesce((select sum(p.amount) from com.discover.schoolfee.collection.domain.Payment p
                      where p.student.id in
                        (select e.student.id from com.discover.schoolfee.school.domain.StudentEnrollment e
                         where e.academicYear.id = :academicYearId
                           and e.grade.id = g.id
                           and e.status = :enrollmentStatus
                           and e.enrollmentDate <= :endDate)
                        and p.paymentDate between :startDate and :endDate), 0)
        )
        from com.discover.schoolfee.school.domain.Grade g
        where g.active = true
        order by g.displayOrder asc, g.id asc
        """)
    List<GradeYearlyCollectionAggregate> gradeRows(
            @Param("academicYearId") Long academicYearId,
            @Param("invoiceStatus") InvoiceStatus invoiceStatus,
            @Param("enrollmentStatus") EnrollmentStatus enrollmentStatus,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("startYear") Integer startYear,
            @Param("startMonth") Integer startMonth,
            @Param("endYear") Integer endYear,
            @Param("endMonth") Integer endMonth);
}
