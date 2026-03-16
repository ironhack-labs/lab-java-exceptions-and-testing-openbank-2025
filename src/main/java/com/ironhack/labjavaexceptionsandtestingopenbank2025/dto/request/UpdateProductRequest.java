package com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class UpdateProductRequest {

    @Size(min = 3, max = 100, message = "Product name must be between 3 and 100 characters")
    private String name;

    @Positive(message = "Price must be greater than zero")
    private double price;

    @Size(min = 3, max = 50, message = "Category must be between 3 and 50 characters")
    private String category;

    @Positive(message = "Quantity must be greater than zero")
    private int quantity;


    public UpdateProductRequest() {
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

}
