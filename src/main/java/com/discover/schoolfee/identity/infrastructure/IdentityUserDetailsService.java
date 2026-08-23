package com.discover.schoolfee.identity.infrastructure;

import com.discover.schoolfee.identity.domain.User;
import com.discover.schoolfee.identity.repository.UserRepository;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;

import org.springframework.stereotype.Service;

@Service
public class IdentityUserDetailsService
        implements UserDetailsService {

    private final UserRepository userRepository;

    public IdentityUserDetailsService(
            UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(
            String username)
            throws UsernameNotFoundException {

        User user = userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found"));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .disabled(!user.isActive())
                .authorities(
                        user.getUserRoles()
                                .stream()
                                .map(ur ->
                                        new SimpleGrantedAuthority(
                                                "ROLE_" +
                                                ur.getRole()
                                                        .getName()
                                                        .name()))
                                .toList())
                .build();
    }
}