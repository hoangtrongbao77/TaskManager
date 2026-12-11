package com.taskmanager.model;

/** "Product" của hệ thống: các gói Premium được bán. */
public class PremiumPackage {

    private int id;
    private String name;
    private String description;
    private long price;
    private int durationDays;
    private boolean active;

    public String getPriceText() { return Fmt.money(price); }

    /** Giá quy đổi theo tháng (30 ngày) để so sánh các gói */
    public String getMonthlyPriceText() {
        return durationDays <= 0 ? "" : Fmt.money(price * 30 / durationDays);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public long getPrice() { return price; }
    public void setPrice(long price) { this.price = price; }
    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) { this.durationDays = durationDays; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
