package com.discover.schoolfee.identity.api;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/identity/auth")
public class AuthRestController {

    @GetMapping("/me")
    public AuthenticationResponse currentUser(
            Authentication authentication) {

        return new AuthenticationResponse(
                authentication.getName(),
                authentication.getAuthorities()
                        .stream()
                        .map(a -> a.getAuthority())
                        .sorted()
                        .toList());
    }

    public record AuthenticationResponse(
            String username,
            List<String> authorities) {
    }
}