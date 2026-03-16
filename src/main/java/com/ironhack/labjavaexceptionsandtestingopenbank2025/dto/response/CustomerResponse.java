package com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response;

public class CustomerResponse {

    private final Long id;
    private final String name;
    private final String email;
    private final int age;
    private final String address;

    public  CustomerResponse(Long id, String name, String email, int age, String address) {
    this.id = id;
    this.name = name;
    this.email = email;
    this.age = age;
    this.address = address;
    }

    public Long getId() {
        return id;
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
