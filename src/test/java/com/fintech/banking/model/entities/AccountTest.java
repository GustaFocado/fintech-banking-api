package com.fintech.banking.model.entities;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AccountTest {
    private final Client holder = new Client("Teste", "52998224725", "teste@example.com");
    private final Client otherHolder = new Client("Outro", "01234567890", "outro@example.com");

    @Test
    void shouldDepositSuccessfully() {
        Account account = new Account(new BigDecimal("1000"), holder, 123);

        account.deposit(new BigDecimal("200"));

        assertEquals(new BigDecimal("1200.00"), account.getBalance());
    }

    @Test
    void shouldRejectInvalidDepositsWithoutChangingBalance() {
        Account account = new Account(BigDecimal.ZERO, holder, 123);

        assertThrows(IllegalArgumentException.class, () -> account.deposit(new BigDecimal("-100")));
        assertThrows(IllegalArgumentException.class, () -> account.deposit(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> account.deposit(new BigDecimal("0.001")));
        assertThrows(IllegalArgumentException.class, () -> account.deposit(null));
        assertEquals(new BigDecimal("0.00"), account.getBalance());
    }

    @Test
    void shouldRejectInvalidInitialBalances() {
        assertThrows(IllegalArgumentException.class, () -> new Account(new BigDecimal("-500"), holder, 123));
        assertThrows(IllegalArgumentException.class, () -> new Account(new BigDecimal("1.001"), holder, 123));
        assertThrows(IllegalArgumentException.class, () -> new Account(null, holder, 123));
    }

    @Test
    void shouldRejectInvalidWithdrawalsWithoutChangingBalance() {
        Account account = new Account(new BigDecimal("1000"), holder, 123);

        assertThrows(IllegalArgumentException.class, () -> account.withdraw(new BigDecimal("-1")));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(new BigDecimal("0.001")));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(null));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(new BigDecimal("1000.01")));
        assertEquals(new BigDecimal("1000.00"), account.getBalance());
    }

    @Test
    void shouldRejectNullHolder() {
        assertThrows(IllegalArgumentException.class, () -> new Account(BigDecimal.ZERO, null, 123));
    }

    @Test
    void shouldRejectNonPositiveAccountNumbers() {
        assertThrows(IllegalArgumentException.class, () -> new Account(BigDecimal.ZERO, holder, 0));
        assertThrows(IllegalArgumentException.class, () -> new Account(BigDecimal.ZERO, holder, -1));
    }

    @Test
    void shouldKeepHolderAndAccountIdentity() {
        Account account = new Account(BigDecimal.ZERO, holder, 123);
        UUID id = account.getId();

        assertNotNull(id);
        assertSame(holder, account.getHolder());
        assertEquals(123, account.getNumber());
        assertNotEquals(id, new Account(BigDecimal.ZERO, holder, 124).getId());
    }

    @Test
    void shouldTransferBetweenAccountsWithTheSameHolder() {
        Account source = new Account(new BigDecimal("1.00"), holder, 123);
        Account destination = new Account(BigDecimal.ZERO, holder, 124);

        source.transfer(destination, new BigDecimal("0.25"));

        assertSame(holder, source.getHolder());
        assertSame(holder, destination.getHolder());
        assertEquals(new BigDecimal("0.75"), source.getBalance());
        assertEquals(new BigDecimal("0.25"), destination.getBalance());
    }

    @Test
    void shouldCalculateExactCentsAndAllowWithdrawingTheEntireBalance() {
        Account account = new Account(new BigDecimal("0.100"), holder, 123);
        assertEquals(new BigDecimal("0.10"), account.getBalance());

        account.deposit(new BigDecimal("0.20"));
        assertEquals(new BigDecimal("0.30"), account.getBalance());

        account.withdraw(new BigDecimal("0.30"));
        assertEquals(new BigDecimal("0.00"), account.getBalance());
    }

    @Test
    void shouldDebitSourceAndCreditDestinationOnTransfer() {
        Account source = new Account(new BigDecimal("1.00"), holder, 123);
        Account destination = new Account(new BigDecimal("2.00"), otherHolder, 124);

        source.transfer(destination, new BigDecimal("0.10"));

        assertEquals(new BigDecimal("0.90"), source.getBalance());
        assertEquals(new BigDecimal("2.10"), destination.getBalance());
    }

    @Test
    void shouldRejectInvalidTransfersWithoutChangingEitherBalance() {
        Account source = new Account(new BigDecimal("1.00"), holder, 123);
        Account destination = new Account(new BigDecimal("2.00"), otherHolder, 124);
        Account sameNumber = new Account(BigDecimal.ZERO, holder, 123);

        assertThrows(IllegalArgumentException.class, () -> source.transfer(source, BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class, () -> source.transfer(sameNumber, BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class, () -> source.transfer(null, BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class, () -> source.transfer(destination, null));
        assertThrows(IllegalArgumentException.class, () -> source.transfer(destination, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> source.transfer(destination, new BigDecimal("-0.01")));
        assertThrows(IllegalArgumentException.class, () -> source.transfer(destination, new BigDecimal("0.001")));
        assertThrows(IllegalArgumentException.class, () -> source.transfer(destination, new BigDecimal("1.01")));

        assertEquals(new BigDecimal("1.00"), source.getBalance());
        assertEquals(new BigDecimal("2.00"), destination.getBalance());
        assertEquals(new BigDecimal("0.00"), sameNumber.getBalance());
    }

}
