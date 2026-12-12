
package com.example.fridgeguard.data.repository;

import com.example.fridgeguard.data.model.User;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

public class UserRepository {

    // Tao ho so nguoi dung
    public Task<Void> createUser(User user) {
        return FirebaseManager
                .user(user.getUid())
                .set(user);
    }

    // Lay thong tin nguoi dung
    public Task<DocumentSnapshot> getUser(String uid) {
        return FirebaseManager
                .user(uid)
                .get();
    }

    // Lay ho so tai khoan hien tai
    public Task<DocumentSnapshot> getCurrentUser() {

        String uid = FirebaseManager.getCurrentUid();

        if (uid == null) {
            return com.google.android.gms.tasks.Tasks
                    .forException(
                            new IllegalStateException(
                                    "User is not logged in"));
        }

        return getUser(uid);
    }

    // Cap nhat thong tin ca nhan
    public Task<Void> updateProfile(
            String uid,
            String fullName,
            String avatarUrl) {

        Map<String, Object> updates = new HashMap<>();

        updates.put("fullName", fullName);
        updates.put("avatarUrl", avatarUrl);

        return FirebaseManager
                .user(uid)
                .update(updates);
    }
}
