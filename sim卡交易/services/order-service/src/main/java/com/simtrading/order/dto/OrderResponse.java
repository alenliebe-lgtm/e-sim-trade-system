package com.simtrading.order.dto;

import com.simtrading.common.enums.OrderStatus;
import com.simtrading.order.entity.Order;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
public class OrderResponse {

    private Long id;
    private String orderNo;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private Instant paidAt;
    private Instant shippedAt;
    private Instant completedAt;
    private Instant createdAt;

    public static OrderResponse from(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .paidAt(order.getPaidAt())
                .shippedAt(order.getShippedAt())
                .completedAt(order.getCompletedAt())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
