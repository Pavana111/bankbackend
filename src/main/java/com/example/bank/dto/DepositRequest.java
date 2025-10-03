package com.example.bank.dto;

import lombok.Data;

@Data
public class DepositRequest {
    private Long accountId;
    private double amount;
}
