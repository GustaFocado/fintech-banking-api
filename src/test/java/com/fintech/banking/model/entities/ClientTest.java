package com.fintech.banking.model.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClientTest {

    @Test
    void shouldGenerateAnIdAndNormalizeClientData() {
        Client client = new Client("  Ana D'Ávila-Souza  ", " 012.345.678-90 ", " Ana@example.com ");
        Client anotherClient = new Client("Bruno", "52998224725", "bruno@example.com");

        assertNotNull(client.getId());
        assertNotEquals(client.getId(), anotherClient.getId());
        assertEquals("Ana D'Ávila-Souza", client.getName());
        assertEquals("01234567890", client.getCpf());
        assertEquals("52998224725", anotherClient.getCpf());
        assertEquals("Ana@example.com", client.getEmail());
    }

    @Test
    void shouldRejectMissingNames() {
        assertThrows(IllegalArgumentException.class, () -> new Client(null, "52998224725", "ana@example.com"));
        assertThrows(IllegalArgumentException.class, () -> new Client(" \t", "52998224725", "ana@example.com"));
    }

    @Test
    void shouldRejectInvalidCpfs() {
        assertThrows(IllegalArgumentException.class, () -> new Client("Ana", null, "ana@example.com"));
        for (String cpf : new String[]{"", "5299822472", "529.982.24725", "52998224735", "52998224726",
                "11111111111"}) {
            assertThrows(IllegalArgumentException.class, () -> new Client("Ana", cpf, "ana@example.com"), cpf);
        }
    }

    @Test
    void shouldRejectInvalidEmails() {
        assertThrows(IllegalArgumentException.class, () -> new Client("Ana", "52998224725", null));
        for (String email : new String[]{" ", "ana", "@example.com", "ana@@example.com", "ana@example",
                "ana silva@example.com", "ana@example..com"}) {
            assertThrows(IllegalArgumentException.class, () -> new Client("Ana", "52998224725", email), email);
        }
    }
}
