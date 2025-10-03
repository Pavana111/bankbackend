package com.example.bank.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private Long customerId;
    private String email;
    private String message;
}
