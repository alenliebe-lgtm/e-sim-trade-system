package com.simtrading.user.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {

    private String realName;
    private String avatarUrl;
}
