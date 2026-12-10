package com.edu.ecommerce.catalogservice.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.edu.ecommerce.catalogservice.constant.ApiConstants;
import com.edu.ecommerce.catalogservice.constant.ApiDocConstants;
import com.edu.ecommerce.catalogservice.dto.CategoryRequest;
import com.edu.ecommerce.catalogservice.dto.CategoryResponse;
import com.edu.ecommerce.catalogservice.service.CategoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST API for product categories. Everyone who is logged in can read the list;
 * only administrators can create a category.
 */
@RestController
@RequestMapping(ApiConstants.CATEGORIES_BASE)
@Tag(name = ApiDocConstants.TAG_CATEGORIES, description = ApiDocConstants.TAG_CATEGORIES_DESCRIPTION)
@SecurityRequirement(name = ApiDocConstants.SECURITY_SCHEME)
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    /**
     * Lists all categories sorted by name.
     *
     * @return all categories (HTTP 200), empty list if there are none
     */
    @Operation(
            summary = "List categories",
            description = "Returns all categories sorted by name.")
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_OK, description = ApiDocConstants.RESPONSE_OK,
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = CategoryResponse.class)),
                            mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_FORBIDDEN, description = ApiDocConstants.RESPONSE_FORBIDDEN,
                    content = @Content)
    })
    @GetMapping
    public List<CategoryResponse> getAllCategories() {
        return service.getAllCategories();
    }

    /**
     * Creates a category. Only administrators may call this.
     *
     * @param request the category data, validated before this method runs
     * @return the created category (HTTP 201), 400 if the data is invalid, 409 if the name exists
     */
    @Operation(
            summary = "Create a category",
            description = "Creates a category. Only administrators may call this. The name must be unique.")
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_CREATED, description = ApiDocConstants.RESPONSE_CREATED,
                    content = @Content(schema = @Schema(implementation = CategoryResponse.class),
                            mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_BAD_REQUEST, description = ApiDocConstants.RESPONSE_BAD_REQUEST,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_FORBIDDEN, description = ApiDocConstants.RESPONSE_FORBIDDEN,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_CONFLICT, description = ApiDocConstants.RESPONSE_CONFLICT,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest request) {
        return service.createCategory(request);
    }
}