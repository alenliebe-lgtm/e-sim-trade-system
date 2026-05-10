package com.simtrading.product.controller;

import com.simtrading.common.dto.ApiResponse;
import com.simtrading.product.service.InventoryService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/internal/inventory")
public class InternalInventoryController {

    private final InventoryService inventoryService;

    public InternalInventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/deduct")
    public ApiResponse<List<Map<String, Object>>> deduct(@RequestBody List<Map<String, Object>> items) {
        return ApiResponse.success(inventoryService.deduct(items));
    }

    @PostMapping("/release")
    public ApiResponse<Void> release(@RequestBody List<Map<String, Object>> items) {
        inventoryService.release(items);
        return ApiResponse.success();
    }
}
