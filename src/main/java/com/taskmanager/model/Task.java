package com.taskmanager.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Task {

    private int id;
    private int userId;
    private Integer categoryId;
    private String categoryName;
    private String categoryColor;
    private String title;
    private String description;
    private String priority;
    private String status;
    private LocalDate dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public boolean isOverdue() {
        return dueDate != null && !"DONE".equals(status) && dueDate.isBefore(LocalDate.now());
    }

    public String getDueDateText() { return Fmt.date(dueDate); }

    /** yyyy-MM-dd cho input type=date */
    public String getDueDateIso() { return dueDate == null ? "" : dueDate.toString(); }

    public String getPriorityLabel() {
        switch (priority == null ? "" : priority) {
            case "HIGH": return "Cao";
            case "LOW": return "Thấp";
            default: return "Trung bình";
        }
    }

    public String getStatusLabel() {
        switch (status == null ? "" : status) {
            case "IN_PROGRESS": return "Đang làm";
            case "DONE": return "Hoàn thành";
            default: return "Cần làm";
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getCategoryColor() { return categoryColor; }
    public void setCategoryColor(String categoryColor) { this.categoryColor = categoryColor; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
