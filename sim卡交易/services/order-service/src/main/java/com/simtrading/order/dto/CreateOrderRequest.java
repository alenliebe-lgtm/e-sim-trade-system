package com.simtrading.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {

    @NotEmpty
    private List<@Valid CreateOrderItemRequest> items;

    private String shippingName;

    private String shippingPhone;

    private String shippingAddress;

    private String remark;
}
