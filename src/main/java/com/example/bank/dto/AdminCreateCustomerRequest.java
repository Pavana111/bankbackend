package com.example.bank.dto;

import lombok.Data;

/**
 * Admin-initiated creation of a customer (with optional initial account).
 * Only the minimal fields agreed upon are included.
 */
@Data
public class AdminCreateCustomerRequest {
    private String firstName;      // required 2-40 letters
    private String lastName;       // required 2-40 letters
    private String email;          // required unique
    private String password;       // required (temporary)
    private String phone;          // optional
    private String gender;         // optional (M/F/Other/NA)
    private String dateOfBirth;    // optional ISO yyyy-MM-dd
    private String address;        // optional
    private String accountType;    // required for initial account (SAVINGS/CURRENT/FIXED etc.)
}
