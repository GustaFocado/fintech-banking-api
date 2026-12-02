package application.teste;

import application.model.entities.Account;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AccountTest {
    @Test
    void shouldDepositSuccessfully() {
        Account account = new Account(new BigDecimal("1000"), "Teste", 123);

        account.deposit(new BigDecimal("200"));

        assertEquals(new BigDecimal("1200.00"), account.getBalance());
    }

    @Test
    void shouldRejectInvalidDepositsWithoutChangingBalance() {
        Account account = new Account(BigDecimal.ZERO, "Teste", 123);

        assertThrows(IllegalArgumentException.class, () -> account.deposit(new BigDecimal("-100")));
        assertThrows(IllegalArgumentException.class, () -> account.deposit(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> account.deposit(new BigDecimal("0.001")));
        assertThrows(IllegalArgumentException.class, () -> account.deposit(null));
        assertEquals(new BigDecimal("0.00"), account.getBalance());
    }

    @Test
    void shouldRejectInvalidInitialBalances() {
        assertThrows(IllegalArgumentException.class, () -> new Account(new BigDecimal("-500"), "Teste", 123));
        assertThrows(IllegalArgumentException.class, () -> new Account(new BigDecimal("1.001"), "Teste", 123));
        assertThrows(IllegalArgumentException.class, () -> new Account(null, "Teste", 123));
    }

    @Test
    void shouldRejectInvalidWithdrawalsWithoutChangingBalance() {
        Account account = new Account(new BigDecimal("1000"), "Teste", 123);

        assertThrows(IllegalArgumentException.class, () -> account.withdraw(new BigDecimal("-1")));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(new BigDecimal("0.001")));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(null));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(new BigDecimal("1000.01")));
        assertEquals(new BigDecimal("1000.00"), account.getBalance());
    }

    @Test
    void shouldRejectInvalidHolderNames() {
        assertThrows(IllegalArgumentException.class, () -> new Account(BigDecimal.ZERO, "", 123));
        assertThrows(IllegalArgumentException.class, () -> new Account(BigDecimal.ZERO, " \t", 123));
        assertThrows(IllegalArgumentException.class, () -> new Account(BigDecimal.ZERO, null, 123));
    }

    @Test
    void shouldRejectNonPositiveAccountNumbers() {
        assertThrows(IllegalArgumentException.class, () -> new Account(BigDecimal.ZERO, "Teste", 0));
        assertThrows(IllegalArgumentException.class, () -> new Account(BigDecimal.ZERO, "Teste", -1));
    }

    @Test
    void shouldNormalizeHolderNameAndKeepAccountIdentity() {
        Account account = new Account(BigDecimal.ZERO, " Teste ", 123);
        UUID id = account.getId();

        assertNotNull(id);
        assertEquals("Teste", account.getHolderName());

        account.setHolderName(" Novo Nome ");
        assertThrows(IllegalArgumentException.class, () -> account.setHolderName(" "));

        assertEquals("Novo Nome", account.getHolderName());
        assertEquals(id, account.getId());
        assertEquals(123, account.getNumber());
        assertNotEquals(id, new Account(BigDecimal.ZERO, "Outra Conta", 124).getId());
    }

    @Test
    void shouldCalculateExactCentsAndAllowWithdrawingTheEntireBalance() {
        Account account = new Account(new BigDecimal("0.100"), "Teste", 123);
        assertEquals(new BigDecimal("0.10"), account.getBalance());

        account.deposit(new BigDecimal("0.20"));
        assertEquals(new BigDecimal("0.30"), account.getBalance());

        account.withdraw(new BigDecimal("0.30"));
        assertEquals(new BigDecimal("0.00"), account.getBalance());
    }

    @Test
    void shouldDebitSourceAndCreditDestinationOnTransfer() {
        Account source = new Account(new BigDecimal("1.00"), "Origem", 123);
        Account destination = new Account(new BigDecimal("2.00"), "Destino", 124);

        source.transfer(destination, new BigDecimal("0.10"));

        assertEquals(new BigDecimal("0.90"), source.getBalance());
        assertEquals(new BigDecimal("2.10"), destination.getBalance());
    }

    @Test
    void shouldRejectInvalidTransfersWithoutChangingEitherBalance() {
        Account source = new Account(new BigDecimal("1.00"), "Origem", 123);
        Account destination = new Account(new BigDecimal("2.00"), "Destino", 124);
        Account sameNumber = new Account(BigDecimal.ZERO, "Mesmo Numero", 123);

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
