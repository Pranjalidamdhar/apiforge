package com.apiforgesystem.apiforgesystem.admin.service;


import com.apiforgesystem.apiforgesystem.admin.dto.AdminUserResponse;
import com.apiforgesystem.apiforgesystem.common.exception.ForbiddenOperationException;
import com.apiforgesystem.apiforgesystem.common.exception.InvalidRequestException;
import com.apiforgesystem.apiforgesystem.common.exception.ResourceNotFoundException;
import com.apiforgesystem.apiforgesystem.user.Role;
import com.apiforgesystem.apiforgesystem.user.User;
import com.apiforgesystem.apiforgesystem.user.UserRepository;
import com.apiforgesystem.apiforgesystem.user.UserStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminService {

    private static final Set<String> SORTABLE = Set.of("createdAt", "username");

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<AdminUserResponse> listUsers(Role role, UserStatus status, Pageable pageable) {
        pageable.getSort().forEach(order -> {
            if (!SORTABLE.contains(order.getProperty())) {
                throw new InvalidRequestException("Cannot sort by: " + order.getProperty());
            }
        });
        return userRepository.findFiltered(role, status, pageable).map(this::toResponse);
    }

    @Transactional
    public AdminUserResponse suspend(Long id, User admin) {
        User target = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (target.getId().equals(admin.getId())) {
            throw new ForbiddenOperationException("You cannot suspend yourself");
        }
        if (target.getRole() == Role.ADMIN) {
            throw new ForbiddenOperationException("You cannot suspend another admin");
        }
        if (target.getStatus() != UserStatus.SUSPENDED) {
            target.setStatus(UserStatus.SUSPENDED);
        }
        return toResponse(target);
    }

    @Transactional
    public AdminUserResponse activate(Long id) {
        User target = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        target.setStatus(UserStatus.ACTIVE);
        return toResponse(target);
    }

    private AdminUserResponse toResponse(User u) {
        return new AdminUserResponse(u.getId(), u.getUsername(), u.getEmail(),
                u.getRole(), u.getStatus(), u.getCreatedAt());
    }
}