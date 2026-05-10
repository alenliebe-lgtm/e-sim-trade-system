package com.simtrading.order.controller;

import com.simtrading.common.dto.ApiResponse;
import com.simtrading.common.dto.PageResult;
import com.simtrading.order.dto.AdminOrderShipRequest;
import com.simtrading.order.dto.OrderDetailResponse;
import com.simtrading.order.dto.OrderResponse;
import com.simtrading.order.service.OrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ApiResponse<PageResult<OrderResponse>> listOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(orderService.adminListOrders(status, userId, page, size));
    }

    @GetMapping("/{orderNo}")
    public ApiResponse<OrderDetailResponse> getOrderDetail(@PathVariable String orderNo) {
        return ApiResponse.success(orderService.adminGetOrderDetail(orderNo));
    }

    @PostMapping("/{orderNo}/ship")
    public ApiResponse<Void> shipOrder(@PathVariable String orderNo,
                                       @RequestBody AdminOrderShipRequest request) {
        orderService.adminShipOrder(orderNo, request);
        return ApiResponse.success();
    }

    @PostMapping("/{orderNo}/complete")
    public ApiResponse<Void> completeOrder(@PathVariable String orderNo) {
        orderService.adminCompleteOrder(orderNo);
        return ApiResponse.success();
    }
}
