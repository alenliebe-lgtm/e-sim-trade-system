package com.simtrading.product.service;

import com.simtrading.product.dto.CategoryResponse;
import com.simtrading.product.entity.Category;
import com.simtrading.product.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryResponse> getCategoryTree() {
        List<Category> allCategories = categoryRepository.findAll();
        Map<Long, List<Category>> childrenMap = allCategories.stream()
                .filter(c -> c.getParentId() != null)
                .collect(Collectors.groupingBy(Category::getParentId));

        return allCategories.stream()
                .filter(c -> c.getParentId() == null)
                .map(c -> buildCategoryNode(c, childrenMap))
                .toList();
    }

    private CategoryResponse buildCategoryNode(Category category, Map<Long, List<Category>> childrenMap) {
        List<CategoryResponse> children = childrenMap
                .getOrDefault(category.getId(), List.of())
                .stream()
                .map(c -> buildCategoryNode(c, childrenMap))
                .toList();

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .sortOrder(category.getSortOrder())
                .icon(category.getIcon())
                .children(children.isEmpty() ? null : children)
                .build();
    }
}
