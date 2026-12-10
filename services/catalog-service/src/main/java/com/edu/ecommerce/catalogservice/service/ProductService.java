package com.edu.ecommerce.catalogservice.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import com.edu.ecommerce.catalogservice.constant.ApiConstants;
import com.edu.ecommerce.catalogservice.constant.CacheConstants;
import com.edu.ecommerce.catalogservice.constant.ErrorMessages;
import com.edu.ecommerce.catalogservice.dto.PageResponse;
import com.edu.ecommerce.catalogservice.dto.ProductRequest;
import com.edu.ecommerce.catalogservice.dto.ProductResponse;
import com.edu.ecommerce.catalogservice.exception.CategoryNotFoundException;
import com.edu.ecommerce.catalogservice.exception.DuplicateResourceException;
import com.edu.ecommerce.catalogservice.exception.ProductNotFoundException;
import com.edu.ecommerce.catalogservice.model.Product;
import com.edu.ecommerce.catalogservice.repository.CategoryRepository;
import com.edu.ecommerce.catalogservice.repository.ProductRepository;

/**
 * Business logic for products. Single products are cached in Redis, so repeated reads
 * of the same product do not hit MongoDB.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    /**
     * Creates a new product.
     * Assert checks that the values are not null and not blank; if one is, it stops with an exception.
     *
     * @param request the product data, must not be null
     * @return the saved product
     * @throws DuplicateResourceException if a product with the same SKU already exists
     * @throws CategoryNotFoundException  if the category does not exist
     * @throws IllegalArgumentException   if the request or a required value is null or empty
     */
    public ProductResponse createProduct(ProductRequest request) {
        Assert.notNull(request, ErrorMessages.REQUEST_REQUIRED);
        Assert.hasText(request.sku(), ErrorMessages.SKU_REQUIRED);
        String sku = request.sku().trim();
        if (productRepository.existsBySku(sku)) {
            throw new DuplicateResourceException(ErrorMessages.SKU_ALREADY_EXISTS.formatted(sku));
        }
        requireCategory(request.categoryId());

        Product product = new Product(sku, request.name(), request.price(), request.categoryId());
        product.updateDetails(request.name(), request.description(), request.price(),
                request.categoryId(), request.attributes());
        return ProductResponse.from(productRepository.save(product));
    }

    /**
     * Returns one product. The result is cached in Redis, so the next call with the same id
     * is answered from the cache without asking MongoDB.
     *
     * @param id the product id, must not be empty
     * @return the product
     * @throws ProductNotFoundException if no product has this id
     * @throws IllegalArgumentException if the id is null or empty
     */
    @Cacheable(cacheNames = CacheConstants.PRODUCT_CACHE, key = "#id")
    public ProductResponse getProductById(String id) {
        Assert.hasText(id, ErrorMessages.ID_REQUIRED);
        return productRepository.findById(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new ProductNotFoundException(ErrorMessages.PRODUCT_NOT_FOUND_BY_ID.formatted(id)));
    }

    /**
     * Searches products one page at a time. Both filters are optional.
     * The page size is limited to the maximum from {@link ApiConstants#MAX_PAGE_SIZE}.
     *
     * @param name       text the product name must contain (ignoring case), may be null
     * @param categoryId only products of this category, may be null
     * @param page       the page number starting at 0, negative values become 0
     * @param size       the page size, limited between 1 and the maximum
     * @return one page of products sorted by name
     */
    public PageResponse<ProductResponse> searchProducts(String name, String categoryId, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), ApiConstants.MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(ApiConstants.SORT_FIELD_NAME));

        boolean hasName = StringUtils.hasText(name);
        boolean hasCategory = StringUtils.hasText(categoryId);

        Page<Product> result;
        if (hasName && hasCategory) {
            result = productRepository.findByCategoryIdAndNameContainingIgnoreCase(
                    categoryId.trim(), name.trim(), pageable);
        } else if (hasName) {
            result = productRepository.findByNameContainingIgnoreCase(name.trim(), pageable);
        } else if (hasCategory) {
            result = productRepository.findByCategoryId(categoryId.trim(), pageable);
        } else {
            result = productRepository.findAll(pageable);
        }
        return PageResponse.from(result.map(ProductResponse::from));
    }

    /**
     * Updates the details of a product. The SKU never changes. The cache entry of this product
     * is replaced with the new data, so readers never see old data.
     *
     * @param id      the product id, must not be empty
     * @param request the new details, must not be null
     * @return the updated product
     * @throws ProductNotFoundException  if no product has this id
     * @throws CategoryNotFoundException if the category does not exist
     * @throws IllegalArgumentException  if the id or request is null or empty
     */
    @CachePut(cacheNames = CacheConstants.PRODUCT_CACHE, key = "#id")
    public ProductResponse updateProduct(String id, ProductRequest request) {
        Assert.hasText(id, ErrorMessages.ID_REQUIRED);
        Assert.notNull(request, ErrorMessages.REQUEST_REQUIRED);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(ErrorMessages.PRODUCT_NOT_FOUND_BY_ID.formatted(id)));
        requireCategory(request.categoryId());

        product.updateDetails(request.name(), request.description(), request.price(),
                request.categoryId(), request.attributes());
        return ProductResponse.from(productRepository.save(product));
    }

    /**
     * Deletes a product and removes it from the cache.
     *
     * @param id the product id, must not be empty
     * @throws ProductNotFoundException if no product has this id
     * @throws IllegalArgumentException if the id is null or empty
     */
    @CacheEvict(cacheNames = CacheConstants.PRODUCT_CACHE, key = "#id")
    public void deleteProduct(String id) {
        Assert.hasText(id, ErrorMessages.ID_REQUIRED);
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(ErrorMessages.PRODUCT_NOT_FOUND_BY_ID.formatted(id));
        }
        productRepository.deleteById(id);
    }

    private void requireCategory(String categoryId) {
        Assert.hasText(categoryId, ErrorMessages.CATEGORY_ID_REQUIRED);
        String trimmed = categoryId.trim();
        if (!categoryRepository.existsById(trimmed)) {
            throw new CategoryNotFoundException(ErrorMessages.CATEGORY_NOT_FOUND_BY_ID.formatted(trimmed));
        }
    }
}