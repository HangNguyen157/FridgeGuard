package com.fridgeguard.app.model;

public class Product {

    // Nhom bao quan
    public static final String COOL = "COOL";
    public static final String FREEZER = "FREEZER";
    public static final String MEDICINE = "MEDICINE";
    public static final String DRY = "DRY";

    // Trang thai thuc pham
    public static final String ACTIVE = "ACTIVE";
    public static final String CONSUMED = "CONSUMED";
    public static final String DISCARDED = "DISCARDED";

    private long id;
    private long userId;
    private String ingredientId;
    private String name;
    private String category;
    private double quantity;
    private String unit;
    private String buyDate;
    private String expireDate;
    private String imagePath;
    private String note;
    private String status = ACTIVE;
    private String endedAt;

    public Product() {
    }

    public Product(long id, long userId,
                   String ingredientId, String name,
                   String category, double quantity,
                   String unit, String buyDate,
                   String expireDate, String imagePath,
                   String note, String status,
                   String endedAt) {

        this.id = id;
        this.userId = userId;
        this.ingredientId = ingredientId;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.unit = unit;
        this.buyDate = buyDate;
        this.expireDate = expireDate;
        this.imagePath = imagePath;
        this.note = note;
        this.status = status;
        this.endedAt = endedAt;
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

    public String getBuyDate() {
        return buyDate;
    }

    public void setBuyDate(String buyDate) {
        this.buyDate = buyDate;
    }

    public String getExpireDate() {
        return expireDate;
    }

    public void setExpireDate(String expireDate) {
        this.expireDate = expireDate;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getEndedAt() {
        return endedAt;
    }

    public void setEndedAt(String endedAt) {
        this.endedAt = endedAt;
    }
}
