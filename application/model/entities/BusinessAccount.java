package application.model.entities;

import java.math.BigDecimal;

public class BusinessAccount extends Account {

    private BigDecimal transactionFee;
    private BigDecimal creditLimit;

    public BusinessAccount(BigDecimal balance, String holderName, int number, BigDecimal transactionFee, BigDecimal creditLimit) {
        super(balance, holderName, number);
        this.transactionFee = normalizeMoney(transactionFee);
        this.creditLimit = normalizeMoney(creditLimit);
    }

    public BigDecimal getTransactionFee() {
        return transactionFee;
    }

    public void setTransactionFee(BigDecimal transactionFee) {
        this.transactionFee = normalizeMoney(transactionFee);
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = normalizeMoney(creditLimit);
    }

    public void applyTransactionFee() {
        if (transactionFee.signum() < 0) {
            throw new IllegalStateException("The transaction fee cannot be negative.");
        }

        if (transactionFee.signum() > 0) {
            withdraw(transactionFee);
        }
    }

    @Override
    public void loan(BigDecimal amount) {
        BigDecimal loanAmount = normalizeMoney(amount);
        if (loanAmount.compareTo(creditLimit) > 0) {
            throw new IllegalArgumentException("The loan amount exceeds the credit limit.");
        }

        super.loan(loanAmount);
    }
}
