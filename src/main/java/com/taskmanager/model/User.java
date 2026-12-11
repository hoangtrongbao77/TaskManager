package com.taskmanager.model;

import java.time.LocalDateTime;

public class User {

    private int id;
    private String username;
    private String passwordHash;
    private String salt;
    private String fullName;
    private String email;
    private String role;
    private long balance;
    private LocalDateTime premiumUntil;
    private LocalDateTime createdAt;

    public boolean isPremium() {
        return isAdmin() || (premiumUntil != null && premiumUntil.isAfter(LocalDateTime.now()));
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public long getBalance() { return balance; }
    public void setBalance(long balance) { this.balance = balance; }
    public LocalDateTime getPremiumUntil() { return premiumUntil; }
    public void setPremiumUntil(LocalDateTime premiumUntil) { this.premiumUntil = premiumUntil; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getBalanceText() {
        return Fmt.money(balance);
    }

    /** Dùng trong JSP: ${user.premiumUntilText} */
    public String getPremiumUntilText() {
        return Fmt.dateTime(premiumUntil);
    }
}