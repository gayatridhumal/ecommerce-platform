package com.edu.customer_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.edu.customer_service.constant.ApiDocConstants;
import com.edu.customer_service.dto.CustomerRequest;
import com.edu.customer_service.dto.CustomerResponse;
import com.edu.customer_service.service.CustomerService;
import com.edu.customer_service.util.JwtUtil;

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

@RestController
@RequestMapping("/api/v1/customers")
@Tag(name = ApiDocConstants.TAG_NAME, description = ApiDocConstants.TAG_DESCRIPTION)
@SecurityRequirement(name = ApiDocConstants.SECURITY_SCHEME)
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }


    /**
     * Returns the profile of the logged-in user.
     *
     * @param jwt the login token of the caller, injected by Spring Security
     * @return the caller's profile (HTTP 200), or 404 if no profile exists yet
     */
    @Operation(
            summary = "Get my profile",
            description = "Returns the profile of the logged-in user. The user is identified by the token, not by an id.")
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_OK, description = ApiDocConstants.RESPONSE_OK,
                    content = @Content(schema = @Schema(implementation = CustomerResponse.class),
                            mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_NOT_FOUND, description = ApiDocConstants.RESPONSE_NOT_FOUND,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE))
    })
    @GetMapping("/profile")
    public CustomerResponse getMyProfile(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return service.getProfile(JwtUtil.getSubject(jwt));
    }


    /**
     * Creates or updates the profile of the logged-in user.
     *
     * @param jwt     the login token of the caller, injected by Spring Security
     * @param request the new profile data, validated before this method runs
     * @return the saved profile (HTTP 200), or 400 if the data is invalid
     */
    @Operation(
            summary = "Create or update my profile",
            description = "Creates the profile on the first call and updates it on later calls.")
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_OK, description = ApiDocConstants.RESPONSE_OK,
                    content = @Content(schema = @Schema(implementation = CustomerResponse.class),
                            mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_BAD_REQUEST, description = ApiDocConstants.RESPONSE_BAD_REQUEST,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content)
    })
    @PutMapping("/profile")
    public CustomerResponse saveMyProfile(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                          @Valid @RequestBody CustomerRequest request) {
        return service.saveProfile(JwtUtil.getSubject(jwt), JwtUtil.getEmail(jwt), request);
    }


    /**
     * Lists all customers. Only administrators may call this.
     *
     * @return all customers (HTTP 200)
     */
    @Operation(
            summary = "List all customers",
            description = "Returns every customer. Only administrators may call this.")
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_OK, description = ApiDocConstants.RESPONSE_OK,
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = CustomerResponse.class)),
                            mediaType = MediaType.APPLICATION_JSON_VALUE)),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_FORBIDDEN, description = ApiDocConstants.RESPONSE_FORBIDDEN,
                    content = @Content)
    })
    @GetMapping
    public List<CustomerResponse> getAllCustomers() {
        return service.getAllCustomers();
    }


    /**
     * Deletes a customer. Only administrators may call this.
     *
     * @param id the database id of the customer to delete
     * @throws com.edu.customer_service.exception.CustomerNotFoundException if the id does not exist (HTTP 404)
     */
    @Operation(
            summary = "Delete a customer",
            description = "Deletes a customer by id. Only administrators may call this.")
    @ApiResponses({
            @ApiResponse(responseCode = ApiDocConstants.HTTP_NO_CONTENT, description = ApiDocConstants.RESPONSE_DELETED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_UNAUTHORIZED, description = ApiDocConstants.RESPONSE_UNAUTHORIZED,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_FORBIDDEN, description = ApiDocConstants.RESPONSE_FORBIDDEN,
                    content = @Content),
            @ApiResponse(responseCode = ApiDocConstants.HTTP_NOT_FOUND, description = ApiDocConstants.RESPONSE_NOT_FOUND,
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class),
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE))
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCustomer(
            @Parameter(description = ApiDocConstants.PARAM_CUSTOMER_ID) @PathVariable Long id) {
        service.deleteCustomer(id);
    }
}