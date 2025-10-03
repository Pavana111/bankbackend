package com.example.bank.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class TransactionDTO {
    private Long transactionId;
    private Long accountId;
    private String type; // DEPOSIT, WITHDRAW, TRANSFER
    private double amount;
    private LocalDateTime transactionDate;
    private String description;
}
