package com.ironhack.labjavaexceptionsandtestingopenbank2025.exception;

public class InvalidApiKeyException extends RuntimeException {
    public InvalidApiKeyException(String message) {
        super(message);
    }
}