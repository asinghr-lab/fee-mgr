package com.discover.schoolfee.school.repository;

import com.discover.schoolfee.school.domain.Student;
import com.discover.schoolfee.school.dto.SchoolListResponses.StudentListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByAdmissionNumber(String admissionNumber);

    @Query("""
            select new com.discover.schoolfee.school.dto.SchoolListResponses$StudentListResponse(
                s.id, s.admissionNumber, s.firstName, s.lastName, s.fatherName,
                s.mobileNumber, s.status, s.modifiedAt
            )
            from Student s
            where (:search is null or :search = '' or
                   lower(s.admissionNumber) like lower(concat('%', :search, '%')))
              and (:gradeId is null or exists (select e.id from StudentEnrollment e where e.student=s and e.grade.id=:gradeId and e.status=com.discover.schoolfee.school.domain.EnrollmentStatus.ACTIVE))
            order by s.modifiedAt desc, s.id desc
            """)
    Page<StudentListResponse> search(String search, Long gradeId, Pageable pageable);

    default Page<StudentListResponse> search(String search, Pageable pageable) { return search(search, null, pageable); }
}
