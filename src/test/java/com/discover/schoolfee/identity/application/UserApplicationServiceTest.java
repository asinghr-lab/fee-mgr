package com.discover.schoolfee.identity.application;

import com.discover.schoolfee.identity.api.CreateUserRequest;
import com.discover.schoolfee.identity.domain.*;
import com.discover.schoolfee.identity.infrastructure.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserApplicationServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    RoleRepository roleRepository;

    @Mock
    UserRoleRepository userRoleRepository;

    @Mock
    UserProfileRepository profileRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UserApplicationService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldCreateUser() {

        CreateUserRequest request =
                new CreateUserRequest(
                        "john",
                        "password123",
                        RoleName.STAFF);

        Role role =
                new Role(
                        RoleName.STAFF,
                        "School Staff");

        when(userRepository.existsByUsername("john"))
                .thenReturn(false);

        when(roleRepository.findByName(RoleName.STAFF))
                .thenReturn(Optional.of(role));

        when(passwordEncoder.encode("password123"))
                .thenReturn("encoded");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        UserApplicationService result = service;

        assertDoesNotThrow(() ->
                result.createUser(request));

        verify(userRepository)
                .save(any(User.class));

        verify(userRoleRepository)
                .save(any(UserRole.class));

        verify(profileRepository)
                .save(any(UserProfile.class));
    }

    @Test
    void shouldRejectDuplicateUsername() {

        when(userRepository.existsByUsername("john"))
                .thenReturn(true);

        CreateUserRequest request =
                new CreateUserRequest(
                        "john",
                        "password123",
                        RoleName.STAFF);

        assertThrows(
                DuplicateUsernameException.class,
                () -> service.createUser(request));

        verify(userRepository, never())
                .save(any());
    }
}