package com.discover.schoolfee.identity.application;

import com.discover.schoolfee.identity.api.ChangePasswordRequest;
import com.discover.schoolfee.identity.domain.User;
import com.discover.schoolfee.identity.domain.UserProfile;
import com.discover.schoolfee.identity.infrastructure.UserProfileRepository;
import com.discover.schoolfee.identity.infrastructure.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserProfileApplicationServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    UserProfileRepository profileRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UserProfileApplicationService service;

    @Test
    void shouldChangePassword() {

        User user =
                new User(
                        "john",
                        "oldEncoded");

        UserProfile profile =
                new UserProfile(user);

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "oldPassword",
                "oldEncoded"))
                .thenReturn(true);

        when(passwordEncoder.encode("newPassword"))
                .thenReturn("newEncoded");

        ChangePasswordRequest request =
                new ChangePasswordRequest(
                        "oldPassword",
                        "newPassword");

        service.changePassword(
                "john",
                request);

        verify(passwordEncoder)
                .encode("newPassword");
    }

    @Test
    void shouldRejectIncorrectCurrentPassword() {

        User user =
                new User(
                        "john",
                        "oldEncoded");

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrong",
                "oldEncoded"))
                .thenReturn(false);

        ChangePasswordRequest request =
                new ChangePasswordRequest(
                        "wrong",
                        "newPassword");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.changePassword(
                        "john",
                        request));
    }
}