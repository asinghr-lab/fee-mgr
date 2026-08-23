package com.discover.schoolfee.identity.web;

import com.discover.schoolfee.identity.dto.ChangePasswordRequest;
import com.discover.schoolfee.identity.dto.UpdateProfileRequest;
import com.discover.schoolfee.identity.application.UserProfileApplicationService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/ui/identity/profile")
public class ProfileWebController {

    private final UserProfileApplicationService service;

    public ProfileWebController(
            UserProfileApplicationService service) {
        this.service = service;
    }

    @GetMapping
    public String profile(
            Authentication authentication,
            Model model) {

        model.addAttribute(
                "profile",
                service.getProfile(
                        authentication.getName()));

        return "identity/profile";
    }

    @GetMapping("/edit")
    public String editProfile(
            Authentication authentication,
            Model model) {

        var profile =
                service.getProfile(
                        authentication.getName());

        model.addAttribute(
                "request",
                new UpdateProfileRequest(
                        profile.getFirstName(),
                        profile.getLastName(),
                        profile.getFatherName(),
                        profile.getMotherName(),
                        profile.getMobileNumber(),
                        profile.getAddressLine1(),
                        profile.getAddressLine2(),
                        profile.getCity(),
                        profile.getState()));

        return "identity/profile-form";
    }

    @PostMapping
    public String update(
            Authentication authentication,
            @Valid @ModelAttribute("request")
            UpdateProfileRequest request,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "identity/profile-form";
        }

        service.updateProfile(
                authentication.getName(),
                request);

        return "redirect:/ui/identity/profile?updated";
    }

    @GetMapping("/password")
    public String password(Model model) {

        model.addAttribute(
                "request",
                new ChangePasswordRequest(
                        "",
                        ""));

        return "identity/password";
    }

    @PostMapping("/password")
    public String changePassword(
            Authentication authentication,
            @Valid @ModelAttribute("request")
            ChangePasswordRequest request,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "identity/password";
        }

        try {

            service.changePassword(
                    authentication.getName(),
                    request);

        } catch (IllegalArgumentException ex) {

            model.addAttribute(
                    "passwordError",
                    ex.getMessage());

            return "identity/password";
        }

        return "redirect:/ui/identity/profile?passwordChanged";
    }
}