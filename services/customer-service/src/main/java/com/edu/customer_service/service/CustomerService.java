package com.edu.customer_service.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import com.edu.customer_service.constant.ErrorMessages;
import com.edu.customer_service.dto.CustomerRequest;
import com.edu.customer_service.dto.CustomerResponse;
import com.edu.customer_service.exception.CustomerNotFoundException;
import com.edu.customer_service.model.Customer;
import com.edu.customer_service.repository.CustomerRepository;

@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    /**
     * Returns the profile of one user.
     *
     * @param keycloakId the Keycloak user id, must not be empty
     * @return the profile
     * @throws CustomerNotFoundException if the user has no profile yet
     * @throws IllegalArgumentException  if the id is null or empty
     */
    @Transactional(readOnly = true)
    public CustomerResponse getProfile(String keycloakId) {
        Assert.hasText(keycloakId, ErrorMessages.KEYCLOAK_ID_REQUIRED);
        return repository.findByKeycloakId(keycloakId)
                .map(CustomerResponse::from)
                .orElseThrow(() -> new CustomerNotFoundException(ErrorMessages.PROFILE_NOT_FOUND));
    }

    /**
     * Creates the profile on the first call and updates it on later calls.
     *
     * @param keycloakId the Keycloak user id, must not be empty
     * @param email      the email from the token, used only when the profile is created
     * @param request    the new profile data, must not be null
     * @return the saved profile
     * @throws IllegalArgumentException if a required value is null or empty
     */
    @Transactional
    public CustomerResponse saveProfile(String keycloakId, String email, CustomerRequest request) {
        Assert.hasText(keycloakId, ErrorMessages.KEYCLOAK_ID_REQUIRED);
        Assert.hasText(email, ErrorMessages.EMAIL_REQUIRED);
        Assert.notNull(request, ErrorMessages.REQUEST_REQUIRED);

        Customer customer = repository.findByKeycloakId(keycloakId)
                .orElseGet(() -> new Customer(keycloakId, email));
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setPhone(request.phone());
        return CustomerResponse.from(repository.save(customer));
    }

    /**
     * Returns all customers. Intended for administrators.
     *
     * @return the list of customers, empty if there are none
     */
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return repository.findAll().stream()
                .map(CustomerResponse::from)
                .toList();
    }

    /**
     * Deletes a customer by database id. Intended for administrators.
     *
     * @param id the customer id, must not be null
     * @throws CustomerNotFoundException if no customer has this id
     * @throws IllegalArgumentException  if the id is null
     */
    @Transactional
    public void deleteCustomer(Long id) {
        Assert.notNull(id, ErrorMessages.CUSTOMER_ID_REQUIRED);
        if (!repository.existsById(id)) {
            throw new CustomerNotFoundException(ErrorMessages.CUSTOMER_NOT_FOUND_BY_ID.formatted(id));
        }
        repository.deleteById(id);
    }
}