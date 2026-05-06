package com.simtrading.user.controller;

import com.simtrading.common.dto.ApiResponse;
import com.simtrading.user.dto.LoginRequest;
import com.simtrading.user.dto.LoginResponse;
import com.simtrading.user.dto.RefreshRequest;
import com.simtrading.user.dto.RegisterRequest;
import com.simtrading.user.dto.SendSmsRequest;
import com.simtrading.user.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/send-sms")
    public ApiResponse<Void> sendSms(@Valid @RequestBody SendSmsRequest request) {
        authService.sendSmsCode(request);
        return ApiResponse.success();
    }

    @PostMapping("/register")
    public ApiResponse<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        LoginResponse response = authService.register(request);
        return ApiResponse.success(response);
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ApiResponse.success(response);
    }

    @PostMapping("/refresh")
    public ApiResponse<LoginResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        LoginResponse response = authService.refreshToken(request);
        return ApiResponse.success(response);
    }
}
