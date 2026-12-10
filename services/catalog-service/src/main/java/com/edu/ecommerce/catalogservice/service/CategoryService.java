package com.edu.ecommerce.catalogservice.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import com.edu.ecommerce.catalogservice.constant.ApiConstants;
import com.edu.ecommerce.catalogservice.constant.ErrorMessages;
import com.edu.ecommerce.catalogservice.dto.CategoryRequest;
import com.edu.ecommerce.catalogservice.dto.CategoryResponse;
import com.edu.ecommerce.catalogservice.exception.DuplicateResourceException;
import com.edu.ecommerce.catalogservice.model.Category;
import com.edu.ecommerce.catalogservice.repository.CategoryRepository;

/**
 * Business logic for product categories.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Creates a new category.
     * Assert checks that the request is not null; if it is, it stops with an exception.
     *
     * @param request the category data, must not be null
     * @return the saved category
     * @throws DuplicateResourceException if a category with the same name already exists
     * @throws IllegalArgumentException   if the request is null
     */
    public CategoryResponse createCategory(CategoryRequest request) {
        Assert.notNull(request, ErrorMessages.REQUEST_REQUIRED);
        Assert.hasText(request.name(), ErrorMessages.NAME_REQUIRED);
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException(ErrorMessages.CATEGORY_NAME_ALREADY_EXISTS.formatted(name));
        }
        return CategoryResponse.from(categoryRepository.save(new Category(name, request.description())));
    }

    /**
     * Returns all categories sorted by name.
     *
     * @return the categories, empty if there are none
     */
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll(Sort.by(ApiConstants.SORT_FIELD_NAME)).stream()
                .map(CategoryResponse::from)
                .toList();
    }
}