
package com.example.fridgeguard.data.model;

public class Family {

    private String familyId;
    private String familyName;
    private String createdBy;
    private long createdAt;

    public Family() {
    }

    public Family(String familyId, String familyName,
                  String createdBy, long createdAt) {
        this.familyId = familyId;
        this.familyName = familyName;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public String getFamilyId() {
        return familyId;
    }

    public void setFamilyId(String familyId) {
        this.familyId = familyId;
    }

    public String getFamilyName() {
        return familyName;
    }

    public void setFamilyName(String familyName) {
        this.familyName = familyName;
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
}
