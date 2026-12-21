package com.example.fridgewise.models;

public class ShoppingItem {
    private String id;
    private String name;
    private boolean isBought;

    public ShoppingItem() { }

    public ShoppingItem(String id, String name, boolean isBought) {
        this.id = id;
        this.name = name;
        this.isBought = isBought;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isBought() { return isBought; }
    public void setBought(boolean bought) { isBought = bought; }
}