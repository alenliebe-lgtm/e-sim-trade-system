package com.simtrading.product.service;

import com.simtrading.common.exception.BusinessException;
import com.simtrading.common.exception.ErrorCode;
import com.simtrading.product.entity.Inventory;
import com.simtrading.product.entity.Product;
import com.simtrading.product.repository.InventoryRepository;
import com.simtrading.product.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public InventoryService(InventoryRepository inventoryRepository,
                            ProductRepository productRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public List<Map<String, Object>> deduct(List<Map<String, Object>> items) {
        List<Map<String, Object>> results = new ArrayList<>();

        for (Map<String, Object> item : items) {
            Long productId = ((Number) item.get("productId")).longValue();
            int quantity = ((Number) item.get("quantity")).intValue();

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND, "商品不存在: " + productId));

            Inventory inventory = inventoryRepository.findByProductId(productId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_INSUFFICIENT, "商品未配置库存: " + productId));

            if (inventory.getAvailableStock() < quantity) {
                throw new BusinessException(ErrorCode.INVENTORY_INSUFFICIENT,
                        String.format("商品[%s]库存不足: 需要%d, 可用%d", product.getName(), quantity, inventory.getAvailableStock()));
            }

            inventory.setAvailableStock(inventory.getAvailableStock() - quantity);
            inventoryRepository.save(inventory);

            Map<String, Object> result = new HashMap<>();
            result.put("productId", productId);
            result.put("productName", product.getName());
            result.put("price", product.getPrice().toString());
            result.put("quantity", quantity);
            results.add(result);

            log.debug("Inventory deducted: productId={}, quantity={}, remaining={}",
                    productId, quantity, inventory.getAvailableStock());
        }

        return results;
    }

    @Transactional
    public void release(List<Map<String, Object>> items) {
        for (Map<String, Object> item : items) {
            Long productId = ((Number) item.get("productId")).longValue();
            int quantity = ((Number) item.get("quantity")).intValue();

            inventoryRepository.findByProductId(productId).ifPresent(inventory -> {
                inventory.setAvailableStock(inventory.getAvailableStock() + quantity);
                inventoryRepository.save(inventory);
                log.debug("Inventory released: productId={}, quantity={}, available={}",
                        productId, quantity, inventory.getAvailableStock());
            });
        }
    }
}
