package com.example.demo.Controllers;

import com.example.demo.Services.CustomerService;
import com.example.demo.Models.Customer;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    @GetMapping("/{email}")
    public Customer getCustomerByEmail(@PathVariable String email) {
        return customerService.getByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer was not found"));
    }

    @PostMapping
    public ResponseEntity<Customer> createCustomer(@Valid @RequestBody Customer customer) {
        customerService.addCustomer(customer);
        return new ResponseEntity<>(customer, HttpStatus.CREATED);
    }

    @PutMapping("/{email}")
    public String updateCustomer(@PathVariable String email, @Valid @RequestBody Customer customer) {
        if (customerService.updateCustomer(email, customer)) {
            return "Customer has been updated successfully";
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer was not found");
    }

    @DeleteMapping("/{email}")
    public String deleteCustomer(@PathVariable String email) {
        if (customerService.deleteCustomer(email)) {
            return "Customer has been deleted successfully";
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer was not found");
    }
}