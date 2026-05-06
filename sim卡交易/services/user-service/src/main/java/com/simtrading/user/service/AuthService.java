package com.simtrading.user.service;

import com.simtrading.common.exception.BusinessException;
import com.simtrading.common.exception.ErrorCode;
import com.simtrading.common.util.JwtTokenProvider;
import com.simtrading.user.dto.LoginRequest;
import com.simtrading.user.dto.LoginResponse;
import com.simtrading.user.dto.RefreshRequest;
import com.simtrading.user.dto.RegisterRequest;
import com.simtrading.user.dto.SendSmsRequest;
import com.simtrading.user.dto.UserProfileResponse;
import com.simtrading.user.entity.User;
import com.simtrading.user.repository.UserRepository;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final SmsService smsService;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final long expirationMs;

    public AuthService(UserRepository userRepository,
                       SmsService smsService,
                       JwtTokenProvider jwtTokenProvider,
                       PasswordEncoder passwordEncoder,
                       @Value("${jwt.expiration-ms:3600000}") long expirationMs) {
        this.userRepository = userRepository;
        this.smsService = smsService;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
        this.expirationMs = expirationMs;
    }

    public void sendSmsCode(SendSmsRequest request) {
        smsService.sendCode(request.getPhone());
    }

    @Transactional
    public LoginResponse register(RegisterRequest request) {
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new BusinessException(ErrorCode.PHONE_ALREADY_EXISTS);
        }

        if (!smsService.verifyCode(request.getPhone(), request.getSmsCode())) {
            throw new BusinessException(ErrorCode.SMS_CODE_INVALID);
        }

        User user = User.builder()
                .phone(request.getPhone())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();
        user = userRepository.save(user);

        return buildLoginResponse(user);
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByPhone(request.getPhone())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }

        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        return buildLoginResponse(user);
    }

    public LoginResponse refreshToken(RefreshRequest request) {
        Claims claims = jwtTokenProvider.validateAndGetClaims(request.getRefreshToken());
        if (!"REFRESH".equals(claims.get("type"))) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }

        Long userId = jwtTokenProvider.getUserId(claims);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        return buildLoginResponse(user);
    }

    private LoginResponse buildLoginResponse(User user) {
        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getId(), user.getPhone(),
                user.getRole().name(), user.getKycStatus().name());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());
        UserProfileResponse profile = UserProfileResponse.from(user);
        return LoginResponse.of(accessToken, refreshToken, expirationMs, profile);
    }
}
