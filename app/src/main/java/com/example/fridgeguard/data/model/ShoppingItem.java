
package com.example.fridgeguard.data.model;

public class ShoppingItem {

    private String itemId;
    private String familyId;
    private String name;
    private double quantity;
    private String unit;
    private String storageType;
    private boolean purchased;
    private String createdBy;
    private long createdAt;
    private long purchasedAt;

    public ShoppingItem() {
    }

    public ShoppingItem(String itemId, String familyId,
                        String name, double quantity,
                        String unit, String storageType,
                        boolean purchased, String createdBy,
                        long createdAt, long purchasedAt) {
        this.itemId = itemId;
        this.familyId = familyId;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.storageType = storageType;
        this.purchased = purchased;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.purchasedAt = purchasedAt;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getFamilyId() {
        return familyId;
    }

    public void setFamilyId(String familyId) {
        this.familyId = familyId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public String getStorageType() {
        return storageType;
    }

    public void setStorageType(String storageType) {
        this.storageType = storageType;
    }

    public boolean isPurchased() {
        return purchased;
    }

    public void setPurchased(boolean purchased) {
        this.purchased = purchased;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getPurchasedAt() {
        return purchasedAt;
    }

    public void setPurchasedAt(long purchasedAt) {
        this.purchasedAt = purchasedAt;
    }
}
