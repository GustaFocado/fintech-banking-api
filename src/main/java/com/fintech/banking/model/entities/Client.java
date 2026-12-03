package com.fintech.banking.model.entities;

import java.util.UUID;
import java.util.regex.Pattern;

public final class Client {

    private static final Pattern CPF_FORMAT =
            Pattern.compile("(?:[0-9]{11}|[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2})");
    private static final Pattern EMAIL_FORMAT = Pattern.compile("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+");

    private final UUID id = UUID.randomUUID();
    private final String name;
    private final String cpf;
    private final String email;

    public Client(String name, String cpf, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("The client name cannot be null or empty.");
        }
        this.name = name.strip();
        this.cpf = normalizeCpf(cpf);
        this.email = normalizeEmail(email);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCpf() {
        return cpf;
    }

    public String getEmail() {
        return email;
    }

    private static String normalizeCpf(String cpf) {
        if (cpf == null || !CPF_FORMAT.matcher(cpf.strip()).matches()) {
            throw new IllegalArgumentException("The CPF must contain 11 digits, with or without formatting.");
        }

        String digits = cpf.strip().replace(".", "").replace("-", "");
        if (digits.equals(String.valueOf(digits.charAt(0)).repeat(11))
                || cpfCheckDigit(digits, 9) != digits.charAt(9) - '0'
                || cpfCheckDigit(digits, 10) != digits.charAt(10) - '0') {
            throw new IllegalArgumentException("The CPF is invalid.");
        }
        return digits;
    }

    private static int cpfCheckDigit(String digits, int length) {
        int sum = 0;
        for (int index = 0; index < length; index++) {
            int digit = digits.charAt(index) - '0';
            sum += digit * (length + 1 - index);
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }

    private static String normalizeEmail(String email) {
        if (email == null || !EMAIL_FORMAT.matcher(email.strip()).matches()) {
            throw new IllegalArgumentException("The email format is invalid.");
        }
        return email.strip();
    }
}
