package com.discover.schoolfee.school.infrastructure;
import com.discover.schoolfee.school.domain.FeeStructure;
import org.springframework.data.jpa.repository.*;
import java.util.*;
public interface FeeStructureRepository extends JpaRepository<FeeStructure,Long>{
 @EntityGraph(attributePaths={"academicYear","grade","items","items.feeComponent"}) List<FeeStructure> findAllByOrderByIdDesc();
 @EntityGraph(attributePaths={"academicYear","grade","items","items.feeComponent"}) Optional<FeeStructure> findWithItemsById(Long id);
 Optional<FeeStructure> findByAcademicYearIdAndGradeId(Long academicYearId,Long gradeId);
}
