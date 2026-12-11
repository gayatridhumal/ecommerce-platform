package com.edu.ecommerce.orderservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.edu.ecommerce.orderservice.constant.ApiConstants;
import com.edu.ecommerce.orderservice.constant.ApiDocConstants;
import com.edu.ecommerce.orderservice.dto.CreateOrderRequest;
import com.edu.ecommerce.orderservice.dto.OrderResponse;
import com.edu.ecommerce.orderservice.dto.PageResponse;
import com.edu.ecommerce.orderservice.service.OrderService;
import com.edu.ecommerce.orderservice.util.JwtUtil;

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
 * REST API for orders. A user can only place orders and read their own orders.
 */
@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = ApiDocConstants.TAG_ORDERS, description = ApiDocConstants.TAG_ORDERS_DESCRIPTION)
@SecurityRequirement(name = ApiDocConstants.SECURITY_SCHEME)
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    /**
     * Places an order for the logged-in user. The price of each product is read from the catalog now.
     *
     * @param jwt     the token of the logged-in user
     * @param request the products and quantities, validated before this method runs
     * @return the new order with status PENDING (HTTP 201)
     */
    @Operation(
            summary = "Place an order",
            description = "Reads the current price of each product from the catalog, saves the order as PENDING "
                    + "and starts the order saga. The same product twice is merged into one line.")
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_CREATED, description = ApiDocConstants.RESPONSE_CREATED,
                    content = @Content(schema = @Schema(implementation = OrderResponse.class),
                            mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_BAD_REQUEST, description = ApiDocConstants.RESPONSE_BAD_REQUEST,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_NOT_FOUND, description = ApiDocConstants.RESPONSE_NOT_FOUND,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAVAILABLE, description = ApiDocConstants.RESPONSE_UNAVAILABLE,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE))
    })
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateOrderRequest request) {
        OrderResponse created = service.createOrder(
                JwtUtil.getSubject(jwt), JwtUtil.getEmail(jwt), JwtUtil.getTokenValue(jwt), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Returns one order of the logged-in user.
     *
     * @param jwt the token of the logged-in user
     * @param id  the order id
     * @return the order (HTTP 200), or 404 if it does not exist or belongs to someone else
     */
    @Operation(
            summary = "Get one of my orders",
            description = "Returns 404 for an order of another user, so that nobody can find out which ids exist.")
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_OK, description = ApiDocConstants.RESPONSE_OK,
                    content = @Content(schema = @Schema(implementation = OrderResponse.class),
                            mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_NOT_FOUND, description = ApiDocConstants.RESPONSE_NOT_FOUND,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE))
    })
    @GetMapping("/{id}")
    public OrderResponse getMyOrder(
            @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = ApiDocConstants.PARAM_ORDER_ID) @PathVariable("id") String id) {
        return service.getMyOrder(JwtUtil.getSubject(jwt), id);
    }

    /**
     * Lists the orders of the logged-in user, newest first.
     *
     * @param jwt  the token of the logged-in user
     * @param page the page number, starting at 0
     * @param size the page size, limited to the maximum
     * @return one page of orders (HTTP 200)
     */
    @Operation(
            summary = "List my orders",
            description = "Newest first, with paging.")
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_OK, description = ApiDocConstants.RESPONSE_OK,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content)
    })
    @GetMapping
    public PageResponse<OrderResponse> getMyOrders(
            @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = ApiDocConstants.PARAM_PAGE)
            @RequestParam(defaultValue = ApiConstants.DEFAULT_PAGE) int page,
            @Parameter(description = ApiDocConstants.PARAM_PAGE_SIZE)
            @RequestParam(defaultValue = ApiConstants.DEFAULT_PAGE_SIZE) int size) {
        return service.getMyOrders(JwtUtil.getSubject(jwt), page, Math.min(size, ApiConstants.MAX_PAGE_SIZE));
    }
}