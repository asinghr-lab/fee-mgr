package com.discover.schoolfee.school.infrastructure;
import com.discover.schoolfee.school.domain.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface GradeRepository extends JpaRepository<Grade,Long>{Optional<Grade> findByCode(String code); List<Grade> findAllByOrderByDisplayOrderAscNameAsc();}
