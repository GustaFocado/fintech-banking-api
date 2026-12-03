package com.fintech.banking.model.entities;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

public final class Account {

    private final UUID id = UUID.randomUUID();
    private BigDecimal balance;
    private final Client holder;
    private final int number;

    public Account(BigDecimal balance, Client holder, int number) {
        BigDecimal initialBalance = normalizeMoney(balance);
        if (initialBalance.signum() < 0) {
            throw new IllegalArgumentException("The balance cannot be negative.");
        }
        if (holder == null) {
            throw new IllegalArgumentException("The account holder cannot be null.");
        }
        validateNumber(number);

        this.balance = initialBalance;
        this.holder = holder;
        this.number = number;
    }

    public UUID getId() {
        return id;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public Client getHolder() {
        return holder;
    }

    public int getNumber() {
        return number;
    }

    public void deposit(BigDecimal amount) {
        balance = balance.add(positiveAmount(amount, "deposit"));
    }

    public void withdraw(BigDecimal amount) {
        BigDecimal withdrawal = positiveAmount(amount, "withdrawal");

        if (withdrawal.compareTo(balance) > 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        balance = balance.subtract(withdrawal);
    }

    public void transfer(Account destination, BigDecimal amount) {
        if (destination == null) {
            throw new IllegalArgumentException("The destination account cannot be null.");
        }

        if (destination.number == number) {
            throw new IllegalArgumentException("The destination account must be different from the source account.");
        }

        BigDecimal transferAmount = positiveAmount(amount, "transfer");
        BigDecimal destinationBalance = destination.balance.add(transferAmount);
        withdraw(transferAmount);
        destination.balance = destinationBalance;
    }

    private static BigDecimal normalizeMoney(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("The amount cannot be null.");
        }
        try {
            return amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("The amount cannot contain fractions of a cent.", exception);
        }
    }

    private static BigDecimal positiveAmount(BigDecimal amount, String operation) {
        BigDecimal normalized = normalizeMoney(amount);
        if (normalized.signum() <= 0) {
            throw new IllegalArgumentException("The " + operation + " amount must be positive.");
        }
        return normalized;
    }

    private static void validateNumber(int number) {
        if (number <= 0) {
            throw new IllegalArgumentException("The account number must be positive.");
        }
    }
}
