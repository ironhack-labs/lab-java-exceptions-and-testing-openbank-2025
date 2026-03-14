package com.example.demo.service;

import com.example.demo.model.Customer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class for managing Customer entities.
 * Uses an in-memory map with email as the unique key.
 */
@Service
public class CustomerService {

    private final Map<String, Customer> customerMap = new HashMap<>();

    public void addCustomer(Customer customer) {
        customerMap.put(customer.getEmail(), customer);
    }

    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customerMap.values());
    }

    public Customer getCustomerByEmail(String email) {
        return customerMap.get(email);
    }

    public boolean updateCustomer(String email, Customer updatedCustomer) {
        if (customerMap.containsKey(email)) {
            customerMap.remove(email);
            customerMap.put(updatedCustomer.getEmail(), updatedCustomer);
            return true;
        }
        return false;
    }

    public boolean deleteCustomer(String email) {
        return customerMap.remove(email) != null;
    }
}