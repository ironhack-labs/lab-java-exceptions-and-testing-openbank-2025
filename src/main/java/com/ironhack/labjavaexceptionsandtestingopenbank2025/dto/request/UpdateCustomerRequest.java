package com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class UpdateCustomerRequest {

    @Size(min = 1, max = 100 , message = "Customer name must be between 1 and 100 characters")
    private String name;

    @Email(message = "Email should be valid")
    private String email;

    @Min(value = 18, message = "Age must be at least 18")
    private int age;


    @Size(min = 1, max = 200, message = "Address must be between 1 and 200 characters")
    private String address;

    public UpdateCustomerRequest() {
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public int getAge() {
        return age;
    }

    public String getAddress() {
        return address;
    }
}
