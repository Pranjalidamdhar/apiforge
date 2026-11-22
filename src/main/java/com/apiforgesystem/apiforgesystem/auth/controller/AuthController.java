package com.apiforgesystem.apiforgesystem.auth.controller;

import com.apiforgesystem.apiforgesystem.auth.dto.LoginRequest;
import com.apiforgesystem.apiforgesystem.auth.dto.LoginResponse;
import com.apiforgesystem.apiforgesystem.auth.service.AuthService;
import com.apiforgesystem.apiforgesystem.user.dto.RegisterRequest;
import com.apiforgesystem.apiforgesystem.user.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request){
        UserResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);


    }

    @PostMapping("login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request){
        return ResponseEntity.ok(authService.login(request));

    }



}
