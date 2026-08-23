package com.discover.schoolfee.school.repository;

import com.discover.schoolfee.school.domain.StudentEnrollment;
import com.discover.schoolfee.school.dto.SchoolListResponses.EnrollmentListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface StudentEnrollmentRepository extends JpaRepository<StudentEnrollment, Long> {
    boolean existsByStudentIdAndAcademicYearId(Long studentId, Long academicYearId);

    @Query("""
            select new com.discover.schoolfee.school.dto.SchoolListResponses$EnrollmentListResponse(
                e.id, s.id, s.admissionNumber,
                concat(s.firstName, ' ', coalesce(s.lastName, '')),
                y.id, y.name, g.id, g.name, e.enrollmentDate, e.status, e.modifiedAt
            )
            from StudentEnrollment e
            join e.student s
            join e.academicYear y
            join e.grade g
            where (:search is null or :search = '' or
                   lower(s.admissionNumber) like lower(concat('%', :search, '%')))
            order by e.modifiedAt desc, e.id desc
            """)
    Page<EnrollmentListResponse> search(String search, Pageable pageable);
}
