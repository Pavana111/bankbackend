package com.example.bank.dto;

import lombok.Data;

@Data
public class WithdrawRequest {
    private Long accountId;
    private double amount;
}
