
package com.example.fridgeguard.data.model;

public class HistoryItem {

    private String historyId;
    private String familyId;
    private String foodId;
    private String foodName;
    private String storageType;
    private double quantity;
    private String unit;
    private String imageUrl;
    private String actionType;
    private String performedBy;
    private long performedAt;

    public HistoryItem() {
    }

    public HistoryItem(String historyId, String familyId,
                       String foodId, String foodName,
                       String storageType, double quantity,
                       String unit, String imageUrl,
                       String actionType, String performedBy,
                       long performedAt) {
        this.historyId = historyId;
        this.familyId = familyId;
        this.foodId = foodId;
        this.foodName = foodName;
        this.storageType = storageType;
        this.quantity = quantity;
        this.unit = unit;
        this.imageUrl = imageUrl;
        this.actionType = actionType;
        this.performedBy = performedBy;
        this.performedAt = performedAt;
    }

    public String getHistoryId() {
        return historyId;
    }

    public void setHistoryId(String historyId) {
        this.historyId = historyId;
    }

    public String getFamilyId() {
        return familyId;
    }

    public void setFamilyId(String familyId) {
        this.familyId = familyId;
    }

    public String getFoodId() {
        return foodId;
    }

    public void setFoodId(String foodId) {
        this.foodId = foodId;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getStorageType() {
        return storageType;
    }

    public void setStorageType(String storageType) {
        this.storageType = storageType;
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public long getPerformedAt() {
        return performedAt;
    }

    public void setPerformedAt(long performedAt) {
        this.performedAt = performedAt;
    }
}
