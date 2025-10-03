package com.example.bank.dto;

import lombok.Data;

@Data
public class CreateAccountRequest {
    private String accountType;
    private Long customerId; // existing logged-in customer id

    // Client should not supply accountNumber; server will always generate
    private String accountNumber; // ignored if provided

    // Customer details used to seed snapshot fields for this account (and optionally enrich missing customer profile fields)
    private String firstName;
    private String lastName;
    private String email; // optional; kept in snapshot
    private String phone;
    private String address;
    private String dateOfBirth; // ISO yyyy-MM-dd
    private String gender;
}
