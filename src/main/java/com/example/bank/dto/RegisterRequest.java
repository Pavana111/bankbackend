package com.example.bank.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String name; // legacy
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private int age;
    private String address;
    private String dateOfBirth; // ISO yyyy-MM-dd
    private String gender;
    private String password;
}
