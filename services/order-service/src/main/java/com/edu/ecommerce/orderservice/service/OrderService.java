package com.edu.ecommerce.orderservice.service;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.Assert;

import com.edu.ecommerce.orderservice.client.CatalogClient;
import com.edu.ecommerce.orderservice.client.CatalogProduct;
import com.edu.ecommerce.orderservice.constant.ApiConstants;
import com.edu.ecommerce.orderservice.constant.ErrorMessages;
import com.edu.ecommerce.orderservice.constant.KafkaTopics;
import com.edu.ecommerce.orderservice.dto.CreateOrderRequest;
import com.edu.ecommerce.orderservice.dto.OrderItemRequest;
import com.edu.ecommerce.orderservice.dto.OrderResponse;
import com.edu.ecommerce.orderservice.dto.PageResponse;
import com.edu.ecommerce.orderservice.event.OrderCreatedEvent;
import com.edu.ecommerce.orderservice.exception.OrderNotFoundException;
import com.edu.ecommerce.orderservice.model.Order;
import com.edu.ecommerce.orderservice.repository.OrderRepository;

/**
 * Business logic for orders: place an order and read the orders of the logged-in customer.
 */
@Service
public class OrderService {

    private static final String ORDER_CREATED_EVENT = "OrderCreated";

    private final OrderRepository orderRepository;
    private final CatalogClient catalogClient;
    private final OutboxService outboxService;
    private final TransactionTemplate transactionTemplate;

    public OrderService(OrderRepository orderRepository, CatalogClient catalogClient,
                        OutboxService outboxService, TransactionTemplate transactionTemplate) {
        this.orderRepository = orderRepository;
        this.catalogClient = catalogClient;
        this.outboxService = outboxService;
        this.transactionTemplate = transactionTemplate;
    }

    /**
     * Places an order. The names and prices are read from the catalog, never from the customer.
     * The order and the OrderCreated event are saved in one database transaction (outbox pattern).
     *
     * <p>The catalog is asked before the transaction starts, so no database connection is held
     * while we wait for another service.
     * Assert checks that the values are not null and not blank; if one is, it stops with an exception.
     *
     * @param customerId    the Keycloak id of the customer, must not be empty
     * @param customerEmail the email of the customer, must not be empty
     * @param bearerToken   the token of the customer, passed on to the catalog, must not be empty
     * @param request       the ordered products and quantities, must not be null
     * @return the new order in the PENDING state
     * @throws com.edu.ecommerce.orderservice.exception.ProductNotFoundException    if a product is unknown
     * @throws com.edu.ecommerce.orderservice.exception.CatalogUnavailableException if the catalog is down
     * @throws IllegalArgumentException if a value is null or empty
     */
    public OrderResponse createOrder(String customerId, String customerEmail, String bearerToken,
                                     CreateOrderRequest request) {
        Assert.hasText(customerId, ErrorMessages.CUSTOMER_ID_REQUIRED);
        Assert.hasText(customerEmail, ErrorMessages.CUSTOMER_EMAIL_REQUIRED);
        Assert.hasText(bearerToken, ErrorMessages.TOKEN_VALUE_REQUIRED);
        Assert.notNull(request, ErrorMessages.REQUEST_REQUIRED);
        Assert.notEmpty(request.items(), ErrorMessages.ITEMS_REQUIRED);

        // The same product may appear twice in one request; add the quantities together.
        Map<String, Integer> wanted = new LinkedHashMap<>();
        for (OrderItemRequest item : request.items()) {
            wanted.merge(item.productId().trim(), item.quantity(), Integer::sum);
        }

        // 1. Ask the catalog, outside the database transaction.
        Map<String, CatalogProduct> products = new LinkedHashMap<>();
        for (String productId : wanted.keySet()) {
            products.put(productId, catalogClient.getProduct(productId, bearerToken));
        }

        // 2. Save the order and its event together, in one transaction.
        return transactionTemplate.execute(status -> {
            Order order = new Order(customerId, customerEmail);
            wanted.forEach((productId, quantity) -> {
                CatalogProduct product = products.get(productId);
                order.addItem(productId, product.name(), product.price(), quantity);
            });
            Order saved = orderRepository.save(order);
            outboxService.record(saved.getId(), ORDER_CREATED_EVENT, KafkaTopics.ORDER_CREATED,
                    OrderCreatedEvent.from(saved));
            return OrderResponse.from(saved);
        });
    }

    /**
     * Returns one order of the logged-in customer. An order of another customer is reported as
     * not found, so nobody can find out that it exists.
     *
     * @param customerId the Keycloak id of the customer, must not be empty
     * @param orderId    the order id, must not be empty
     * @return the order
     * @throws OrderNotFoundException   if the order does not exist or belongs to someone else
     * @throws IllegalArgumentException if an id is null or empty
     */
    @Transactional(readOnly = true)
    public OrderResponse getMyOrder(String customerId, String orderId) {
        Assert.hasText(customerId, ErrorMessages.CUSTOMER_ID_REQUIRED);
        Assert.hasText(orderId, ErrorMessages.ORDER_ID_REQUIRED);
        return orderRepository.findByIdAndCustomerId(orderId.trim(), customerId)
                .map(OrderResponse::from)
                .orElseThrow(() -> new OrderNotFoundException(ErrorMessages.ORDER_NOT_FOUND.formatted(orderId)));
    }

    /**
     * Returns the orders of the logged-in customer, newest first, one page at a time.
     * The page size is limited to the maximum from {@link ApiConstants#MAX_PAGE_SIZE}.
     *
     * @param customerId the Keycloak id of the customer, must not be empty
     * @param page       the page number starting at 0, negative values become 0
     * @param size       the page size, limited between 1 and the maximum
     * @return one page of orders
     * @throws IllegalArgumentException if the id is null or empty
     */
    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getMyOrders(String customerId, int page, int size) {
        Assert.hasText(customerId, ErrorMessages.CUSTOMER_ID_REQUIRED);
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), ApiConstants.MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.from(orderRepository.findByCustomerId(customerId, pageable).map(OrderResponse::from));
    }
}