package com.edu.ecommerce.orderservice.exception;

import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.edu.ecommerce.orderservice.constant.ErrorMessages;

/**
 * Converts exceptions into clean HTTP error responses in the standard
 * RFC 9457 {@link ProblemDetail} format.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /**
     * Handles a missing order.
     *
     * @param ex the exception
     * @return a 404 response
     */
    @ExceptionHandler(OrderNotFoundException.class)
    public ProblemDetail handleOrderNotFound(OrderNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle(ErrorMessages.TITLE_ORDER_NOT_FOUND);
        return problem;
    }

    /**
     * Handles an ordered product that the catalog does not know.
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
     * Handles a catalog that is down or answers with an error.
     *
     * @param ex the exception
     * @return a 503 response
     */
    @ExceptionHandler(CatalogUnavailableException.class)
    public ProblemDetail handleCatalogUnavailable(CatalogUnavailableException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
        problem.setTitle(ErrorMessages.TITLE_CATALOG_UNAVAILABLE);
        return problem;
    }

    /**
     * Handles tokens that are valid but miss required information.
     *
     * @param ex the exception
     * @return a 401 response
     */
    @ExceptionHandler(InvalidTokenException.class)
    public ProblemDetail handleInvalidToken(InvalidTokenException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
        problem.setTitle(ErrorMessages.TITLE_INVALID_TOKEN);
        return problem;
    }

    /**
     * Handles two requests that changed the same order at the same moment.
     * The optimistic lock stopped the second one; the caller may simply retry.
     *
     * @param ex the exception
     * @return a 409 response
     */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail handleConcurrentUpdate(OptimisticLockingFailureException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ErrorMessages.CONCURRENT_UPDATE);
        problem.setTitle(ErrorMessages.TITLE_CONFLICT);
        return problem;
    }

    /**
     * Handles a database rule that stopped a write.
     *
     * @param ex the exception
     * @return a 409 response
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataConflict(DataIntegrityViolationException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ErrorMessages.DATA_CONFLICT);
        problem.setTitle(ErrorMessages.TITLE_CONFLICT);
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