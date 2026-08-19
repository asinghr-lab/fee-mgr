package com.discover.schoolfee.identity.application;

import com.discover.schoolfee.identity.api.ChangePasswordRequest;
import com.discover.schoolfee.identity.api.UpdateProfileRequest;
import com.discover.schoolfee.identity.domain.User;
import com.discover.schoolfee.identity.domain.UserProfile;
import com.discover.schoolfee.identity.infrastructure.UserProfileRepository;
import com.discover.schoolfee.identity.infrastructure.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserProfileApplicationService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    public UserProfileApplicationService(
            UserRepository userRepository,
            UserProfileRepository profileRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public UserProfile getProfile(String username) {

        User user = findUser(username);

        return profileRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "User profile not found"));
    }

    public void updateProfile(
            String username,
            UpdateProfileRequest request) {

        User user = findUser(username);

        UserProfile profile =
                profileRepository.findByUserId(user.getId())
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "User profile not found"));

        profile.update(
                request.firstName(),
                request.lastName(),
                request.fatherName(),
                request.motherName(),
                request.mobileNumber(),
                request.addressLine1(),
                request.addressLine2(),
                request.city(),
                request.state());
    }

    public void changePassword(
            String username,
            ChangePasswordRequest request) {

        User user = findUser(username);

        if (!passwordEncoder.matches(
                request.currentPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Current password is incorrect");
        }

        user.changePassword(
                passwordEncoder.encode(
                        request.newPassword()));
    }

    private User findUser(String username) {

        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "User not found"));
    }
}