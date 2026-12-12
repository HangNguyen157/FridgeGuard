
package com.example.fridgeguard.data.model;

public class FamilyMember {

    private String uid;
    private String fullName;
    private String avatarUrl;
    private long joinedAt;

    public FamilyMember() {
    }

    public FamilyMember(String uid, String fullName,
                        String avatarUrl, long joinedAt) {
        this.uid = uid;
        this.fullName = fullName;
        this.avatarUrl = avatarUrl;
        this.joinedAt = joinedAt;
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

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public long getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(long joinedAt) {
        this.joinedAt = joinedAt;
    }
}
