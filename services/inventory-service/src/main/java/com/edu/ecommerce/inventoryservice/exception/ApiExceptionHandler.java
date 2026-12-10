package com.edu.ecommerce.inventoryservice.exception;

import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.edu.ecommerce.inventoryservice.constant.ErrorMessages;

/**
 * Converts exceptions into clean HTTP error responses in the standard
 * RFC 9457 {@link ProblemDetail} format.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /**
     * Handles a product without stock record.
     *
     * @param ex the exception
     * @return a 404 response
     */
    @ExceptionHandler(StockNotFoundException.class)
    public ProblemDetail handleStockNotFound(StockNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle(ErrorMessages.TITLE_STOCK_NOT_FOUND);
        return problem;
    }

    /**
     * Handles an order that asks for more than is available.
     *
     * @param ex the exception
     * @return a 409 response
     */
    @ExceptionHandler(InsufficientStockException.class)
    public ProblemDetail handleInsufficientStock(InsufficientStockException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle(ErrorMessages.TITLE_INSUFFICIENT_STOCK);
        return problem;
    }

    /**
     * Handles two requests that changed the same stock row at the same moment.
     * The optimistic lock stopped the second one; the caller may simply retry.
     *
     * @param ex the exception
     * @return a 409 response
     */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail handleConcurrentUpdate(OptimisticLockingFailureException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ErrorMessages.CONCURRENT_UPDATE);
        problem.setTitle(ErrorMessages.TITLE_CONCURRENT_UPDATE);
        return problem;
    }

    /**
     * Handles a database rule that stopped a write, for example a unique constraint when two
     * identical requests arrive at the same moment.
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