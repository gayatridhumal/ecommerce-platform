package com.edu.ecommerce.catalogservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.edu.ecommerce.catalogservice.model.Category;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends MongoRepository<Category, String> {

    /**
     * Checks whether a category with this name already exists, ignoring upper and lower case.
     *
     * @param name the category name
     * @return true if a category with this name exists
     */
    boolean existsByNameIgnoreCase(String name);
}