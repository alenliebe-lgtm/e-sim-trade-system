package com.simtrading.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class CategoryResponse {

    private Long id;
    private String name;
    private Integer sortOrder;
    private String icon;
    private List<CategoryResponse> children;
}
