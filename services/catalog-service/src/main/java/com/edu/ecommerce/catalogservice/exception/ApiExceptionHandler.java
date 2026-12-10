package com.edu.ecommerce.catalogservice.exception;

import java.util.stream.Collectors;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.edu.ecommerce.catalogservice.constant.ErrorMessages;

/**
 * Converts exceptions into clean HTTP error responses in the standard
 * RFC 9457 {@link ProblemDetail} format.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /**
     * Handles a missing product.
     *
     * @param ex the exception
     * @return a 404 response
     */
    @ExceptionHandler(ProductNotFoundException.class)
    public ProblemDetail handleProductNotFound(ProductNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle(ErrorMessages.TITLE_PRODUCT_NOT_FOUND);
        return problem;
    }

    /**
     * Handles a missing category.
     *
     * @param ex the exception
     * @return a 404 response
     */
    @ExceptionHandler(CategoryNotFoundException.class)
    public ProblemDetail handleCategoryNotFound(CategoryNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle(ErrorMessages.TITLE_CATEGORY_NOT_FOUND);
        return problem;
    }

    /**
     * Handles a duplicate SKU or category name found by our own check.
     *
     * @param ex the exception
     * @return a 409 response
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ProblemDetail handleDuplicate(DuplicateResourceException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle(ErrorMessages.TITLE_DUPLICATE);
        return problem;
    }

    /**
     * Handles a duplicate found by the database itself. This happens when two requests with the
     * same SKU arrive at the same moment and both pass our check; the unique index stops the second.
     *
     * @param ex the exception
     * @return a 409 response
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public ProblemDetail handleDuplicateKey(DuplicateKeyException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ErrorMessages.DUPLICATE_VALUE);
        problem.setTitle(ErrorMessages.TITLE_DUPLICATE);
        return problem;
    }

    /**
     * Handles request bodies that break the validation rules.
     *
     * @param ex the exception, contains all field errors
     * @return a 400 response that lists every invalid field
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problem.setTitle(ErrorMessages.TITLE_VALIDATION_FAILED);
        return problem;
    }
}