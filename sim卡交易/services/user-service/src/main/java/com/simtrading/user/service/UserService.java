package com.simtrading.user.service;

import com.simtrading.common.dto.PageResult;
import com.simtrading.common.enums.KycStatus;
import com.simtrading.common.enums.UserStatus;
import com.simtrading.common.exception.BusinessException;
import com.simtrading.common.exception.ErrorCode;
import com.simtrading.user.dto.KycRequest;
import com.simtrading.user.dto.UpdateProfileRequest;
import com.simtrading.user.dto.UserProfileResponse;
import com.simtrading.user.entity.User;
import com.simtrading.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserProfileResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        return UserProfileResponse.from(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (request.getRealName() != null) {
            user.setRealName(request.getRealName());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
        userRepository.save(user);
        return UserProfileResponse.from(user);
    }

    @Transactional
    public void submitKyc(Long userId, KycRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (user.getKycStatus() == KycStatus.VERIFIED) {
            throw new BusinessException(ErrorCode.KYC_ALREADY_VERIFIED);
        }
        if (user.getKycStatus() == KycStatus.PENDING) {
            throw new BusinessException(ErrorCode.KYC_PENDING);
        }

        user.setRealName(request.getRealName());
        user.setIdCardNumber(request.getIdCardNumber());
        user.setKycStatus(KycStatus.PENDING);
        userRepository.save(user);
    }

    // Admin methods

    public PageResult<UserProfileResponse> listUsers(String keyword, String kycStatusStr, int page, int size) {
        KycStatus kycStatus = null;
        if (kycStatusStr != null && !kycStatusStr.isBlank()) {
            kycStatus = KycStatus.valueOf(kycStatusStr);
        }

        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> userPage = userRepository.searchUsers(keyword, kycStatus, pageRequest);
        List<UserProfileResponse> items = userPage.getContent().stream()
                .map(UserProfileResponse::from)
                .toList();
        return PageResult.of(userPage, items);
    }

    public UserProfileResponse getUserDetail(Long userId) {
        return getProfile(userId);
    }

    @Transactional
    public void updateUserStatus(Long userId, String statusStr) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        user.setStatus(UserStatus.valueOf(statusStr));
        userRepository.save(user);
    }

    @Transactional
    public void reviewKyc(Long userId, String decision) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if ("APPROVED".equalsIgnoreCase(decision)) {
            user.setKycStatus(KycStatus.VERIFIED);
        } else if ("REJECTED".equalsIgnoreCase(decision)) {
            user.setKycStatus(KycStatus.REJECTED);
        }
        userRepository.save(user);
    }
}
