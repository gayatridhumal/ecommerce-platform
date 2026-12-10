package com.edu.ecommerce.catalogservice.constant;

public final class ErrorMessages {

    public static final String TITLE_PRODUCT_NOT_FOUND = "Product not found";
    public static final String TITLE_CATEGORY_NOT_FOUND = "Category not found";
    public static final String TITLE_DUPLICATE = "Already exists";
    public static final String TITLE_VALIDATION_FAILED = "Validation failed";

    public static final String PRODUCT_NOT_FOUND_BY_ID = "Product %s not found";
    public static final String CATEGORY_NOT_FOUND_BY_ID = "Category %s not found";
    public static final String SKU_ALREADY_EXISTS = "A product with SKU %s already exists";
    public static final String CATEGORY_NAME_ALREADY_EXISTS = "A category named %s already exists";
    public static final String DUPLICATE_VALUE = "A value that must be unique already exists";

    public static final String SKU_REQUIRED = "SKU must not be empty";
    public static final String NAME_REQUIRED = "Name must not be empty";
    public static final String PRICE_REQUIRED = "Price must not be null";
    public static final String PRICE_MUST_BE_POSITIVE = "Price must be greater than zero";
    public static final String CATEGORY_ID_REQUIRED = "Category id must not be empty";
    public static final String ID_REQUIRED = "Id must not be empty";
    public static final String REQUEST_REQUIRED = "Request must not be null";
    public static final String PRODUCT_REQUIRED = "Product must not be null";
    public static final String CATEGORY_REQUIRED = "Category must not be null";
    public static final String PAGE_REQUIRED = "Page must not be null";

    private ErrorMessages() {
    }
}