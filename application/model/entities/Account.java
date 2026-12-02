package application.model.entities;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

public class Account {

    private final UUID id = UUID.randomUUID();
    private BigDecimal balance;
    private String holderName;
    private final int number;

    public Account(BigDecimal balance, String holderName, int number) {
        BigDecimal initialBalance = normalizeMoney(balance);
        if (initialBalance.signum() < 0) {
            throw new IllegalArgumentException("The balance cannot be negative.");
        }
        validateHolderName(holderName);
        validateNumber(number);

        this.balance = initialBalance;
        this.holderName = holderName.strip();
        this.number = number;
    }

    public UUID getId() {
        return id;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        validateHolderName(holderName);
        this.holderName = holderName.strip();
    }

    public int getNumber() {
        return number;
    }

    public final void deposit(BigDecimal amount) {
        balance = balance.add(positiveAmount(amount, "deposit"));
    }

    public final void withdraw(BigDecimal amount) {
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

    public void loan(BigDecimal amount) {
        deposit(positiveAmount(amount, "loan"));
    }

    static BigDecimal normalizeMoney(BigDecimal amount) {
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

    private void validateHolderName(String holderName) {
        if (holderName == null || holderName.isBlank()) {
            throw new IllegalArgumentException("The holder name cannot be null or empty.");
        }
    }

    private void validateNumber(int number) {
        if (number <= 0) {
            throw new IllegalArgumentException("The account number must be positive.");
        }
    }
}
