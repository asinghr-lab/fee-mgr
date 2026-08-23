package com.discover.schoolfee.identity.dto;

import com.discover.schoolfee.identity.domain.User;
import com.discover.schoolfee.identity.domain.UserStatus;

import java.util.List;

public record UserResponse(
        Long id,
        String username,
        UserStatus status,
        List<String> roles
) {

    public static UserResponse from(User user) {

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getStatus(),
                user.getUserRoles()
                        .stream()
                        .map(ur -> ur.getRole().getName().name())
                        .sorted()
                        .toList()
        );
    }
}