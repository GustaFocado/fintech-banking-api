package application.model.entities;

public class Account {

    private double balance;
    private String holderName;
    private final int number;

    public Account(double balance, String holderName, int number) {
        validateBalance(balance);
        validateHolderName(holderName);
        validateNumber(number);

        this.balance = balance;
        this.holderName = holderName;
        this.number = number;
    }

    public double getBalance() {
        return balance;
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        validateHolderName(holderName);
        this.holderName = holderName;
    }


    public int getNumber() {
        return number;
    }


    public void withdraw(double amount) {
        validatePositiveAmount(amount, "withdrawal");

        if (amount > balance) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        balance -= amount;
    }

    public void transfer(Account destination, double amount) {
        if (destination == null) {
            throw new IllegalArgumentException("The destination account cannot be null.");
        }

        if (destination == this) {
            throw new IllegalArgumentException("The destination account must be different from the source account.");
        }

        validatePositiveAmount(amount, "transfer");
        destination.validateBalance(destination.balance + amount);
        withdraw(amount);
        destination.balance += amount;
    }

    public void loan(double amount) {
        validatePositiveAmount(amount, "loan");
        validateBalance(balance + amount);

        balance += amount;
    }

    private void validateBalance(double balance) {
        if (!Double.isFinite(balance) || balance < 0) {
            throw new IllegalArgumentException("The balance must be finite and cannot be negative.");
        }
    }

    private void validatePositiveAmount(double amount, String operation) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("The " + operation + " amount must be finite and positive.");
        }
    }

    private void validateHolderName(String holderName) {
        if (holderName == null || holderName.trim().isEmpty()) {
            throw new IllegalArgumentException("The holder name cannot be null or empty.");
        }
    }

    private void validateNumber(int number) {
        if (number <= 0) {
            throw new IllegalArgumentException("The account number must be positive.");
        }

    }
    
}
