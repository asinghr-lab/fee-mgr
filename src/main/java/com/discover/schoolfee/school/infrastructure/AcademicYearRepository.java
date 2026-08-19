package com.discover.schoolfee.school.infrastructure;
import com.discover.schoolfee.school.domain.AcademicYear;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AcademicYearRepository extends JpaRepository<AcademicYear,Long>{Optional<AcademicYear> findByCode(String code); List<AcademicYear> findAllByOrderByStartDateDesc();}
