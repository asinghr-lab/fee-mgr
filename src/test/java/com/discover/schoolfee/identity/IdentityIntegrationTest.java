package com.discover.schoolfee.identity;

import com.discover.schoolfee.identity.domain.RoleName;
import com.discover.schoolfee.identity.infrastructure.RoleRepository;
import com.discover.schoolfee.identity.infrastructure.UserRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class IdentityIntegrationTest {

    @Autowired
    RoleRepository roleRepository;

    @Autowired
    UserRepository userRepository;

    @Test
    void applicationContextLoads() {

        assertNotNull(roleRepository);
        assertNotNull(userRepository);
    }

    @Test
    void rolesAreSeeded() {

        assertTrue(
                roleRepository.findByName(
                        RoleName.ADMIN).isPresent());

        assertTrue(
                roleRepository.findByName(
                        RoleName.STAFF).isPresent());
    }

    @Test
    void defaultUsersAreSeeded() {

        assertTrue(
                userRepository
                        .findByUsername("admin")
                        .isPresent());

        assertTrue(
                userRepository
                        .findByUsername("staff")
                        .isPresent());
    }
}