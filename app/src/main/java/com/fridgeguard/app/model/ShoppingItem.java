package com.fridgeguard.app.model;

public class ShoppingItem {

    private long id;
    private long userId;
    private String ingredientId;
    private String name;
    private String category;
    private double quantity;
    private String unit;

    public ShoppingItem() {
    }

    public ShoppingItem(long id, long userId,
                        String ingredientId,
                        String name, String category,
                        double quantity, String unit) {

        this.id = id;
        this.userId = userId;
        this.ingredientId = ingredientId;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.unit = unit;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(String ingredientId) {
        this.ingredientId = ingredientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }
}
