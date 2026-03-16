package com.ironhack.labjavaexceptionsandtestingopenbank2025.controller;

import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request.CreateCustomerRequest;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request.UpdateCustomerRequest;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.CustomerResponse;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.CustomerSummary;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<List<CustomerSummary>> getAll(@RequestParam(required = false) String email) {
        if (email != null) {
            CustomerResponse found = customerService.findByEmail(email);
            return ResponseEntity.ok(List.of(new CustomerSummary(found.getId(), found.getName())));
        }
        return ResponseEntity.ok(customerService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.findById(id));
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CreateCustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> update(@PathVariable Long id, @Valid @RequestBody UpdateCustomerRequest request) {
        return ResponseEntity.ok(customerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}