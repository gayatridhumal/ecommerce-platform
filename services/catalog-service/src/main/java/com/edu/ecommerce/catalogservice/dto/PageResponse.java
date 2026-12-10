package com.edu.ecommerce.catalogservice.dto;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.util.Assert;

import com.edu.ecommerce.catalogservice.constant.ErrorMessages;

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