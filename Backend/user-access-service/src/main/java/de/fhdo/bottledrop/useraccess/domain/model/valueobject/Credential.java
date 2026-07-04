package de.fhdo.bottledrop.useraccess.domain.model.valueobject;
public record Credential(String passwordHash) {

    public Credential {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash must not be empty.");
        }
    }

    public static Credential fromRawPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password must not be empty.");
        }

        return new Credential("mock-hash-" + rawPassword);
    }

    public boolean matches(String rawPassword) {
        return this.passwordHash.equals("mock-hash-" + rawPassword);
    }
}