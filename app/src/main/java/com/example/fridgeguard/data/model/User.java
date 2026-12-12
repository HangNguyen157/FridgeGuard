
package com.example.fridgeguard.data.model;

public class User {

    private String uid;
    private String fullName;
    private String email;
    private String familyId;
    private String avatarUrl;
    private long createdAt;

    public User() {
    }

    public User(String uid, String fullName, String email,
                String familyId, String avatarUrl, long createdAt) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.familyId = familyId;
        this.avatarUrl = avatarUrl;
        this.createdAt = createdAt;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFamilyId() {
        return familyId;
    }

    public void setFamilyId(String familyId) {
        this.familyId = familyId;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
