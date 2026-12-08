
package com.edu.customer_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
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

import com.edu.customer_service.dto.CustomerRequest;
import com.edu.customer_service.dto.CustomerResponse;
import com.edu.customer_service.service.CustomerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @GetMapping("/profile")
    public CustomerResponse me(@AuthenticationPrincipal Jwt jwt) {
        return service.getByKeycloakId(jwt.getSubject());
    }

    @PutMapping("/profile")
    public CustomerResponse updateMe(@AuthenticationPrincipal Jwt jwt,
                                     @Valid @RequestBody CustomerRequest request) {
        return service.createOrUpdate(jwt.getSubject(), jwt.getClaimAsString("email"), request);
    }

    @GetMapping
    public List<CustomerResponse> all() {
        return service.findAll();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}