package com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response;

public class CustomerSummary {

    private  final Long id;
    private final String name;


    public CustomerSummary(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
