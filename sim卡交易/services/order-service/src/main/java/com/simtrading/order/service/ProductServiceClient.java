package com.simtrading.order.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.simtrading.common.exception.BusinessException;
import com.simtrading.common.exception.ErrorCode;
import com.simtrading.order.dto.CreateOrderItemRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class ProductServiceClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String productServiceUrl;

    public ProductServiceClient(RestTemplate restTemplate,
                                ObjectMapper objectMapper,
                                @Value("${product-service.url:http://localhost:8081}") String productServiceUrl) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.productServiceUrl = productServiceUrl;
    }

    /**
     * Validate product existence and stock, then deduct inventory.
     * Returns product info (name, price) for each productId.
     */
    public Map<Long, ProductInfo> validateAndGetProducts(List<CreateOrderItemRequest> items) {
        List<Map<String, Object>> requestBody = items.stream()
                .map(item -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("productId", item.getProductId());
                    map.put("quantity", item.getQuantity());
                    return map;
                })
                .toList();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<List<Map<String, Object>>> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<JsonNode> response = restTemplate.postForEntity(
                    productServiceUrl + "/internal/inventory/deduct",
                    request,
                    JsonNode.class);

            JsonNode body = response.getBody();
            if (body == null || body.get("code").asInt() != 200) {
                String message = body != null ? body.get("message").asText() : "库存扣减失败";
                throw new BusinessException(ErrorCode.INVENTORY_INSUFFICIENT, message);
            }

            JsonNode data = body.get("data");
            Map<Long, ProductInfo> result = new HashMap<>();
            for (JsonNode node : data) {
                ProductInfo info = new ProductInfo();
                info.productId = node.get("productId").asLong();
                info.productName = node.get("productName").asText();
                info.price = new BigDecimal(node.get("price").asText());
                info.quantity = node.get("quantity").asInt();
                result.put(info.productId, info);
            }

            return result;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to call product-service deduct inventory: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "库存服务调用失败");
        }
    }

    /**
     * Release previously deducted inventory (on order cancellation).
     */
    public void releaseInventory(Map<Long, Integer> releaseMap) {
        List<Map<String, Object>> requestBody = releaseMap.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("productId", entry.getKey());
                    map.put("quantity", entry.getValue());
                    return map;
                })
                .toList();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<List<Map<String, Object>>> request = new HttpEntity<>(requestBody, headers);

        try {
            restTemplate.postForEntity(
                    productServiceUrl + "/internal/inventory/release",
                    request,
                    JsonNode.class);
        } catch (Exception e) {
            log.error("Failed to call product-service release inventory: {}", e.getMessage(), e);
        }
    }

    public static class ProductInfo {
        public Long productId;
        public String productName;
        public BigDecimal price;
        public int quantity;
    }
}
