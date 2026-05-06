package com.simtrading.product.service;

import com.simtrading.common.dto.PageResult;
import com.simtrading.common.enums.ProductStatus;
import com.simtrading.common.exception.BusinessException;
import com.simtrading.common.exception.ErrorCode;
import com.simtrading.product.dto.InventoryUpdateRequest;
import com.simtrading.product.dto.ProductCreateRequest;
import com.simtrading.product.dto.ProductDetailResponse;
import com.simtrading.product.entity.Inventory;
import com.simtrading.product.entity.Product;
import com.simtrading.product.repository.InventoryRepository;
import com.simtrading.product.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    public ProductService(ProductRepository productRepository,
                          InventoryRepository inventoryRepository) {
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
    }

    public PageResult<ProductDetailResponse> listProducts(Long categoryId, String operator,
                                                            String keyword, int page, int size,
                                                            String sortBy, String sortDir) {
        Sort sort = Sort.by("asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC,
                sortBy != null ? sortBy : "createdAt");
        PageRequest pageRequest = PageRequest.of(page - 1, size, sort);
        Page<Product> productPage = productRepository.findWithFilters(
                categoryId, operator, keyword, ProductStatus.ON_SALE, pageRequest);

        List<ProductDetailResponse> items = productPage.getContent().stream()
                .map(this::toDetailResponse)
                .toList();
        return PageResult.of(productPage, items);
    }

    public ProductDetailResponse getProductDetail(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        return toDetailResponse(product);
    }

    @Transactional
    public ProductDetailResponse createProduct(ProductCreateRequest request) {
        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .categoryId(request.getCategoryId())
                .operator(request.getOperator())
                .price(request.getPrice())
                .faceValue(request.getFaceValue())
                .dataPlan(request.getDataPlan())
                .voicePlan(request.getVoicePlan())
                .smsPlan(request.getSmsPlan())
                .validityDays(request.getValidityDays())
                .activationMode(request.getActivationMode())
                .imageUrls(request.getImageUrls())
                .tags(request.getTags())
                .status(ProductStatus.DRAFT)
                .build();
        product = productRepository.save(product);

        Inventory inventory = Inventory.builder()
                .productId(product.getId())
                .totalStock(request.getStock())
                .availableStock(request.getStock())
                .reservedStock(0)
                .build();
        inventoryRepository.save(inventory);

        return toDetailResponse(product);
    }

    @Transactional
    public ProductDetailResponse updateProduct(Long id, ProductCreateRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategoryId(request.getCategoryId());
        product.setOperator(request.getOperator());
        product.setPrice(request.getPrice());
        product.setFaceValue(request.getFaceValue());
        product.setDataPlan(request.getDataPlan());
        product.setVoicePlan(request.getVoicePlan());
        product.setSmsPlan(request.getSmsPlan());
        product.setValidityDays(request.getValidityDays());
        product.setActivationMode(request.getActivationMode());
        product.setImageUrls(request.getImageUrls());
        product.setTags(request.getTags());
        productRepository.save(product);

        if (request.getStock() != null) {
            inventoryRepository.findByProductId(id).ifPresent(inv -> {
                int diff = request.getStock() - inv.getTotalStock();
                inv.setTotalStock(request.getStock());
                inv.setAvailableStock(inv.getAvailableStock() + diff);
                inventoryRepository.save(inv);
            });
        }

        return toDetailResponse(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        product.setStatus(ProductStatus.DELETED);
        productRepository.save(product);
    }

    @Transactional
    public void updateStatus(Long id, String statusStr) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        product.setStatus(ProductStatus.valueOf(statusStr));
        productRepository.save(product);
    }

    @Transactional
    public void updateInventory(Long id, InventoryUpdateRequest request) {
        Inventory inventory = inventoryRepository.findByProductId(id)
                .orElseGet(() -> Inventory.builder()
                        .productId(id)
                        .totalStock(0)
                        .availableStock(0)
                        .reservedStock(0)
                        .build());

        inventory.setTotalStock(request.getTotalStock());
        inventory.setAvailableStock(request.getAvailableStock());
        inventoryRepository.save(inventory);
    }

    private ProductDetailResponse toDetailResponse(Product product) {
        Inventory inv = inventoryRepository.findByProductId(product.getId()).orElse(null);
        return ProductDetailResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .categoryId(product.getCategoryId())
                .operator(product.getOperator())
                .price(product.getPrice())
                .faceValue(product.getFaceValue())
                .dataPlan(product.getDataPlan())
                .voicePlan(product.getVoicePlan())
                .smsPlan(product.getSmsPlan())
                .validityDays(product.getValidityDays())
                .activationMode(product.getActivationMode())
                .imageUrls(product.getImageUrls())
                .tags(product.getTags())
                .status(product.getStatus())
                .availableStock(inv != null ? inv.getAvailableStock() : 0)
                .createdAt(product.getCreatedAt())
                .build();
    }
}
