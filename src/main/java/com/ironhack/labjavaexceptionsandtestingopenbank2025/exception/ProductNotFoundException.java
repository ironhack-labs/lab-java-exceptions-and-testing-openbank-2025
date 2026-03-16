package com.ironhack.labjavaexceptionsandtestingopenbank2025.exception;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String message) {
        super(message);
    }
}