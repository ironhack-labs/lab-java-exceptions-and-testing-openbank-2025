package com.example.demo.mapper;

import com.example.demo.dto.CustomerDTO;
import com.example.demo.model.Customer;
import org.springframework.stereotype.Component;

/**
 * Manual mapper between Customer entity and CustomerDTO.
 * Handles conversion in both directions.
 */
@Component
public class CustomerMapper {

    /**
     * Converts a CustomerDTO to a Customer entity.
     *
     * @param dto The CustomerDTO to convert.
     * @return A Customer entity with values from the DTO.
     */
    public Customer toEntity(CustomerDTO dto) {
        return new Customer(
                dto.getName(),
                dto.getEmail(),
                dto.getAge(),
                dto.getAddress()
        );
    }

    /**
     * Converts a Customer entity to a CustomerDTO.
     *
     * @param customer The Customer entity to convert.
     * @return A CustomerDTO with values from the entity.
     */
    public CustomerDTO toDTO(Customer customer) {
        return new CustomerDTO(
                customer.getName(),
                customer.getEmail(),
                customer.getAge(),
                customer.getAddress()
        );
    }
}