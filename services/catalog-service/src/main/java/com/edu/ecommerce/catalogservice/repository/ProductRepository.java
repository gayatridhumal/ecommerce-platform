package com.edu.ecommerce.catalogservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.edu.ecommerce.catalogservice.model.Product;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

    /**
     * Checks whether a product with this SKU already exists.
     *
     * @param sku the stock keeping unit
     * @return true if a product with this SKU exists
     */
    boolean existsBySku(String sku);

    /**
     * Finds products whose name contains the text, ignoring upper and lower case.
     *
     * @param name     the text to look for
     * @param pageable the page and sort request
     * @return one page of matching products
     */
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    /**
     * Finds the products of one category.
     *
     * @param categoryId the category id
     * @param pageable   the page and sort request
     * @return one page of matching products
     */
    Page<Product> findByCategoryId(String categoryId, Pageable pageable);

    /**
     * Finds the products of one category whose name contains the text, ignoring case.
     *
     * @param categoryId the category id
     * @param name       the text to look for
     * @param pageable   the page and sort request
     * @return one page of matching products
     */
    Page<Product> findByCategoryIdAndNameContainingIgnoreCase(String categoryId, String name, Pageable pageable);
}