package com.simtrading.product.repository;

import com.simtrading.common.enums.ProductStatus;
import com.simtrading.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT p FROM Product p WHERE "
            + "(:categoryId IS NULL OR p.categoryId = :categoryId) "
            + "AND (:operator IS NULL OR p.operator = :operator) "
            + "AND (:keyword IS NULL OR p.name LIKE %:keyword% OR p.description LIKE %:keyword%) "
            + "AND (:status IS NULL OR p.status = :status)")
    Page<Product> findWithFilters(@Param("categoryId") Long categoryId,
                                   @Param("operator") String operator,
                                   @Param("keyword") String keyword,
                                   @Param("status") ProductStatus status,
                                   Pageable pageable);

    List<Product> findByStatusOrderByCreatedAtDesc(ProductStatus status);
}
