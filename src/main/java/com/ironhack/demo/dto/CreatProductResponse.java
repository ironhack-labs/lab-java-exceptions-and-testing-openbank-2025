package com.ironhack.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class CreatProductResponse {
    @NotBlank
    private String name;
    @Positive
    private int price;
    @NotBlank
    private String category;


    public CreatProductResponse(String name, int price, String catogery) {
        this.name = name;
        this.price = price;
        this.category = catogery;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public CreatProductResponse(String name, int price) {
        this.name = name;
        this.price = price;
    }
}

