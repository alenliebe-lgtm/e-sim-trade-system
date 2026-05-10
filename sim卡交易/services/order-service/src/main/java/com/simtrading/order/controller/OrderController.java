package com.simtrading.order.controller;

import com.simtrading.common.dto.ApiResponse;
import com.simtrading.common.dto.PageResult;
import com.simtrading.order.dto.CreateOrderRequest;
import com.simtrading.order.dto.OrderDetailResponse;
import com.simtrading.order.dto.OrderResponse;
import com.simtrading.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ApiResponse<OrderDetailResponse> createOrder(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.success(orderService.createOrder(userId, request));
    }

    @GetMapping
    public ApiResponse<PageResult<OrderResponse>> getUserOrders(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(orderService.getUserOrders(userId, page, size));
    }

    @GetMapping("/{orderNo}")
    public ApiResponse<OrderDetailResponse> getOrderDetail(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable String orderNo) {
        return ApiResponse.success(orderService.getOrderDetail(userId, orderNo));
    }

    @PostMapping("/{orderNo}/cancel")
    public ApiResponse<Void> cancelOrder(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable String orderNo) {
        orderService.cancelOrder(userId, orderNo);
        return ApiResponse.success();
    }
}
