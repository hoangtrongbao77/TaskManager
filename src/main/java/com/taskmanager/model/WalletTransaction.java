package com.taskmanager.model;

import java.time.LocalDateTime;

public class WalletTransaction {

    private int id;
    private int userId;
    private long amount;
    private String type;
    private long balanceAfter;
    private String description;
    private LocalDateTime createdAt;

    public String getAmountText() { return (amount > 0 ? "+" : "") + Fmt.money(amount); }
    public String getBalanceAfterText() { return Fmt.money(balanceAfter); }
    public String getCreatedAtText() { return Fmt.dateTime(createdAt); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public long getBalanceAfter() { return balanceAfter; }
    public void setBalanceAfter(long balanceAfter) { this.balanceAfter = balanceAfter; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
