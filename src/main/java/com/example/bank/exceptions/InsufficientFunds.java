package com.example.bank.exceptions;

public class InsufficientFunds extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final double attemptedAmount;
    private final double currentBalance;

    public InsufficientFunds(double attemptedAmount, double currentBalance) {
        super("Insufficient funds: attempted=" + attemptedAmount + ", balance=" + currentBalance);
        this.attemptedAmount = attemptedAmount;
        this.currentBalance = currentBalance;
    }

    public double getAttemptedAmount() { return attemptedAmount; }
    public double getCurrentBalance() { return currentBalance; }
}
