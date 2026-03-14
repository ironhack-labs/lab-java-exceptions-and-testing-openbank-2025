package com.ironhack.demo.Service;

import com.ironhack.demo.Model.Customer;
import com.ironhack.demo.dto.CreateCustomerRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CustomerService {

    private final Map<String, Customer> customers = new HashMap<>();

    public Customer save(CreateCustomerRequest request) {
        if (customers.containsKey(request.getEmail())) {
            throw new IllegalArgumentException("Customer with email " + request.getEmail() + " already exists");
        }
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customers.put(request.getEmail(),customer);

        return customer;
    }
    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers.values());
    }
    public Customer getCustomerByEmail(String email) {
        return customers.get(email);
    }
    public Customer updateCustomer(String email, CreateCustomerRequest request) {
        Customer old=customers.get(email);
        if (!customers.containsKey(email)) {
            throw new IllegalArgumentException("Customer with email " + email + " not found");
        }
        if (!email.equals(request.getEmail())) {
            throw new IllegalArgumentException("Cannot change email via this endpoint");
        }
        customers.put(email, old);
        return old;
    }
    public void deleteCustomer(String email) {
        if (!customers.containsKey(email)) {
            throw new IllegalArgumentException( email + "not found");
        }
        customers.remove(email);
    }}











