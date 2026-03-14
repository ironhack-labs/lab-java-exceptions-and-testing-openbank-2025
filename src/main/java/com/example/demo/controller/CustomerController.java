package com.example.demo.controller;

import com.example.demo.dto.CustomerDTO;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.CustomerMapper;
import com.example.demo.model.Customer;
import com.example.demo.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for managing Customer resources.
 * Accepts and returns CustomerDTO objects; maps to/from Customer entities internally.
 * All endpoints require a valid API-Key header for authentication.
 */
@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final CustomerMapper customerMapper;
    private static final String AUTH_KEY = "123456";

    public CustomerController(CustomerService customerService, CustomerMapper customerMapper) {
        this.customerService = customerService;
        this.customerMapper = customerMapper;
    }

    private boolean isUnauthorized(String apiKey) {
        return apiKey == null || !apiKey.equals(AUTH_KEY);
    }

    /**
     * POST /customers — Adds a new customer.
     */
    @PostMapping
    public ResponseEntity<String> addCustomer(
            @RequestHeader(value = "API-Key", required = false) String apiKey,
            @Valid @RequestBody CustomerDTO customerDTO) {

        if (isUnauthorized(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing API key");
        }
        customerService.addCustomer(customerMapper.toEntity(customerDTO));
        return ResponseEntity.status(HttpStatus.CREATED).body("Customer added successfully!");
    }

    /**
     * GET /customers — Retrieves all customers as DTOs.
     */
    @GetMapping
    public ResponseEntity<?> getAllCustomers(
            @RequestHeader(value = "API-Key", required = false) String apiKey) {

        if (isUnauthorized(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing API key");
        }
        List<CustomerDTO> dtos = customerService.getAllCustomers().stream()
                .map(customerMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * GET /customers/{email} — Retrieves a customer by email.
     */
    @GetMapping("/{email:.+}")
    public ResponseEntity<?> getCustomerByEmail(
            @RequestHeader(value = "API-Key", required = false) String apiKey,
            @PathVariable String email) {

        if (isUnauthorized(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing API key");
        }
        Customer customer = customerService.getCustomerByEmail(email);
        if (customer == null) {
            throw new ResourceNotFoundException("Customer with email '" + email + "' not found");
        }
        return ResponseEntity.ok(customerMapper.toDTO(customer));
    }

    /**
     * PUT /customers/{email} — Updates a customer by email.
     */
    @PutMapping("/{email}")
    public ResponseEntity<String> updateCustomer(
            @RequestHeader(value = "API-Key", required = false) String apiKey,
            @PathVariable String email,
            @Valid @RequestBody CustomerDTO updatedDTO) {

        if (isUnauthorized(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing API key");
        }
        boolean updated = customerService.updateCustomer(email, customerMapper.toEntity(updatedDTO));
        if (!updated) {
            throw new ResourceNotFoundException("Customer with email '" + email + "' not found");
        }
        return ResponseEntity.ok("Customer successfully updated!");
    }

    /**
     * DELETE /customers/{email} — Deletes a customer by email.
     */
    @DeleteMapping("/{email}")
    public ResponseEntity<String> deleteCustomer(
            @RequestHeader(value = "API-Key", required = false) String apiKey,
            @PathVariable String email) {

        if (isUnauthorized(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing API key");
        }
        boolean deleted = customerService.deleteCustomer(email);
        if (!deleted) {
            throw new ResourceNotFoundException("Customer with email '" + email + "' not found");
        }
        return ResponseEntity.ok("Customer successfully deleted!");
    }
}