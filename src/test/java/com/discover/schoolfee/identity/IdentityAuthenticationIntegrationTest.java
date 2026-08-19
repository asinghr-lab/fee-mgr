package com.discover.schoolfee.identity;

import com.discover.schoolfee.identity.infrastructure.IdentityUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class IdentityAuthenticationIntegrationTest {

    @Autowired
    private IdentityUserDetailsService userDetailsService;

    @Test
    void adminCanBeLoadedWithRolesOutsideJpaSession() {
        UserDetails user = userDetailsService.loadUserByUsername("admin");

        assertTrue(user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void staffCanBeLoadedWithRolesOutsideJpaSession() {
        UserDetails user = userDetailsService.loadUserByUsername("staff");

        assertTrue(user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STAFF")));
    }
}
