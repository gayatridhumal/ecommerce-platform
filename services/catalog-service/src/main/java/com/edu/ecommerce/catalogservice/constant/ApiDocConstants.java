package com.edu.ecommerce.catalogservice.constant;

/**
 * Texts and codes used in the OpenAPI (Swagger) documentation.
 * Annotation values must be compile-time constants, so everything here is a static final String.
 */
public final class ApiDocConstants {

    public static final String API_TITLE = "Catalog Service API";
    public static final String API_VERSION = "v1";
    public static final String API_DESCRIPTION = "Products and categories. Everyone logged in can read; only administrators can change.";

    /** Name of the security scheme shown on the Swagger Authorize button. */
    public static final String SECURITY_SCHEME = "bearerAuth";

    public static final String TAG_PRODUCTS = "Products";
    public static final String TAG_PRODUCTS_DESCRIPTION = "Product catalog operations";
    public static final String TAG_CATEGORIES = "Categories";
    public static final String TAG_CATEGORIES_DESCRIPTION = "Product category operations";

    public static final String HTTP_OK = "200";
    public static final String HTTP_CREATED = "201";
    public static final String HTTP_NO_CONTENT = "204";
    public static final String HTTP_BAD_REQUEST = "400";
    public static final String HTTP_UNAUTHORIZED = "401";
    public static final String HTTP_FORBIDDEN = "403";
    public static final String HTTP_NOT_FOUND = "404";
    public static final String HTTP_CONFLICT = "409";

    public static final String SEARCH_PRODUCTS_SUMMARY = "Search products";
    public static final String SEARCH_PRODUCTS_DESCRIPTION = "Returns one page of products sorted by name. Both filters are optional. The page size is limited to 100.";

    public static final String GET_PRODUCT_SUMMARY = "Get one product";
    public static final String GET_PRODUCT_DESCRIPTION = "Returns one product by id. The answer is cached in Redis, so repeated calls are fast.";

    public static final String CREATE_PRODUCT_SUMMARY = "Create a product";
    public static final String CREATE_PRODUCT_DESCRIPTION = "Creates a product. Only administrators may call this. The SKU must be unique and the category must exist.";

    public static final String UPDATE_PRODUCT_SUMMARY = "Update a product";
    public static final String UPDATE_PRODUCT_DESCRIPTION = "Changes the details of a product. Only administrators may call this. The SKU is not changed.";

    public static final String DELETE_PRODUCT_SUMMARY = "Delete a product";
    public static final String DELETE_PRODUCT_DESCRIPTION = "Deletes a product and removes it from the cache. Only administrators may call this.";

    public static final String RESPONSE_OK = "Request succeeded";
    public static final String RESPONSE_CREATED = "Created";
    public static final String RESPONSE_DELETED = "Deleted";
    public static final String RESPONSE_BAD_REQUEST = "Invalid request data";
    public static final String RESPONSE_UNAUTHORIZED = "Missing or invalid token";
    public static final String RESPONSE_FORBIDDEN = "Caller does not have the required role";
    public static final String RESPONSE_NOT_FOUND = "Product or category not found";
    public static final String RESPONSE_CONFLICT = "SKU or category name already exists";

    public static final String PARAM_PRODUCT_ID = "Id of the product";
    public static final String PARAM_NAME = "Text the product name must contain, ignoring case";
    public static final String PARAM_CATEGORY_ID = "Only products of this category";
    public static final String PARAM_PAGE = "Page number, starting at 0";
    public static final String PARAM_SIZE = "Items per page, between 1 and 100";

    private ApiDocConstants() {
    }
}