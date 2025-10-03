package com.example.bank.dto;



import lombok.Data;

@Data
public class CustomerDTO {
    private Long id;
    private String name; // legacy combined
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private int age;
    private String address;
    private String dateOfBirth; // ISO string
    private String gender;
    private String profileImageBase64; // new avatar field
}

