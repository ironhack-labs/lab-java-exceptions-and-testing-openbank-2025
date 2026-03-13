package com.ironhack.lab3.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class Customer {

    @NotBlank (message = "Name required")
    private String name;

    @NotBlank (message = "Email required")
    @Email String email;

    @NotBlank (message = "Age should be written and be over 18")
    @Min(18)
    private int age;

    @NotBlank (message = "Address required")
    private String address;

    public Customer() {}

    //constructorss
    public Customer(String name, String email, int age, String address) {
        this.name = name;
        this.email = email;
        this.age = age;
        this.address = address;
    }

    //getters and setters of customer

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
