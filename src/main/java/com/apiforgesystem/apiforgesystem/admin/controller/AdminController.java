package com.apiforgesystem.apiforgesystem.admin.controller;

import com.apiforgesystem.apiforgesystem.admin.dto.AdminUserResponse;
import com.apiforgesystem.apiforgesystem.admin.service.AdminService;
import com.apiforgesystem.apiforgesystem.security.CustomUserDetails;
import com.apiforgesystem.apiforgesystem.user.Role;
import com.apiforgesystem.apiforgesystem.user.UserStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<Page<AdminUserResponse>> users(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) UserStatus status,
            Pageable pageable) {
        return ResponseEntity.ok(adminService.listUsers(role, status, pageable));
    }

    @PatchMapping("/users/{id}/suspend")
    public ResponseEntity<AdminUserResponse> suspend(@PathVariable Long id,
                                                     @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(adminService.suspend(id, principal.getUser()));
    }

    @PatchMapping("/users/{id}/activate")
    public ResponseEntity<AdminUserResponse> activate(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.activate(id));
    }
}
