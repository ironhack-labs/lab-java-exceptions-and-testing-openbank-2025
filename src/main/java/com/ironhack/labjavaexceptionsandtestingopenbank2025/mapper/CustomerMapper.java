package com.ironhack.labjavaexceptionsandtestingopenbank2025.mapper;

import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request.CreateCustomerRequest;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.CustomerResponse;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.CustomerSummary;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.model.Customer;

import java.util.ArrayList;
import java.util.List;

public class CustomerMapper {

    private CustomerMapper() {
    }

    public static Customer toModel(CreateCustomerRequest request) {
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setAge(request.getAge());
        customer.setAddress(request.getAddress());
        return customer;
    }

    public static CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getAge(),
                customer.getAddress()
        );
    }


    public static CustomerSummary toSummary(Customer customer) {

        return new CustomerSummary(
                customer.getId(),
                customer.getName()
        );
    }

    public static List<CustomerSummary> toSummaryList(List<Customer> customers) {
         List<CustomerSummary> customerSummaryList = new ArrayList<>();
            for (Customer customer : customers) {
                customerSummaryList.add(toSummary(customer)
                );
            }
            return customerSummaryList;
    }
}
