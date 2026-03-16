package com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response;

public class ProductResponse {
    private final Long id;
    private final  String name;
    private final double price;
    private final  String category;
    private final  int quantity;

    public ProductResponse(Long id, String name, double price, String category, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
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
