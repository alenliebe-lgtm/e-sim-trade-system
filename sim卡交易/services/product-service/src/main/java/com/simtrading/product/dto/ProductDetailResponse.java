package com.simtrading.product.dto;

import com.simtrading.common.enums.OperatorType;
import com.simtrading.common.enums.ProductStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class ProductDetailResponse {

    private Long id;
    private String name;
    private String description;
    private Long categoryId;
    private OperatorType operator;
    private BigDecimal price;
    private BigDecimal faceValue;
    private String dataPlan;
    private String voicePlan;
    private String smsPlan;
    private Integer validityDays;
    private String activationMode;
    private List<String> imageUrls;
    private List<String> tags;
    private ProductStatus status;
    private Integer availableStock;
    private Instant createdAt;
}
