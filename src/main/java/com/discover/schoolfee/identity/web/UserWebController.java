package com.discover.schoolfee.identity.web;

import com.discover.schoolfee.identity.dto.CreateUserRequest;
import com.discover.schoolfee.identity.application.UserApplicationService;
import com.discover.schoolfee.identity.domain.RoleName;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/ui/identity/users")
public class UserWebController {

    private final UserApplicationService service;

    public UserWebController(
            UserApplicationService service) {
        this.service = service;
    }

    @GetMapping
    public String users(Model model) {

        model.addAttribute(
                "users",
                service.findAll());

        return "identity/users";
    }

    @GetMapping("/new")
    public String newUser(Model model) {

        model.addAttribute(
                "request",
                new CreateUserRequest(
                        "",
                        "",
                        RoleName.STAFF));

        model.addAttribute(
                "roles",
                new RoleName[]{
                        RoleName.ADMIN,
                        RoleName.STAFF
                });

        return "identity/user-form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("request")
            CreateUserRequest request,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {

            model.addAttribute(
                    "roles",
                    new RoleName[]{
                            RoleName.ADMIN,
                            RoleName.STAFF
                    });

            return "identity/user-form";
        }

        service.createUser(request);

        return "redirect:/ui/identity/users?created";
    }

    @PostMapping("/{id}/activate")
    public String activate(
            @PathVariable Long id) {

        service.activate(id);

        return "redirect:/ui/identity/users";
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(
            @PathVariable Long id) {

        service.deactivate(id);

        return "redirect:/ui/identity/users";
    }
}