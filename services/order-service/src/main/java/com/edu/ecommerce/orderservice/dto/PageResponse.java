package com.edu.ecommerce.orderservice.dto;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.util.Assert;

import com.edu.ecommerce.orderservice.constant.ErrorMessages;

/**
 * One page of results. We return this simple object instead of Spring's own Page,
 * because Spring warns against sending its Page type as JSON.
 *
 * @param content       the items on this page
 * @param page          the page number, starting at 0
 * @param size          the page size that was used
 * @param totalElements how many items exist in total
 * @param totalPages    how many pages exist in total
 * @param <T>           the type of the items
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {

    /**
     * Converts a Spring Data page into a response.
     *
     * @param page the page, must not be null
     * @param <T>  the type of the items
     * @return the response object
     * @throws IllegalArgumentException if the page is null
     */
    public static <T> PageResponse<T> from(Page<T> page) {
        Assert.notNull(page, ErrorMessages.PAGE_REQUIRED);
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}