package com.discover.schoolfee.school.infrastructure;
import com.discover.schoolfee.school.domain.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface StudentRepository extends JpaRepository<Student,Long>{Optional<Student> findByAdmissionNumber(String admissionNumber); List<Student> findAllByOrderByFirstNameAscLastNameAsc();}
