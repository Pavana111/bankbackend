package com.example.bank.dto;

import lombok.Data;

@Data
public class AccountBalanceResponse {
    private String accountType;
    private double balance;
}
