package com.edu.customer_service.exception;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.edu.customer_service.constant.ErrorMessages;

@RestControllerAdvice
public class ApiExceptionHandler {

    /**
     * Handles a missing customer.
     *
     * @param ex the exception
     * @return a 404 response
     */
    @ExceptionHandler(CustomerNotFoundException.class)
    public ProblemDetail handleNotFound(CustomerNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle(ErrorMessages.TITLE_CUSTOMER_NOT_FOUND);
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
}