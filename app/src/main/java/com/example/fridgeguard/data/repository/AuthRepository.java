
package com.example.fridgeguard.data.repository;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AuthRepository {

    private final FirebaseAuth auth;

    public AuthRepository() {
        auth = FirebaseManager.getAuth();
    }

    // Dang ky tai khoan
    public Task<AuthResult> register(
            String email, String password) {

        return auth.createUserWithEmailAndPassword(
                email.trim(), password);
    }

    // Dang nhap
    public Task<AuthResult> login(
            String email, String password) {

        return auth.signInWithEmailAndPassword(
                email.trim(), password);
    }

    // Dang xuat
    public void logout() {
        auth.signOut();
    }

    // Quen mat khau
    public Task<Void> resetPassword(String email) {
        return auth.sendPasswordResetEmail(
                email.trim());
    }

    // Lay nguoi dung hien tai
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    // Lay UID
    public String getCurrentUid() {
        FirebaseUser user = getCurrentUser();

        return user == null ? null : user.getUid();
    }

    // Kiem tra trang thai dang nhap
    public boolean isLoggedIn() {
        return getCurrentUser() != null;
    }
}
