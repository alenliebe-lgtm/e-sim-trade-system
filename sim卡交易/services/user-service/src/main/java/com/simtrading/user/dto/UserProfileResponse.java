package com.simtrading.user.dto;

import com.simtrading.common.enums.KycStatus;
import com.simtrading.common.enums.UserRole;
import com.simtrading.common.enums.UserStatus;
import com.simtrading.user.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
public class UserProfileResponse {

    private Long id;
    private String phone;
    private String realName;
    private KycStatus kycStatus;
    private UserRole role;
    private UserStatus status;
    private String avatarUrl;
    private Instant lastLoginAt;
    private Instant createdAt;

    public static UserProfileResponse from(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .phone(user.getPhone())
                .realName(user.getRealName())
                .kycStatus(user.getKycStatus())
                .role(user.getRole())
                .status(user.getStatus())
                .avatarUrl(user.getAvatarUrl())
                .lastLoginAt(user.getLastLoginAt())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
