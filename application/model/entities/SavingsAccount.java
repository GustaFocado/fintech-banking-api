package application.model.entities;

import java.math.BigDecimal;

public class SavingsAccount extends Account {

    private BigDecimal interestRate;

    public SavingsAccount(BigDecimal balance, String holderName, int number, BigDecimal interestRate) {
        super(balance, holderName, number);
        this.interestRate = interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void applyInterest() {
        if (interestRate == null || interestRate.signum() < 0) {
            throw new IllegalStateException("The interest rate must be non-null and non-negative.");
        }

        if (interestRate.signum() > 0) {
            loan(getBalance().multiply(interestRate));
        }
    }
}