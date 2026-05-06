package com.simtrading.common.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {

    // System
    INTERNAL_ERROR(50000, "系统内部错误"),
    VALIDATION_ERROR(40000, "参数校验失败"),

    // Auth
    INVALID_CREDENTIALS(40100, "手机号或密码错误"),
    TOKEN_EXPIRED(40101, "令牌已过期"),
    TOKEN_INVALID(40102, "令牌无效"),
    ACCESS_DENIED(40300, "权限不足"),

    // User
    USER_NOT_FOUND(40401, "用户不存在"),
    PHONE_ALREADY_EXISTS(40901, "手机号已注册"),
    SMS_CODE_INVALID(40001, "验证码错误或已过期"),
    SMS_RATE_LIMIT(42901, "发送过于频繁，请稍后再试"),
    KYC_ALREADY_VERIFIED(40002, "已通过实名认证"),
    KYC_PENDING(40003, "实名认证审核中"),

    // Product
    PRODUCT_NOT_FOUND(40402, "商品不存在"),
    INVENTORY_INSUFFICIENT(40004, "库存不足"),

    // Order
    ORDER_NOT_FOUND(40403, "订单不存在"),
    ORDER_STATUS_INVALID(40005, "订单状态不允许此操作");

    private final int code;
    private final String defaultMessage;

    ErrorCode(int code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }
}
