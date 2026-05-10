package com.simtrading.order.dto;

import lombok.Data;

@Data
public class AdminOrderShipRequest {

    private String shippingName;
    private String shippingPhone;
    private String shippingAddress;
}
