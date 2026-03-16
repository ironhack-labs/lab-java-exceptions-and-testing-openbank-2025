package com.ironhack.labjavaexceptionsandtestingopenbank2025.exception;

public class InvalidPriceRangeException extends RuntimeException {
    public InvalidPriceRangeException(String message) {
        super(message);
    }
}