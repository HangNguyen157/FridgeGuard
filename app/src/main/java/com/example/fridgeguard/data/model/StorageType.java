
package com.example.fridgeguard.data.model;

public enum StorageType {

    COOL("Ngăn mát"),
    FREEZER("Ngăn đông"),
    MEDICINE("Tủ thuốc"),
    DRY("Đồ khô");

    private final String displayName;

    StorageType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
