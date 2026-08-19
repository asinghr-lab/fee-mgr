package com.discover.schoolfee.identity.infrastructure;

import com.discover.schoolfee.identity.domain.StudentAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentAccountRepository
        extends JpaRepository<StudentAccount, Long> {

    Optional<StudentAccount> findByStudentId(Long studentId);

    Optional<StudentAccount> findByUserId(Long userId);
}