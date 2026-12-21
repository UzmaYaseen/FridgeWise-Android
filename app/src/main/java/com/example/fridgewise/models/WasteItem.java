package com.example.fridgewise.models;

public class WasteItem {
    private String id;
    private String name;
    private String quantity;
    private String wastedDate;

    public WasteItem() { }

    public WasteItem(String id, String name, String quantity, String wastedDate) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.wastedDate = wastedDate;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getQuantity() { return quantity; }
    public String getWastedDate() { return wastedDate; }
}