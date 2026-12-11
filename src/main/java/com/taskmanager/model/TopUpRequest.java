package com.taskmanager.model;

import java.time.LocalDateTime;

public class TopUpRequest {

    private int id;
    private int userId;
    private String username;
    private long amount;
    private String note;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime processedAt;

    public String getAmountText() { return Fmt.money(amount); }
    public String getCreatedAtText() { return Fmt.dateTime(createdAt); }
    public String getProcessedAtText() { return Fmt.dateTime(processedAt); }

    public String getStatusLabel() {
        switch (status == null ? "" : status) {
            case "APPROVED": return "Đã duyệt";
            case "REJECTED": return "Từ chối";
            default: return "Chờ duyệt";
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getProcessedAt() { return processedAt; }
    public void setProcessedAt(LocalDateTime processedAt) { this.processedAt = processedAt; }
}
