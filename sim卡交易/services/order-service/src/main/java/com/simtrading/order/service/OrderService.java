package com.simtrading.order.service;

import com.simtrading.common.dto.PageResult;
import com.simtrading.common.enums.OrderStatus;
import com.simtrading.common.exception.BusinessException;
import com.simtrading.common.exception.ErrorCode;
import com.simtrading.order.dto.AdminOrderShipRequest;
import com.simtrading.order.dto.CreateOrderItemRequest;
import com.simtrading.order.dto.CreateOrderRequest;
import com.simtrading.order.dto.OrderDetailResponse;
import com.simtrading.order.dto.OrderItemResponse;
import com.simtrading.order.dto.OrderResponse;
import com.simtrading.order.entity.Order;
import com.simtrading.order.entity.OrderItem;
import com.simtrading.order.repository.OrderItemRepository;
import com.simtrading.order.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductServiceClient productServiceClient;
    private final String productServiceUrl;

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        ProductServiceClient productServiceClient,
                        @Value("${product-service.url:http://localhost:8081}") String productServiceUrl) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productServiceClient = productServiceClient;
        this.productServiceUrl = productServiceUrl;
    }

    @Transactional
    public OrderDetailResponse createOrder(Long userId, CreateOrderRequest request) {
        List<CreateOrderItemRequest> requestItems = request.getItems();

        // 1. Call product-service: verify stock, get product details
        Map<Long, ProductServiceClient.ProductInfo> productInfoMap =
                productServiceClient.validateAndGetProducts(requestItems);

        // 2. Calculate totals
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CreateOrderItemRequest item : requestItems) {
            ProductServiceClient.ProductInfo info = productInfoMap.get(item.getProductId());
            BigDecimal subtotal = info.price.multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            orderItems.add(OrderItem.builder()
                    .productId(item.getProductId())
                    .productName(info.productName)
                    .productPrice(info.price)
                    .quantity(item.getQuantity())
                    .subtotal(subtotal)
                    .build());
        }

        // 3. Create order
        Order order = Order.builder()
                .orderNo(generateOrderNo())
                .userId(userId)
                .totalAmount(totalAmount)
                .status(OrderStatus.PENDING_PAYMENT)
                .shippingName(request.getShippingName())
                .shippingPhone(request.getShippingPhone())
                .shippingAddress(request.getShippingAddress())
                .remark(request.getRemark())
                .build();

        order = orderRepository.save(order);

        // 4. Save order items
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
        }
        orderItemRepository.saveAll(orderItems);

        log.info("Order created: orderNo={}, userId={}, totalAmount={}", order.getOrderNo(), userId, totalAmount);

        return OrderDetailResponse.from(order, orderItems.stream()
                .map(OrderItemResponse::from)
                .toList());
    }

    public PageResult<OrderResponse> getUserOrders(Long userId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Order> orderPage = orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageRequest);

        List<OrderResponse> items = orderPage.getContent().stream()
                .map(OrderResponse::from)
                .toList();
        return PageResult.of(orderPage, items);
    }

    public OrderDetailResponse getOrderDetail(Long userId, String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        List<OrderItemResponse> itemResponses = items.stream()
                .map(OrderItemResponse::from)
                .toList();

        return OrderDetailResponse.from(order, itemResponses);
    }

    @Transactional
    public void cancelOrder(Long userId, String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "仅待支付订单可取消");
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        // Release inventory
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        Map<Long, Integer> releaseMap = items.stream()
                .collect(Collectors.toMap(OrderItem::getProductId, OrderItem::getQuantity));

        productServiceClient.releaseInventory(releaseMap);

        log.info("Order cancelled: orderNo={}", orderNo);
    }

    @Transactional
    public void payOrder(String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "订单状态不允许支付");
        }

        order.setStatus(OrderStatus.PAID);
        order.setPaidAt(Instant.now());
        orderRepository.save(order);

        log.info("Order paid: orderNo={}", orderNo);
    }

    // ── Admin methods ──

    public PageResult<OrderResponse> adminListOrders(String statusStr, Long userId, int page, int size) {
        OrderStatus status = null;
        if (statusStr != null && !statusStr.isBlank()) {
            status = OrderStatus.valueOf(statusStr);
        }

        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Order> orderPage = orderRepository.findWithFilters(status, userId, pageRequest);

        List<OrderResponse> items = orderPage.getContent().stream()
                .map(OrderResponse::from)
                .toList();
        return PageResult.of(orderPage, items);
    }

    public OrderDetailResponse adminGetOrderDetail(String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        return OrderDetailResponse.from(order, items.stream()
                .map(OrderItemResponse::from)
                .toList());
    }

    @Transactional
    public void adminShipOrder(String orderNo, AdminOrderShipRequest request) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        if (order.getStatus() != OrderStatus.PAID && order.getStatus() != OrderStatus.PROCESSING) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "仅已支付或处理中的订单可发货");
        }

        if (request.getShippingName() != null) {
            order.setShippingName(request.getShippingName());
        }
        if (request.getShippingPhone() != null) {
            order.setShippingPhone(request.getShippingPhone());
        }
        if (request.getShippingAddress() != null) {
            order.setShippingAddress(request.getShippingAddress());
        }
        order.setStatus(OrderStatus.SHIPPED);
        order.setShippedAt(Instant.now());
        orderRepository.save(order);

        log.info("Order shipped: orderNo={}", orderNo);
    }

    @Transactional
    public void adminCompleteOrder(String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        if (order.getStatus() != OrderStatus.SHIPPED) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "仅已发货订单可标记完成");
        }

        order.setStatus(OrderStatus.COMPLETED);
        order.setCompletedAt(Instant.now());
        orderRepository.save(order);
    }

    private String generateOrderNo() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randPart = String.format("%06d", new SecureRandom().nextInt(1_000_000));
        return datePart + randPart;
    }
}
