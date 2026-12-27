package com.apiforgesystem.apiforgesystem.admin.dto;

import com.apiforgesystem.apiforgesystem.user.Role;
import com.apiforgesystem.apiforgesystem.user.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class AdminUserResponse {
    private Long id;
    private String username;
    private String email;
    private Role role;
    private UserStatus status;
    private LocalDateTime createdAt;
}