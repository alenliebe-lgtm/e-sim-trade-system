package com.simtrading.user.controller;

import com.simtrading.common.dto.ApiResponse;
import com.simtrading.common.dto.PageResult;
import com.simtrading.user.dto.UserProfileResponse;
import com.simtrading.user.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<PageResult<UserProfileResponse>> listUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String kycStatus,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(userService.listUsers(keyword, kycStatus, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserProfileResponse> getUserDetail(@PathVariable Long id) {
        return ApiResponse.success(userService.getUserDetail(id));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        userService.updateUserStatus(id, status);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/kyc")
    public ApiResponse<Void> reviewKyc(@PathVariable Long id, @RequestParam String decision) {
        userService.reviewKyc(id, decision);
        return ApiResponse.success();
    }
}
