package com.simtrading.product.repository;

import com.simtrading.product.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByParentIdIsNullOrderBySortOrder();

    List<Category> findByParentIdOrderBySortOrder(Long parentId);
}
