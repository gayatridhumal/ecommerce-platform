package com.edu.ecommerce.inventoryservice.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import com.edu.ecommerce.inventoryservice.constant.ErrorMessages;
import com.edu.ecommerce.inventoryservice.dto.ReservationItem;
import com.edu.ecommerce.inventoryservice.dto.ReservationRequest;
import com.edu.ecommerce.inventoryservice.dto.ReservationResponse;
import com.edu.ecommerce.inventoryservice.dto.StockResponse;
import com.edu.ecommerce.inventoryservice.exception.InsufficientStockException;
import com.edu.ecommerce.inventoryservice.exception.StockNotFoundException;
import com.edu.ecommerce.inventoryservice.model.ReservationStatus;
import com.edu.ecommerce.inventoryservice.model.Stock;
import com.edu.ecommerce.inventoryservice.model.StockReservation;
import com.edu.ecommerce.inventoryservice.repository.StockRepository;
import com.edu.ecommerce.inventoryservice.repository.StockReservationRepository;

/**
 * Business logic for stock: set the quantity of a product, hold stock for an order,
 * give it back, or mark it as sold.
 *
 * <p>Every method that changes data runs in one database transaction. If anything fails,
 * all changes of that call are rolled back, so an order never holds only part of its items.
 */
@Service
public class StockService {

    private final StockRepository stockRepository;
    private final StockReservationRepository reservationRepository;

    public StockService(StockRepository stockRepository, StockReservationRepository reservationRepository) {
        this.stockRepository = stockRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Returns the stock of one product.
     *
     * @param productId the product id, must not be empty
     * @return the stock
     * @throws StockNotFoundException   if the product has no stock record
     * @throws IllegalArgumentException if the id is null or empty
     */
    @Transactional(readOnly = true)
    public StockResponse getStock(String productId) {
        Assert.hasText(productId, ErrorMessages.PRODUCT_ID_REQUIRED);
        return StockResponse.from(findStock(productId.trim()));
    }

    /**
     * Sets the sellable quantity of a product. Creates the stock record if the product has none yet.
     * Reserved items are not touched.
     *
     * @param productId the product id, must not be empty
     * @param quantity  the new available quantity, must not be negative
     * @return the saved stock
     * @throws IllegalArgumentException if the id is empty or the quantity is negative
     */
    @Transactional
    public StockResponse setStock(String productId, int quantity) {
        Assert.hasText(productId, ErrorMessages.PRODUCT_ID_REQUIRED);
        Assert.isTrue(quantity >= 0, ErrorMessages.QUANTITY_MUST_NOT_BE_NEGATIVE);
        String id = productId.trim();
        Stock stock = stockRepository.findByProductId(id)
                .orElseGet(() -> new Stock(id, quantity));
        stock.updateAvailableQuantity(quantity);
        return StockResponse.from(stockRepository.save(stock));
    }

    /**
     * Holds stock for an order. It is all or nothing: if one product has too little stock,
     * nothing is held. Calling it again for the same order changes nothing and returns the
     * existing reservations, so a message that arrives twice is harmless (idempotent).
     * Assert checks that the values are not null and not blank; if one is, it stops with an exception.
     *
     * @param request the order id and its items, must not be null
     * @return one reservation line per product
     * @throws StockNotFoundException     if a product has no stock record
     * @throws InsufficientStockException if a product has too little available stock
     * @throws IllegalArgumentException   if the request is null or incomplete
     */
    @Transactional
    public List<ReservationResponse> reserve(ReservationRequest request) {
        Assert.notNull(request, ErrorMessages.REQUEST_REQUIRED);
        Assert.hasText(request.orderId(), ErrorMessages.ORDER_ID_REQUIRED);
        Assert.notEmpty(request.items(), ErrorMessages.ITEMS_REQUIRED);
        String orderId = request.orderId().trim();

        List<StockReservation> existing = reservationRepository.findByOrderId(orderId);
        if (!existing.isEmpty()) {
            return toResponses(existing);
        }

        // The same product may appear twice in one request; add the quantities together.
        Map<String, Integer> wanted = new LinkedHashMap<>();
        for (ReservationItem item : request.items()) {
            wanted.merge(item.productId().trim(), item.quantity(), Integer::sum);
        }

        List<StockReservation> created = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : wanted.entrySet()) {
            Stock stock = findStock(entry.getKey());
            if (!stock.canReserve(entry.getValue())) {
                throw new InsufficientStockException(ErrorMessages.INSUFFICIENT_STOCK.formatted(
                        entry.getKey(), entry.getValue(), stock.getAvailableQuantity()));
            }
            stock.reserve(entry.getValue());
            created.add(reservationRepository.save(
                    new StockReservation(orderId, entry.getKey(), entry.getValue())));
        }
        return toResponses(created);
    }

    /**
     * Gives the held stock of an order back, for example after a failed payment.
     * Only reservations in the RESERVED state are changed, so calling it twice, or for an
     * order that holds nothing, is harmless (idempotent).
     *
     * @param orderId the order id, must not be empty
     * @return the reservation lines of the order, empty if it held nothing
     * @throws IllegalArgumentException if the id is null or empty
     */
    @Transactional
    public List<ReservationResponse> releaseOrder(String orderId) {
        Assert.hasText(orderId, ErrorMessages.ORDER_ID_REQUIRED);
        List<StockReservation> reservations = reservationRepository.findByOrderId(orderId.trim());
        for (StockReservation reservation : reservations) {
            if (reservation.getStatus() != ReservationStatus.RESERVED) {
                continue;
            }
            findStock(reservation.getProductId()).release(reservation.getQuantity());
            reservation.markReleased();
        }
        return toResponses(reservations);
    }

    /**
     * Marks the held stock of an order as sold, after a successful payment.
     * Only reservations in the RESERVED state are changed, so calling it twice is harmless (idempotent).
     *
     * @param orderId the order id, must not be empty
     * @return the reservation lines of the order, empty if it held nothing
     * @throws IllegalArgumentException if the id is null or empty
     */
    @Transactional
    public List<ReservationResponse> commitOrder(String orderId) {
        Assert.hasText(orderId, ErrorMessages.ORDER_ID_REQUIRED);
        List<StockReservation> reservations = reservationRepository.findByOrderId(orderId.trim());
        for (StockReservation reservation : reservations) {
            if (reservation.getStatus() != ReservationStatus.RESERVED) {
                continue;
            }
            findStock(reservation.getProductId()).commit(reservation.getQuantity());
            reservation.markCommitted();
        }
        return toResponses(reservations);
    }

    private Stock findStock(String productId) {
        return stockRepository.findByProductId(productId)
                .orElseThrow(() -> new StockNotFoundException(
                        ErrorMessages.STOCK_NOT_FOUND_BY_PRODUCT.formatted(productId)));
    }

    private List<ReservationResponse> toResponses(List<StockReservation> reservations) {
        return reservations.stream().map(ReservationResponse::from).toList();
    }
}