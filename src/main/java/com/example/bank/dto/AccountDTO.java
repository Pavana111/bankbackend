package com.example.bank.dto;

import lombok.Data;

@Data
public class AccountDTO {
    private Long accountId;
    private String accountNumber; // new 6-digit number
    private String accountType; // "SAVINGS" or "CURRENT"
    private double balance;
    private Long customerId;
    // Snapshot customer details (mirrors Account entity for per-account editing)
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private String dateOfBirth; // ISO yyyy-MM-dd
    private String gender;
}