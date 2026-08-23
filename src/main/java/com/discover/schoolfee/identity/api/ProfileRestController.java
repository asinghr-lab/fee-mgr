package com.discover.schoolfee.identity.api;

import com.discover.schoolfee.identity.dto.ChangePasswordRequest;
import com.discover.schoolfee.identity.dto.UpdateProfileRequest;
import com.discover.schoolfee.identity.domain.UserProfile;
import com.discover.schoolfee.identity.application.UserProfileApplicationService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/identity/profile")
public class ProfileRestController {

    private final UserProfileApplicationService service;

    public ProfileRestController(
            UserProfileApplicationService service) {
        this.service = service;
    }

    @GetMapping("/me")
    public ProfileResponse getProfile(
            Authentication authentication) {

        return ProfileResponse.from(
                service.getProfile(
                        authentication.getName()));
    }

    @PutMapping("/me")
    public ResponseEntity<Void> updateProfile(
            Authentication authentication,
            @Valid @RequestBody
            UpdateProfileRequest request) {

        service.updateProfile(
                authentication.getName(),
                request);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/me/password")
    public ResponseEntity<Void> changePassword(
            Authentication authentication,
            @Valid @RequestBody
            ChangePasswordRequest request) {

        service.changePassword(
                authentication.getName(),
                request);

        return ResponseEntity.noContent().build();
    }

    public record ProfileResponse(
            String username,
            String firstName,
            String lastName,
            String fatherName,
            String motherName,
            String mobileNumber,
            String addressLine1,
            String addressLine2,
            String city,
            String state) {

        static ProfileResponse from(UserProfile p) {

            return new ProfileResponse(
                    p.getUser().getUsername(),
                    p.getFirstName(),
                    p.getLastName(),
                    p.getFatherName(),
                    p.getMotherName(),
                    p.getMobileNumber(),
                    p.getAddressLine1(),
                    p.getAddressLine2(),
                    p.getCity(),
                    p.getState());
        }
    }
}