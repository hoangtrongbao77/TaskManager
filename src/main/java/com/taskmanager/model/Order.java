package com.taskmanager.model;

import java.time.LocalDateTime;

public class Order {

    private int id;
    private int userId;
    private String username;
    private String packageName;
    private long price;
    private int durationDays;
    private LocalDateTime premiumFrom;
    private LocalDateTime premiumUntil;
    private LocalDateTime createdAt;

    public String getPriceText() { return Fmt.money(price); }
    public String getCreatedAtText() { return Fmt.dateTime(createdAt); }
    public String getPremiumFromText() { return Fmt.dateTime(premiumFrom); }
    public String getPremiumUntilText() { return Fmt.dateTime(premiumUntil); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
    public long getPrice() { return price; }
    public void setPrice(long price) { this.price = price; }
    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) { this.durationDays = durationDays; }
    public LocalDateTime getPremiumFrom() { return premiumFrom; }
    public void setPremiumFrom(LocalDateTime premiumFrom) { this.premiumFrom = premiumFrom; }
    public LocalDateTime getPremiumUntil() { return premiumUntil; }
    public void setPremiumUntil(LocalDateTime premiumUntil) { this.premiumUntil = premiumUntil; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
