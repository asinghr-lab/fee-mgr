package com.discover.schoolfee.identity.api;

import com.discover.schoolfee.identity.dto.CreateUserRequest;
import com.discover.schoolfee.identity.dto.UserResponse;
import com.discover.schoolfee.identity.application.UserApplicationService;
import com.discover.schoolfee.identity.domain.User;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/identity/users")
public class UserRestController {

    private final UserApplicationService service;

    public UserRestController(
            UserApplicationService service) {
        this.service = service;
    }

    @GetMapping
    public List<UserResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public UserResponse findById(
            @PathVariable Long id) {

        return UserResponse.from(
                service.getUser(id));
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(
            @Valid @RequestBody CreateUserRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.createUser(request));
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<Void> activate(
            @PathVariable Long id) {

        service.activate(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivate(
            @PathVariable Long id) {

        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}