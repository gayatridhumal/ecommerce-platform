package com.edu.ecommerce.catalogservice.constant;


public final class ApiConstants {

    /** Base path of every product endpoint. */
    public static final String PRODUCTS_BASE = "/api/v1/products";

    /** Base path of every category endpoint. */
    public static final String CATEGORIES_BASE = "/api/v1/categories";

    /** Sub-path that carries an id. */
    public static final String ID_PATH = "/{id}";

    /** Pattern matching every URL below the products base path. */
    public static final String PRODUCTS_ALL_URLS = PRODUCTS_BASE + "/**";

    /** Pattern matching every URL below the categories base path. */
    public static final String CATEGORIES_ALL_URLS = CATEGORIES_BASE + "/**";

    /** Public health endpoint (used by Docker and monitoring). */
    public static final String ACTUATOR_HEALTH = "/actuator/health";

    /** Public info endpoint. */
    public static final String ACTUATOR_INFO = "/actuator/info";

    /** URLs of the Swagger documentation, open without a token. */
    public static final String[] SWAGGER_URLS = {
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/v3/api-docs/**"
    };

    /** Default page number (first page) as text, because annotation values must be constants. */
    public static final String DEFAULT_PAGE = "0";

    /** Default page size as text. */
    public static final String DEFAULT_PAGE_SIZE = "20";

    /** Largest page size a client may ask for. Bigger values are reduced to this. */
    public static final int MAX_PAGE_SIZE = 100;

    /** Field the product list is sorted by. */
    public static final String SORT_FIELD_NAME = "name";

    private ApiConstants() {
    }
}