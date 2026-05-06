package com.simtrading.product.dto;

import com.simtrading.common.enums.OperatorType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductCreateRequest {

    @NotBlank(message = "商品名称不能为空")
    private String name;

    private String description;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    @NotNull(message = "运营商不能为空")
    private OperatorType operator;

    @NotNull(message = "价格不能为空")
    @Positive(message = "价格必须大于0")
    private BigDecimal price;

    @NotNull(message = "面值不能为空")
    @Positive(message = "面值必须大于0")
    private BigDecimal faceValue;

    private String dataPlan;
    private String voicePlan;
    private String smsPlan;

    @NotNull(message = "有效期不能为空")
    @Positive(message = "有效期必须大于0")
    private Integer validityDays;

    private String activationMode;
    private List<String> imageUrls;
    private List<String> tags;

    @NotNull(message = "库存不能为空")
    @Positive(message = "库存必须大于0")
    private Integer stock;
}
