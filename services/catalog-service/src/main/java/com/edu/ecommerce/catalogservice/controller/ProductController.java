package com.edu.ecommerce.catalogservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.edu.ecommerce.catalogservice.constant.ApiConstants;
import com.edu.ecommerce.catalogservice.constant.ApiDocConstants;
import com.edu.ecommerce.catalogservice.dto.PageResponse;
import com.edu.ecommerce.catalogservice.dto.ProductRequest;
import com.edu.ecommerce.catalogservice.dto.ProductResponse;
import com.edu.ecommerce.catalogservice.service.ProductService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST API for products. Everyone who is logged in can read the catalog;
 * only administrators can create, change or delete products.
 */
@RestController
@RequestMapping(ApiConstants.PRODUCTS_BASE)
@Tag(name = ApiDocConstants.TAG_PRODUCTS, description = ApiDocConstants.TAG_PRODUCTS_DESCRIPTION)
@SecurityRequirement(name = ApiDocConstants.SECURITY_SCHEME)
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    /**
     * Searches products one page at a time. Both filters are optional.
     *
     * @param name       text the product name must contain, ignoring case, may be omitted
     * @param categoryId only products of this category, may be omitted
     * @param page       the page number starting at 0
     * @param size       the page size, limited to the maximum of 100
     * @return one page of products sorted by name (HTTP 200)
     */
    @Operation(
            summary = ApiDocConstants.SEARCH_PRODUCTS_SUMMARY,
            description = ApiDocConstants.SEARCH_PRODUCTS_DESCRIPTION)
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_OK, description = ApiDocConstants.RESPONSE_OK,
                    content = @Content(schema = @Schema(implementation = PageResponse.class),
                            mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_FORBIDDEN, description = ApiDocConstants.RESPONSE_FORBIDDEN,
                    content = @Content)
    })
    @GetMapping
    public PageResponse<ProductResponse> searchProducts(
            @Parameter(description = ApiDocConstants.PARAM_NAME)
            @RequestParam(name = "name", required = false) String name,
            @Parameter(description = ApiDocConstants.PARAM_CATEGORY_ID)
            @RequestParam(name = "categoryId", required = false) String categoryId,
            @Parameter(description = ApiDocConstants.PARAM_PAGE)
            @RequestParam(name = "page", defaultValue = ApiConstants.DEFAULT_PAGE) int page,
            @Parameter(description = ApiDocConstants.PARAM_SIZE)
            @RequestParam(name = "size", defaultValue = ApiConstants.DEFAULT_PAGE_SIZE) int size) {
        return service.searchProducts(name, categoryId, page, size);
    }

    /**
     * Returns one product. The answer is cached in Redis.
     *
     * @param id the product id
     * @return the product (HTTP 200), or 404 if it does not exist
     */
    @Operation(
            summary = ApiDocConstants.GET_PRODUCT_SUMMARY,
            description = ApiDocConstants.GET_PRODUCT_DESCRIPTION)
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_OK, description = ApiDocConstants.RESPONSE_OK,
                    content = @Content(schema = @Schema(implementation = ProductResponse.class),
                            mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_FORBIDDEN, description = ApiDocConstants.RESPONSE_FORBIDDEN,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_NOT_FOUND, description = ApiDocConstants.RESPONSE_NOT_FOUND,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE))
    })
    @GetMapping(ApiConstants.ID_PATH)
    public ProductResponse getProductById(
            @Parameter(description = ApiDocConstants.PARAM_PRODUCT_ID) @PathVariable("id") String id) {
        return service.getProductById(id);
    }

    /**
     * Creates a product. Only administrators may call this.
     *
     * @param request the product data, validated before this method runs
     * @return the created product (HTTP 201); 400 if the data is invalid, 404 if the category
     *         does not exist, 409 if the SKU already exists
     */
    @Operation(
            summary = ApiDocConstants.CREATE_PRODUCT_SUMMARY,
            description = ApiDocConstants.CREATE_PRODUCT_DESCRIPTION)
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_CREATED, description = ApiDocConstants.RESPONSE_CREATED,
                    content = @Content(schema = @Schema(implementation = ProductResponse.class),
                            mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_BAD_REQUEST, description = ApiDocConstants.RESPONSE_BAD_REQUEST,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_FORBIDDEN, description = ApiDocConstants.RESPONSE_FORBIDDEN,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_NOT_FOUND, description = ApiDocConstants.RESPONSE_NOT_FOUND,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_CONFLICT, description = ApiDocConstants.RESPONSE_CONFLICT,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest request) {
        return service.createProduct(request);
    }

    /**
     * Changes the details of a product. Only administrators may call this. The SKU is not changed.
     *
     * @param id      the product id
     * @param request the new details, validated before this method runs
     * @return the updated product (HTTP 200); 400 if the data is invalid, 404 if the product or
     *         category does not exist
     */
    @Operation(
            summary = ApiDocConstants.UPDATE_PRODUCT_SUMMARY,
            description = ApiDocConstants.UPDATE_PRODUCT_DESCRIPTION)
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_OK, description = ApiDocConstants.RESPONSE_OK,
                    content = @Content(schema = @Schema(implementation = ProductResponse.class),
                            mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_BAD_REQUEST, description = ApiDocConstants.RESPONSE_BAD_REQUEST,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_FORBIDDEN, description = ApiDocConstants.RESPONSE_FORBIDDEN,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_NOT_FOUND, description = ApiDocConstants.RESPONSE_NOT_FOUND,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE))
    })
    @PutMapping(ApiConstants.ID_PATH)
    public ProductResponse updateProduct(
            @Parameter(description = ApiDocConstants.PARAM_PRODUCT_ID) @PathVariable("id") String id,
            @Valid @RequestBody ProductRequest request) {
        return service.updateProduct(id, request);
    }

    /**
     * Deletes a product. Only administrators may call this.
     *
     * @param id the product id
     */
    @Operation(
            summary = ApiDocConstants.DELETE_PRODUCT_SUMMARY,
            description = ApiDocConstants.DELETE_PRODUCT_DESCRIPTION)
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_NO_CONTENT, description = ApiDocConstants.RESPONSE_DELETED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_FORBIDDEN, description = ApiDocConstants.RESPONSE_FORBIDDEN,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_NOT_FOUND, description = ApiDocConstants.RESPONSE_NOT_FOUND,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE))
    })
    @DeleteMapping(ApiConstants.ID_PATH)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(
            @Parameter(description = ApiDocConstants.PARAM_PRODUCT_ID) @PathVariable("id") String id) {
        service.deleteProduct(id);
    }
}