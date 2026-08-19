package com.discover.schoolfee.identity.infrastructure;

import com.discover.schoolfee.identity.domain.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
}