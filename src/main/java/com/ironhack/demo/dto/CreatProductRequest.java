package com.ironhack.demo.dto;

import jakarta.validation.constraints.NotBlank;

public class CreatProductRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String category;

    public CreatProductRequest(){
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public CreatProductRequest(String name, String price) {
        this.name = name;
        this.category = price;
    }
}
