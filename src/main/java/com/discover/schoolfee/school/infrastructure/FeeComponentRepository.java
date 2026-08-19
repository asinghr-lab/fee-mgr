package com.discover.schoolfee.school.infrastructure;
import com.discover.schoolfee.school.domain.FeeComponent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface FeeComponentRepository extends JpaRepository<FeeComponent,Long>{Optional<FeeComponent> findByCode(String code); List<FeeComponent> findAllByOrderByNameAsc();}
