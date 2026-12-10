package com.edu.ecommerce.inventoryservice.controller;

import com.edu.ecommerce.inventoryservice.constant.ApiDocConstants;
import com.edu.ecommerce.inventoryservice.dto.ReservationRequest;
import com.edu.ecommerce.inventoryservice.dto.ReservationResponse;
import com.edu.ecommerce.inventoryservice.dto.StockResponse;
import com.edu.ecommerce.inventoryservice.dto.StockUpdateRequest;
import com.edu.ecommerce.inventoryservice.service.StockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API for stock. Everyone who is logged in can read the stock of a product;
 * only administrators can change it or hold, release and sell stock for orders.
 */
@RestController
@RequestMapping("/api/v1/stock")
@Tag(name = ApiDocConstants.TAG_STOCK, description = ApiDocConstants.TAG_STOCK_DESCRIPTION)
@SecurityRequirement(name = ApiDocConstants.SECURITY_SCHEME)
public class StockController {

    private final StockService service;

    public StockController(StockService service) {
        this.service = service;
    }

    /**
     * Returns the stock of one product.
     *
     * @param productId the product id from the catalog
     * @return the available and reserved quantity (HTTP 200), or 404 if the product has no stock record
     */
    @Operation(
            summary = "Get the stock of a product",
            description = "Returns the available and the reserved quantity of one product.")
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_OK, description = ApiDocConstants.RESPONSE_OK,
                    content = @Content(schema = @Schema(implementation = StockResponse.class),
                            mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_FORBIDDEN, description = ApiDocConstants.RESPONSE_FORBIDDEN,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_NOT_FOUND, description = ApiDocConstants.RESPONSE_NOT_FOUND,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE))
    })
    @GetMapping("/{productId}")
    public StockResponse getStock(
            @Parameter(description = ApiDocConstants.PARAM_PRODUCT_ID) @PathVariable("productId") String productId) {
        return service.getStock(productId);
    }

    /**
     * Sets the sellable quantity of a product. Only administrators may call this.
     *
     * @param productId the product id from the catalog
     * @param request   the new quantity, validated before this method runs
     * @return the saved stock (HTTP 200), or 400 if the quantity is invalid
     */
    @Operation(
            summary = "Set the stock of a product",
            description = "Sets the sellable quantity. Creates the stock record if the product has none. Only administrators may call this.")
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_OK, description = ApiDocConstants.RESPONSE_OK,
                    content = @Content(schema = @Schema(implementation = StockResponse.class),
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
    @PutMapping("/{productId}")
    public StockResponse setStock(
            @Parameter(
                    description =  ApiDocConstants.PARAM_PRODUCT_ID)
            @PathVariable("productId") String productId,
            @Valid @RequestBody StockUpdateRequest request) {
        return service.setStock(productId, request.availableQuantity());
    }

    /**
     * Holds stock for an order. All or nothing. Only administrators may call this.
     *
     * @param request the order id and its items, validated before this method runs
     * @return one reservation line per product (HTTP 200); 404 if a product has no stock record,
     *         409 if a product has too little stock
     */
    @Operation(
            summary = "Hold stock for an order",
            description = "All or nothing: if one product has too little stock, nothing is held. Calling it again for the same order changes nothing. Only administrators may call this."
    )
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_OK, description = ApiDocConstants.RESPONSE_OK,
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReservationResponse.class)),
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
    @PostMapping("/reservations")
    public List<ReservationResponse> reserve(@Valid @RequestBody ReservationRequest request) {
        return service.reserve(request);
    }

    /**
     * Gives the held stock of an order back. Only administrators may call this.
     *
     * @param orderId the order id
     * @return the reservation lines of the order (HTTP 200), empty if it held nothing
     */
    @Operation(
            summary = "Give the stock of an order back",
            description = "Used when an order fails or is cancelled. Calling it twice is harmless. Only administrators may call this."
    )
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_OK, description = ApiDocConstants.RESPONSE_OK,
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReservationResponse.class)),
                            mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_FORBIDDEN, description = ApiDocConstants.RESPONSE_FORBIDDEN,
                    content = @Content)
    })
    @PostMapping( "/reservations/{orderId}/release")
    public List<ReservationResponse> releaseOrder(
            @Parameter(description = ApiDocConstants.PARAM_ORDER_ID) @PathVariable("orderId") String orderId) {
        return service.releaseOrder(orderId);
    }

    /**
     * Marks the held stock of an order as sold. Only administrators may call this.
     *
     * @param orderId the order id
     * @return the reservation lines of the order (HTTP 200), empty if it held nothing
     */
    @Operation(
            summary = "Mark the stock of an order as sold",
            description = "Used after a successful payment. Calling it twice is harmless. Only administrators may call this.")
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_OK, description = ApiDocConstants.RESPONSE_OK,
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReservationResponse.class)),
                            mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_FORBIDDEN, description = ApiDocConstants.RESPONSE_FORBIDDEN,
                    content = @Content)
    })
    @PostMapping("/reservations/{orderId}/commit")
    public List<ReservationResponse> commitOrder(
            @Parameter(description = ApiDocConstants.PARAM_ORDER_ID) @PathVariable("orderId") String orderId) {
        return service.commitOrder(orderId);
    }
}