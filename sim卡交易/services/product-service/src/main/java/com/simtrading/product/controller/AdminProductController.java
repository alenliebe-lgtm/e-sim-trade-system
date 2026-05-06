package com.simtrading.product.controller;

import com.simtrading.common.dto.ApiResponse;
import com.simtrading.product.dto.InventoryUpdateRequest;
import com.simtrading.product.dto.ProductCreateRequest;
import com.simtrading.product.dto.ProductDetailResponse;
import com.simtrading.product.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ApiResponse<ProductDetailResponse> create(@Valid @RequestBody ProductCreateRequest request) {
        return ApiResponse.success(productService.createProduct(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<ProductDetailResponse> update(@PathVariable Long id,
                                                      @Valid @RequestBody ProductCreateRequest request) {
        return ApiResponse.success(productService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        productService.updateStatus(id, status);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/inventory")
    public ApiResponse<Void> updateInventory(@PathVariable Long id,
                                              @Valid @RequestBody InventoryUpdateRequest request) {
        productService.updateInventory(id, request);
        return ApiResponse.success();
    }
}
