package com.discover.schoolfee.identity.infrastructure;

import com.discover.schoolfee.identity.domain.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Authentication-specific user lookup.
     *
     * Spring Security needs the user's roles while constructing the
     * authenticated principal. Fetch the complete role graph as part
     * of this query so that no lazy collection is accessed after the
     * JPA session has closed.
     */
    @EntityGraph(attributePaths = {
            "userRoles",
            "userRoles.role"
    })
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
