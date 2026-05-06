package com.simtrading.user.service;

import com.simtrading.common.exception.BusinessException;
import com.simtrading.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
public class MockSmsServiceImpl implements SmsService {

    private static final String SMS_CODE_PREFIX = "sms:code:";
    private static final String SMS_RATE_PREFIX = "sms:rate:";
    private static final Duration CODE_TTL = Duration.ofMinutes(5);
    private static final Duration RATE_TTL = Duration.ofSeconds(60);

    private final StringRedisTemplate redisTemplate;
    private final String mockCode;

    public MockSmsServiceImpl(StringRedisTemplate redisTemplate,
                              @Value("${sms.mock-code:123456}") String mockCode) {
        this.redisTemplate = redisTemplate;
        this.mockCode = mockCode;
    }

    @Override
    public void sendCode(String phone) {
        String rateKey = SMS_RATE_PREFIX + phone;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(rateKey))) {
            throw new BusinessException(ErrorCode.SMS_RATE_LIMIT);
        }

        String codeKey = SMS_CODE_PREFIX + phone;
        redisTemplate.opsForValue().set(codeKey, mockCode, CODE_TTL);
        redisTemplate.opsForValue().set(rateKey, "1", RATE_TTL);

        log.info("[Mock SMS] 发送验证码到 {}: {}", phone, mockCode);
    }

    @Override
    public boolean verifyCode(String phone, String code) {
        String codeKey = SMS_CODE_PREFIX + phone;
        String storedCode = redisTemplate.opsForValue().get(codeKey);
        if (storedCode == null || !storedCode.equals(code)) {
            return false;
        }
        redisTemplate.delete(codeKey);
        return true;
    }
}
