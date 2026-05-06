package com.simtrading.product.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class InventoryUpdateRequest {

    @NotNull(message = "总库存不能为空")
    @PositiveOrZero(message = "总库存不能为负")
    private Integer totalStock;

    @NotNull(message = "可用库存不能为空")
    @PositiveOrZero(message = "可用库存不能为负")
    private Integer availableStock;
}
