package com.edu.customer_service.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional(readOnly = true)
    public CustomerResponse getByKeycloakId(String keycloakId) {
        return repository.findByKeycloakId(keycloakId)
                .map(CustomerResponse::from)
                .orElseThrow(() -> new CustomerNotFoundException("No profile yet for this user"));
    }

    @Transactional
    public CustomerResponse createOrUpdate(String keycloakId, String email, CustomerRequest request) {
        Customer customer = repository.findByKeycloakId(keycloakId)
                .orElseGet(() -> new Customer(keycloakId, email));
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setPhone(request.phone());
        return CustomerResponse.from(repository.save(customer));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> findAll() {
        return repository.findAll().stream().map(CustomerResponse::from).toList();
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new CustomerNotFoundException("Customer " + id + " not found");
        }
        repository.deleteById(id);
    }
}