package com.discover.schoolfee.school.infrastructure;
import com.discover.schoolfee.school.domain.StudentEnrollment;
import org.springframework.data.jpa.repository.*;
import java.util.*;
public interface StudentEnrollmentRepository extends JpaRepository<StudentEnrollment,Long>{
 @EntityGraph(attributePaths={"student","academicYear","grade"}) List<StudentEnrollment> findAllByOrderByEnrollmentDateDesc();
 boolean existsByStudentIdAndAcademicYearId(Long studentId,Long academicYearId);
 @EntityGraph(attributePaths={"student","academicYear","grade"}) List<StudentEnrollment> findByAcademicYearIdAndGradeId(Long academicYearId,Long gradeId);
}
