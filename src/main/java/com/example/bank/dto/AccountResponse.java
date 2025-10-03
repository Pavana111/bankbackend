package com.example.bank.dto;

import lombok.Data;

@Data
public class AccountResponse {
    private Long accountId;
    private String accountNumber; // external 6-digit number
    private String accountType;
    private double balance;
    private Long customerId;
    // Snapshot customer details (per-account, editable independently)
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private String dateOfBirth; // ISO yyyy-MM-dd
    private String gender;
}
