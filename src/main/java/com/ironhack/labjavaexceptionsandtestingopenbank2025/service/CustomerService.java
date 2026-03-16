package com.ironhack.labjavaexceptionsandtestingopenbank2025.service;

import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request.CreateCustomerRequest;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request.UpdateCustomerRequest;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.CustomerResponse;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.CustomerSummary;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.mapper.CustomerMapper;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.model.Customer;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

@Service
public class CustomerService {

    private final HashMap<Long, Customer> customers = new HashMap<>();
    private Long nextId = 1L;

    public CustomerService() {
        seed();
    }

    private void seed() {
        Customer c1 = new Customer(nextId++, "John Doe", "john@mail.com", 30, "123 Main St");
        Customer c2 = new Customer(nextId++, "Jane Smith", "jane@mail.com", 25, "456 Elm St");
        customers.put(c1.getId(), c1);
        customers.put(c2.getId(), c2);
    }

    public void reset() {
        customers.clear();
        nextId = 1L;
        seed();
    }

    public List<CustomerSummary> getAll() {
        return CustomerMapper.toSummaryList(customers.values().stream().toList());
    }

    public CustomerResponse create(CreateCustomerRequest request) {
        Customer customer = CustomerMapper.toModel(request);
        customer.setId(nextId++);
        customers.put(customer.getId(), customer);
        return CustomerMapper.toResponse(customer);
    }

    public CustomerResponse findById(Long id) {
        Customer customer = getCustomerOrThrow(id);
        return CustomerMapper.toResponse(customer);
    }

    public CustomerResponse findByEmail(String email) {
        Customer customer = customers.values().stream()
                .filter(c -> c.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Customer with email " + email + " not found"));
        return CustomerMapper.toResponse(customer);
    }

    public CustomerResponse update(Long id, UpdateCustomerRequest request) {
        Customer existing = getCustomerOrThrow(id);
        if (request.getName() != null) existing.setName(request.getName());
        if (request.getEmail() != null) existing.setEmail(request.getEmail());
        if (request.getAge() >= 18) existing.setAge(request.getAge());
        if (request.getAddress() != null) existing.setAddress(request.getAddress());
        return CustomerMapper.toResponse(existing);
    }

    public void delete(Long id) {
        getCustomerOrThrow(id);
        customers.remove(id);
    }

    private Customer getCustomerOrThrow(Long id) {
        Customer customer = customers.get(id);
        if (customer == null) {
            throw new RuntimeException("Customer not found with id: " + id);
        }
        return customer;
    }
}