package com.discover.schoolfee.reporting.repository;

import com.discover.schoolfee.billing.domain.Invoice;
import com.discover.schoolfee.billing.domain.InvoiceStatus;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.*;
import com.discover.schoolfee.school.domain.EnrollmentStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface MonthlyReportRepository extends JpaRepository<Invoice, Long> {

    @Query("""
        select new com.discover.schoolfee.reporting.dto.MonthlyReportDtos$GradeAmountProjection(
            g.id, g.name, coalesce(sum(i.netAmount), 0)
        )
        from com.discover.schoolfee.billing.domain.Invoice i
        join i.grade g
        where i.status = :invoiceStatus
          and i.academicYear.id = :academicYearId
          and i.billingYear = :billingYear
          and i.billingMonth = :billingMonth
        group by g.id, g.name
        """)
    List<GradeAmountProjection> monthlyInvoices(@Param("invoiceStatus") InvoiceStatus invoiceStatus,
                                                 @Param("academicYearId") Long academicYearId,
                                                 @Param("billingYear") Integer billingYear,
                                                 @Param("billingMonth") Integer billingMonth);

    @Query("""
        select new com.discover.schoolfee.reporting.dto.MonthlyReportDtos$GradeAmountProjection(
            g.id, g.name, coalesce(sum(a.amount), 0)
        )
        from com.discover.schoolfee.collection.domain.PaymentAllocation a
        join a.invoice i
        join i.grade g
        where i.status = :invoiceStatus
          and i.academicYear.id = :academicYearId
          and i.billingYear = :billingYear
          and i.billingMonth = :billingMonth
        group by g.id, g.name
        """)
    List<GradeAmountProjection> monthlyAllocations(@Param("invoiceStatus") InvoiceStatus invoiceStatus,
                                                    @Param("academicYearId") Long academicYearId,
                                                    @Param("billingYear") Integer billingYear,
                                                    @Param("billingMonth") Integer billingMonth);

    @Query("""
        select new com.discover.schoolfee.reporting.dto.MonthlyReportDtos$GradeAmountProjection(
            g.id, g.name, coalesce(sum(p.amount), 0)
        )
        from com.discover.schoolfee.school.domain.StudentEnrollment e
        join e.grade g
        join e.student s
        join com.discover.schoolfee.collection.domain.Payment p on p.student.id = s.id
        where e.academicYear.id = :academicYearId
          and e.status = :enrollmentStatus
          and e.enrollmentDate <= :monthEnd
        group by g.id, g.name
        """)
    List<GradeAmountProjection> studentPaymentsByGrade(@Param("academicYearId") Long academicYearId,
                                                        @Param("enrollmentStatus") EnrollmentStatus enrollmentStatus,
                                                        @Param("monthEnd") LocalDate monthEnd);

    @Query("""
        select new com.discover.schoolfee.reporting.dto.MonthlyReportDtos$GradeAmountProjection(
            g.id, g.name, coalesce(sum(a.amount), 0)
        )
        from com.discover.schoolfee.school.domain.StudentEnrollment e
        join e.grade g
        join e.student s
        join com.discover.schoolfee.collection.domain.PaymentAllocation a on a.payment.student.id = s.id
        join a.invoice i
        where e.academicYear.id = :academicYearId
          and e.status = :enrollmentStatus
          and e.enrollmentDate <= :monthEnd
          and i.status = :invoiceStatus
        group by g.id, g.name
        """)
    List<GradeAmountProjection> validAllocatedPaymentsByGrade(@Param("academicYearId") Long academicYearId,
                                                               @Param("enrollmentStatus") EnrollmentStatus enrollmentStatus,
                                                               @Param("monthEnd") LocalDate monthEnd,
                                                               @Param("invoiceStatus") InvoiceStatus invoiceStatus);

    @Query("""
        select new com.discover.schoolfee.reporting.dto.MonthlyReportDtos$StudentCollectionAggregate(
            s.id,
            s.admissionNumber,
            concat(s.firstName, ' ', coalesce(s.lastName, '')),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i
                      where i.student.id = s.id
                        and i.status = :invoiceStatus
                        and i.academicYear.id = :academicYearId
                        and i.billingYear = :billingYear
                        and i.billingMonth = :billingMonth), 0),
            coalesce((select sum(a.amount) from com.discover.schoolfee.collection.domain.PaymentAllocation a
                      where a.invoice.student.id = s.id
                        and a.invoice.status = :invoiceStatus
                        and a.invoice.academicYear.id = :academicYearId
                        and a.invoice.billingYear = :billingYear
                        and a.invoice.billingMonth = :billingMonth), 0),
            coalesce((select sum(p.amount) from com.discover.schoolfee.collection.domain.Payment p
                      where p.student.id = s.id), 0)
              - coalesce((select sum(a2.amount) from com.discover.schoolfee.collection.domain.PaymentAllocation a2
                          where a2.payment.student.id = s.id
                            and a2.invoice.status = :invoiceStatus), 0),
            s.modifiedAt
        )
        from com.discover.schoolfee.school.domain.StudentEnrollment e
        join e.student s
        where e.academicYear.id = :academicYearId
          and e.grade.id = :gradeId
          and e.status = :enrollmentStatus
          and e.enrollmentDate <= :monthEnd
          and (:beforeDate is null or s.modifiedAt < :beforeDate or (s.modifiedAt = :beforeDate and s.id < :beforeId))
        order by s.modifiedAt desc, s.id desc
        """)
    List<StudentCollectionAggregate> studentsAfter(@Param("academicYearId") Long academicYearId,
                                               @Param("gradeId") Long gradeId,
                                               @Param("enrollmentStatus") EnrollmentStatus enrollmentStatus,
                                               @Param("monthEnd") LocalDate monthEnd,
                                               @Param("billingYear") Integer billingYear,
                                               @Param("billingMonth") Integer billingMonth,
                                               @Param("invoiceStatus") InvoiceStatus invoiceStatus,
                                               @Param("beforeDate") LocalDateTime beforeDate,
                                               @Param("beforeId") Long beforeId,
                                               Pageable pageable);

    @Query("""
        select new com.discover.schoolfee.reporting.dto.MonthlyReportDtos$StudentCollectionAggregate(
            s.id,
            s.admissionNumber,
            concat(s.firstName, ' ', coalesce(s.lastName, '')),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i
                      where i.student.id = s.id
                        and i.status = :invoiceStatus
                        and i.academicYear.id = :academicYearId
                        and i.billingYear = :billingYear
                        and i.billingMonth = :billingMonth), 0),
            coalesce((select sum(a.amount) from com.discover.schoolfee.collection.domain.PaymentAllocation a
                      where a.invoice.student.id = s.id
                        and a.invoice.status = :invoiceStatus
                        and a.invoice.academicYear.id = :academicYearId
                        and a.invoice.billingYear = :billingYear
                        and a.invoice.billingMonth = :billingMonth), 0),
            coalesce((select sum(p.amount) from com.discover.schoolfee.collection.domain.Payment p
                      where p.student.id = s.id), 0)
              - coalesce((select sum(a2.amount) from com.discover.schoolfee.collection.domain.PaymentAllocation a2
                          where a2.payment.student.id = s.id
                            and a2.invoice.status = :invoiceStatus), 0),
            s.modifiedAt
        )
        from com.discover.schoolfee.school.domain.StudentEnrollment e
        join e.student s
        where e.academicYear.id = :academicYearId
          and e.grade.id = :gradeId
          and e.status = :enrollmentStatus
          and e.enrollmentDate <= :monthEnd
          and (:afterDate is null or s.modifiedAt > :afterDate or (s.modifiedAt = :afterDate and s.id > :afterId))
        order by s.modifiedAt asc, s.id asc
        """)
    List<StudentCollectionAggregate> studentsBefore(@Param("academicYearId") Long academicYearId,
                                                @Param("gradeId") Long gradeId,
                                                @Param("enrollmentStatus") EnrollmentStatus enrollmentStatus,
                                                @Param("monthEnd") LocalDate monthEnd,
                                                @Param("billingYear") Integer billingYear,
                                                @Param("billingMonth") Integer billingMonth,
                                                @Param("invoiceStatus") InvoiceStatus invoiceStatus,
                                                @Param("afterDate") LocalDateTime afterDate,
                                                @Param("afterId") Long afterId,
                                                Pageable pageable);

    @Query("""
        select case when count(s) > 0 then true else false end
        from com.discover.schoolfee.school.domain.StudentEnrollment e join e.student s
        where e.academicYear.id = :academicYearId
          and e.grade.id = :gradeId
          and e.status = :enrollmentStatus
          and e.enrollmentDate <= :monthEnd
          and (s.modifiedAt > :date or (s.modifiedAt = :date and s.id > :id))
        """)
    boolean existsNewerStudent(@Param("academicYearId") Long academicYearId,
                                @Param("gradeId") Long gradeId,
                                @Param("enrollmentStatus") EnrollmentStatus enrollmentStatus,
                                @Param("monthEnd") LocalDate monthEnd,
                                @Param("date") LocalDateTime date,
                                @Param("id") Long id);

    @Query("""
        select case when count(s) > 0 then true else false end
        from com.discover.schoolfee.school.domain.StudentEnrollment e join e.student s
        where e.academicYear.id = :academicYearId
          and e.grade.id = :gradeId
          and e.status = :enrollmentStatus
          and e.enrollmentDate <= :monthEnd
          and (s.modifiedAt < :date or (s.modifiedAt = :date and s.id < :id))
        """)
    boolean existsOlderStudent(@Param("academicYearId") Long academicYearId,
                                @Param("gradeId") Long gradeId,
                                @Param("enrollmentStatus") EnrollmentStatus enrollmentStatus,
                                @Param("monthEnd") LocalDate monthEnd,
                                @Param("date") LocalDateTime date,
                                @Param("id") Long id);

    @Query("""
        select new com.discover.schoolfee.reporting.dto.MonthlyReportDtos$StudentMonthlyAggregate(
            i.billingYear, i.billingMonth,
            coalesce(sum(i.grossAmount), 0),
            coalesce(sum(i.discountAmount), 0),
            coalesce(sum(i.netAmount), 0)
        )
        from com.discover.schoolfee.billing.domain.Invoice i
        where i.student.id = :studentId
          and i.academicYear.id = :academicYearId
          and i.status = :invoiceStatus
          and i.frequency = com.discover.schoolfee.school.domain.FeeFrequency.MONTHLY
          and i.billingMonth is not null
        group by i.billingYear, i.billingMonth
        order by i.billingYear, i.billingMonth
        """)
    List<StudentMonthlyAggregate> studentMonthlyInvoices(@Param("studentId") Long studentId,
                                                          @Param("academicYearId") Long academicYearId,
                                                          @Param("invoiceStatus") InvoiceStatus invoiceStatus);

    @Query("""
        select new com.discover.schoolfee.reporting.dto.MonthlyReportDtos$StudentInvoiceFrequencyAggregate(
            year(i.generationDate), month(i.generationDate), i.frequency,
            coalesce(sum(i.grossAmount), 0),
            coalesce(sum(i.discountAmount), 0)
        )
        from com.discover.schoolfee.billing.domain.Invoice i
        where i.student.id = :studentId
          and i.academicYear.id = :academicYearId
          and i.status = :invoiceStatus
          and i.frequency <> com.discover.schoolfee.school.domain.FeeFrequency.MONTHLY
          and i.generationDate between :startDate and :endDate
        group by year(i.generationDate), month(i.generationDate), i.frequency
        order by year(i.generationDate), month(i.generationDate), i.frequency
        """)
    List<StudentInvoiceFrequencyAggregate> studentNonMonthlyInvoicesByGenerationMonth(
            @Param("studentId") Long studentId,
            @Param("academicYearId") Long academicYearId,
            @Param("invoiceStatus") InvoiceStatus invoiceStatus,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("""
        select new com.discover.schoolfee.reporting.dto.MonthlyReportDtos$StudentPaymentMonthlyAggregate(
            year(p.paymentDate), month(p.paymentDate), coalesce(sum(p.amount), 0)
        )
        from com.discover.schoolfee.collection.domain.Payment p
        where p.student.id = :studentId
          and p.paymentDate between :startDate and :endDate
        group by year(p.paymentDate), month(p.paymentDate)
        order by year(p.paymentDate), month(p.paymentDate)
        """)
    List<StudentPaymentMonthlyAggregate> studentPaymentsByMonth(@Param("studentId") Long studentId,
                                                                  @Param("startDate") LocalDate startDate,
                                                                  @Param("endDate") LocalDate endDate);

    @Query("""
        select new com.discover.schoolfee.reporting.dto.MonthlyReportDtos$StudentIdentity(
            s.admissionNumber, concat(s.firstName, ' ', coalesce(s.lastName, ''))
        )
        from com.discover.schoolfee.school.domain.Student s
        where s.id = :studentId
        """)
    java.util.Optional<StudentIdentity> studentIdentity(@Param("studentId") Long studentId);

    @Query("""
        select case when count(e) > 0 then true else false end
        from com.discover.schoolfee.school.domain.StudentEnrollment e
        where e.student.id = :studentId
          and e.academicYear.id = :academicYearId
          and e.grade.id = :gradeId
        """)
    boolean studentBelongsToGradeInAcademicYear(@Param("studentId") Long studentId,
                                                 @Param("academicYearId") Long academicYearId,
                                                 @Param("gradeId") Long gradeId);

    @Query("select g.name from com.discover.schoolfee.school.domain.Grade g where g.id = :gradeId")
    java.util.Optional<String> gradeName(@Param("gradeId") Long gradeId);

    @Query("""
        select new com.discover.schoolfee.reporting.dto.MonthlyReportDtos$YearlyGradeCollectionAggregate(
            s.id,
            s.admissionNumber,
            concat(s.firstName, ' ', coalesce(s.lastName, '')),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i
                      where i.student.id = s.id and i.status = :invoiceStatus
                        and i.frequency = com.discover.schoolfee.school.domain.FeeFrequency.ONE_TIME
                        and i.generationDate between :startDate and :endDate), 0),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i
                      where i.student.id = s.id and i.status = :invoiceStatus
                        and i.frequency = com.discover.schoolfee.school.domain.FeeFrequency.ANNUAL
                        and i.generationDate between :startDate and :endDate), 0),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i
                      where i.student.id = s.id and i.status = :invoiceStatus
                        and i.frequency = com.discover.schoolfee.school.domain.FeeFrequency.HALF_YEARLY
                        and i.generationDate between :startDate and :endDate), 0),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i
                      where i.student.id = s.id and i.status = :invoiceStatus
                        and i.frequency = com.discover.schoolfee.school.domain.FeeFrequency.QUARTERLY
                        and i.generationDate between :startDate and :endDate), 0),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i
                      where i.student.id = s.id and i.status = :invoiceStatus
                        and i.frequency = com.discover.schoolfee.school.domain.FeeFrequency.MONTHLY
                        and ((i.billingYear = :startYear and i.billingMonth >= :startMonth)
                          or (i.billingYear = :endYear and i.billingMonth <= :endMonth))), 0),
            coalesce((select sum(p.amount) from com.discover.schoolfee.collection.domain.Payment p
                      where p.student.id = s.id and p.paymentDate between :startDate and :endDate), 0),
            s.modifiedAt
        )
        from com.discover.schoolfee.school.domain.StudentEnrollment e
        join e.student s
        where e.academicYear.id = :academicYearId
          and e.grade.id = :gradeId
          and e.status = :enrollmentStatus
          and e.enrollmentDate <= :endDate
          and (:beforeDate is null or s.modifiedAt < :beforeDate or (s.modifiedAt = :beforeDate and s.id < :beforeId))
        order by s.modifiedAt desc, s.id desc
        """)
    List<YearlyGradeCollectionAggregate> yearlyStudentsAfter(
            @Param("academicYearId") Long academicYearId,
            @Param("gradeId") Long gradeId,
            @Param("enrollmentStatus") EnrollmentStatus enrollmentStatus,
            @Param("invoiceStatus") InvoiceStatus invoiceStatus,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("startYear") Integer startYear,
            @Param("startMonth") Integer startMonth,
            @Param("endYear") Integer endYear,
            @Param("endMonth") Integer endMonth,
            @Param("beforeDate") LocalDateTime beforeDate,
            @Param("beforeId") Long beforeId,
            Pageable pageable);

    @Query("""
        select new com.discover.schoolfee.reporting.dto.MonthlyReportDtos$YearlyGradeCollectionAggregate(
            s.id, s.admissionNumber, concat(s.firstName, ' ', coalesce(s.lastName, '')),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i where i.student.id=s.id and i.status=:invoiceStatus and i.frequency=com.discover.schoolfee.school.domain.FeeFrequency.ONE_TIME and i.generationDate between :startDate and :endDate),0),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i where i.student.id=s.id and i.status=:invoiceStatus and i.frequency=com.discover.schoolfee.school.domain.FeeFrequency.ANNUAL and i.generationDate between :startDate and :endDate),0),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i where i.student.id=s.id and i.status=:invoiceStatus and i.frequency=com.discover.schoolfee.school.domain.FeeFrequency.HALF_YEARLY and i.generationDate between :startDate and :endDate),0),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i where i.student.id=s.id and i.status=:invoiceStatus and i.frequency=com.discover.schoolfee.school.domain.FeeFrequency.QUARTERLY and i.generationDate between :startDate and :endDate),0),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i where i.student.id=s.id and i.status=:invoiceStatus and i.frequency=com.discover.schoolfee.school.domain.FeeFrequency.MONTHLY and ((i.billingYear=:startYear and i.billingMonth>=:startMonth) or (i.billingYear=:endYear and i.billingMonth<=:endMonth))),0),
            coalesce((select sum(p.amount) from com.discover.schoolfee.collection.domain.Payment p where p.student.id=s.id and p.paymentDate between :startDate and :endDate),0), s.modifiedAt)
        from com.discover.schoolfee.school.domain.StudentEnrollment e join e.student s
        where e.academicYear.id=:academicYearId and e.grade.id=:gradeId and e.status=:enrollmentStatus and e.enrollmentDate<=:endDate
          and (:afterDate is null or s.modifiedAt>:afterDate or (s.modifiedAt=:afterDate and s.id>:afterId))
        order by s.modifiedAt asc, s.id asc
        """)
    List<YearlyGradeCollectionAggregate> yearlyStudentsBefore(
            @Param("academicYearId") Long academicYearId, @Param("gradeId") Long gradeId,
            @Param("enrollmentStatus") EnrollmentStatus enrollmentStatus, @Param("invoiceStatus") InvoiceStatus invoiceStatus,
            @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate,
            @Param("startYear") Integer startYear, @Param("startMonth") Integer startMonth,
            @Param("endYear") Integer endYear, @Param("endMonth") Integer endMonth,
            @Param("afterDate") LocalDateTime afterDate, @Param("afterId") Long afterId, Pageable pageable);

    @Query("""
        select new com.discover.schoolfee.reporting.dto.MonthlyReportDtos$YearlyGradeTotals(
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i where i.grade.id=:gradeId and i.academicYear.id=:academicYearId and i.status=:invoiceStatus and i.frequency=com.discover.schoolfee.school.domain.FeeFrequency.ONE_TIME and i.generationDate between :startDate and :endDate),0),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i where i.grade.id=:gradeId and i.academicYear.id=:academicYearId and i.status=:invoiceStatus and i.frequency=com.discover.schoolfee.school.domain.FeeFrequency.ANNUAL and i.generationDate between :startDate and :endDate),0),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i where i.grade.id=:gradeId and i.academicYear.id=:academicYearId and i.status=:invoiceStatus and i.frequency=com.discover.schoolfee.school.domain.FeeFrequency.HALF_YEARLY and i.generationDate between :startDate and :endDate),0),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i where i.grade.id=:gradeId and i.academicYear.id=:academicYearId and i.status=:invoiceStatus and i.frequency=com.discover.schoolfee.school.domain.FeeFrequency.QUARTERLY and i.generationDate between :startDate and :endDate),0),
            coalesce((select sum(i.netAmount) from com.discover.schoolfee.billing.domain.Invoice i where i.grade.id=:gradeId and i.academicYear.id=:academicYearId and i.status=:invoiceStatus and i.frequency=com.discover.schoolfee.school.domain.FeeFrequency.MONTHLY and ((i.billingYear=:startYear and i.billingMonth>=:startMonth) or (i.billingYear=:endYear and i.billingMonth<=:endMonth))),0),
            coalesce((select sum(p.amount) from com.discover.schoolfee.collection.domain.Payment p where p.student.id in (select e2.student.id from com.discover.schoolfee.school.domain.StudentEnrollment e2 where e2.academicYear.id=:academicYearId and e2.grade.id=:gradeId and e2.status=:enrollmentStatus and e2.enrollmentDate<=:endDate) and p.paymentDate between :startDate and :endDate),0))
        from com.discover.schoolfee.school.domain.Grade g where g.id=:gradeId
        """)
    YearlyGradeTotals yearlyGradeTotals(
            @Param("academicYearId") Long academicYearId, @Param("gradeId") Long gradeId,
            @Param("enrollmentStatus") EnrollmentStatus enrollmentStatus, @Param("invoiceStatus") InvoiceStatus invoiceStatus,
            @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate,
            @Param("startYear") Integer startYear, @Param("startMonth") Integer startMonth,
            @Param("endYear") Integer endYear, @Param("endMonth") Integer endMonth);


    @Query("""
        select case when count(s)>0 then true else false end
        from com.discover.schoolfee.school.domain.StudentEnrollment e join e.student s
        where e.academicYear.id=:academicYearId and e.grade.id=:gradeId and e.status=:enrollmentStatus and e.enrollmentDate<=:endDate
          and (s.modifiedAt>:date or (s.modifiedAt=:date and s.id>:id))
        """)
    boolean existsNewerYearlyStudent(@Param("academicYearId") Long academicYearId, @Param("gradeId") Long gradeId,
                                     @Param("enrollmentStatus") EnrollmentStatus enrollmentStatus, @Param("endDate") LocalDate endDate,
                                     @Param("date") LocalDateTime date, @Param("id") Long id);

    @Query("""
        select case when count(s)>0 then true else false end
        from com.discover.schoolfee.school.domain.StudentEnrollment e join e.student s
        where e.academicYear.id=:academicYearId and e.grade.id=:gradeId and e.status=:enrollmentStatus and e.enrollmentDate<=:endDate
          and (s.modifiedAt<:date or (s.modifiedAt=:date and s.id<:id))
        """)
    boolean existsOlderYearlyStudent(@Param("academicYearId") Long academicYearId, @Param("gradeId") Long gradeId,
                                     @Param("enrollmentStatus") EnrollmentStatus enrollmentStatus, @Param("endDate") LocalDate endDate,
                                     @Param("date") LocalDateTime date, @Param("id") Long id);

}
