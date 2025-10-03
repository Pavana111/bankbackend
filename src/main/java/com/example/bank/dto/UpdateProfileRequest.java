package com.example.bank.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String name; // optional legacy
    private String firstName;
    private String lastName;
    private String phone;
    private Integer age; // changed from primitive int to Integer to allow null
    private String address;
    private String dateOfBirth;
    private String gender;
    private String profileImageBase64; // optional new avatar image
    private String newPassword; // optional password change
}
