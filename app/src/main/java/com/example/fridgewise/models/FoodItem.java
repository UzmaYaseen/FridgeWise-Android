package com.example.fridgewise.models;

public class FoodItem {
    private String itemId;
    private String name;
    private String category;
    private String quantity;
    private long expiryTimestamp;

    public FoodItem() { }

    public FoodItem(String itemId, String name, String category, String quantity, long expiryTimestamp) {
        this.itemId = itemId;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.expiryTimestamp = expiryTimestamp;
    }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getQuantity() { return quantity; }
    public void setQuantity(String quantity) { this.quantity = quantity; }

    public long getExpiryTimestamp() { return expiryTimestamp; }
    public void setExpiryTimestamp(long expiryTimestamp) { this.expiryTimestamp = expiryTimestamp; }
}