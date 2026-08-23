package com.discover.schoolfee.identity.infrastructure;

import com.discover.schoolfee.identity.domain.*;
import com.discover.schoolfee.identity.repository.RoleRepository;
import com.discover.schoolfee.identity.repository.UserProfileRepository;
import com.discover.schoolfee.identity.repository.UserRepository;
import com.discover.schoolfee.identity.repository.UserRoleRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class IdentityDataInitializer {

    @Bean
    CommandLineRunner initializeIdentity(
            RoleRepository roleRepository,
            UserRepository userRepository,
            UserRoleRepository userRoleRepository,
            UserProfileRepository profileRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            Role adminRole =
                    roleRepository.findByName(RoleName.ADMIN)
                            .orElseGet(() ->
                                    roleRepository.save(
                                            new Role(
                                                    RoleName.ADMIN,
                                                    "System Administrator")));

            Role staffRole =
                    roleRepository.findByName(RoleName.STAFF)
                            .orElseGet(() ->
                                    roleRepository.save(
                                            new Role(
                                                    RoleName.STAFF,
                                                    "School Staff")));

            createUserIfMissing(
                    "admin",
                    "admin123",
                    adminRole,
                    userRepository,
                    userRoleRepository,
                    profileRepository,
                    passwordEncoder);

            createUserIfMissing(
                    "staff",
                    "staff123",
                    staffRole,
                    userRepository,
                    userRoleRepository,
                    profileRepository,
                    passwordEncoder);
        };
    }

    private void createUserIfMissing(
            String username,
            String password,
            Role role,
            UserRepository userRepository,
            UserRoleRepository userRoleRepository,
            UserProfileRepository profileRepository,
            PasswordEncoder passwordEncoder) {

        if (userRepository.existsByUsername(username)) {
            return;
        }

        User user = new User(
                username,
                passwordEncoder.encode(password));

        userRepository.save(user);

        UserRole userRole =
                new UserRole(user, role);

        userRoleRepository.save(userRole);

        user.getUserRoles().add(userRole);

        profileRepository.save(
                new UserProfile(user));
    }
}