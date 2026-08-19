package com.discover.schoolfee.identity.application;

import com.discover.schoolfee.identity.api.CreateUserRequest;
import com.discover.schoolfee.identity.api.UserResponse;
import com.discover.schoolfee.identity.domain.*;
import com.discover.schoolfee.identity.infrastructure.RoleRepository;
import com.discover.schoolfee.identity.infrastructure.UserProfileRepository;
import com.discover.schoolfee.identity.infrastructure.UserRepository;
import com.discover.schoolfee.identity.infrastructure.UserRoleRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserApplicationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    public UserApplicationService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            UserProfileRepository profileRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse createUser(CreateUserRequest request) {

        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateUsernameException(
                    request.username());
        }

        Role role = roleRepository
                .findByName(request.role())
                .orElseThrow(() ->
                        new RoleNotFoundException(request.role()));

        User user = new User(
                request.username(),
                passwordEncoder.encode(request.password()));

        userRepository.save(user);

        UserRole userRole =
                new UserRole(user, role);

        userRoleRepository.save(userRole);

        user.getUserRoles().add(userRole);

        UserProfile profile =
                new UserProfile(user);

        profileRepository.save(profile);

        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {

        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public User getUser(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(id));
    }

    public void activate(Long id) {

        User user = getUser(id);
        user.activate();
    }

    public void deactivate(Long id) {

        User user = getUser(id);
        user.deactivate();
    }
}