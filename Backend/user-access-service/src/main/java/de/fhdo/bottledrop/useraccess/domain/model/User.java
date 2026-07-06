package de.fhdo.bottledrop.useraccess.domain.model;

import de.fhdo.bottledrop.useraccess.domain.model.valueobject.Credential;
import de.fhdo.bottledrop.useraccess.domain.model.valueobject.Email;
import de.fhdo.bottledrop.useraccess.domain.model.valueobject.UserId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    private String id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column
    private String phone;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus accountStatus;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected User() {
        // Required by JPA
    }

    public User(UserId userId, String fullName, Email email, Credential credential, Role role) {
        this(userId, fullName, email, null, credential, role);
    }

    public User(UserId userId, String fullName, Email email, String phone, Credential credential, Role role) {
        if (userId == null) {
            throw new IllegalArgumentException("UserId must not be null.");
        }

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name must not be empty.");
        }

        if (email == null) {
            throw new IllegalArgumentException("Email must not be null.");
        }

        if (credential == null) {
            throw new IllegalArgumentException("Credential must not be null.");
        }

        if (role == null) {
            throw new IllegalArgumentException("Role must not be null.");
        }

        this.id = userId.value();
        this.fullName = fullName.trim();
        this.email = email.value();
        this.phone = normalizePhone(phone);
        this.passwordHash = credential.passwordHash();
        this.role = role;
        this.accountStatus = AccountStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
    }

    private String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }

        String normalizedPhone = phone.trim();

        if (!normalizedPhone.matches("\\d{1,10}")) {
            throw new IllegalArgumentException("Phone number must contain only digits and must be less than 11 digits.");
        }

        return normalizedPhone;
    }

    public UserId getUserId() {
        return UserId.of(id);
    }

    public String getFullName() {
        return fullName;
    }

    public Email getEmail() {
        return Email.of(email);
    }

    public String getPhone() {
        return phone;
    }

    public Credential getCredential() {
        return new Credential(passwordHash);
    }

    public Role getRole() {
        return role;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean hasRole(Role requiredRole) {
        return this.role == requiredRole;
    }

    public boolean isActive() {
        return this.accountStatus == AccountStatus.ACTIVE;
    }

    public void changeRole(Role newRole) {
        if (newRole == null) {
            throw new IllegalArgumentException("Role must not be null.");
        }

        this.role = newRole;
    }

    public void activate() {
        this.accountStatus = AccountStatus.ACTIVE;
    }

    public void deactivate() {
        this.accountStatus = AccountStatus.INACTIVE;
    }

    public void block() {
        this.accountStatus = AccountStatus.BLOCKED;
    }

    public boolean passwordMatches(String rawPassword) {
        return getCredential().matches(rawPassword);
    }
}