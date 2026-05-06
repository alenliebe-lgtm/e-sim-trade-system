package com.simtrading.user.controller;

import com.simtrading.common.dto.ApiResponse;
import com.simtrading.user.dto.KycRequest;
import com.simtrading.user.dto.UpdateProfileRequest;
import com.simtrading.user.dto.UserProfileResponse;
import com.simtrading.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> getProfile(@RequestHeader("X-User-Id") Long userId) {
        return ApiResponse.success(userService.getProfile(userId));
    }

    @PutMapping("/me")
    public ApiResponse<UserProfileResponse> updateProfile(@RequestHeader("X-User-Id") Long userId,
                                                           @Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.success(userService.updateProfile(userId, request));
    }

    @PostMapping("/kyc")
    public ApiResponse<Void> submitKyc(@RequestHeader("X-User-Id") Long userId,
                                        @Valid @RequestBody KycRequest request) {
        userService.submitKyc(userId, request);
        return ApiResponse.success();
    }
}
