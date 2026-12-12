
package com.example.fridgeguard.data.repository;

import com.example.fridgeguard.utils.Constants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public final class FirebaseManager {

    private static final FirebaseAuth auth =
            FirebaseAuth.getInstance();

    private static final FirebaseFirestore db =
            FirebaseFirestore.getInstance();

    private FirebaseManager() {
    }

    public static FirebaseAuth getAuth() {
        return auth;
    }

    public static FirebaseFirestore getDb() {
        return db;
    }

    public static FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public static String getCurrentUid() {
        FirebaseUser user = getCurrentUser();
        return user == null ? null : user.getUid();
    }

    public static boolean isLoggedIn() {
        return getCurrentUser() != null;
    }

    // Users
    public static CollectionReference users() {
        return db.collection(Constants.COLLECTION_USERS);
    }

    public static DocumentReference user(String uid) {
        return users().document(uid);
    }

    // Families
    public static CollectionReference families() {
        return db.collection(Constants.COLLECTION_FAMILIES);
    }

    public static DocumentReference family(String familyId) {
        return families().document(familyId);
    }

    // Family members
    public static CollectionReference members(String familyId) {
        return family(familyId)
                .collection(Constants.COLLECTION_MEMBERS);
    }

    // Foods
    public static CollectionReference foods(String familyId) {
        return family(familyId)
                .collection(Constants.COLLECTION_FOODS);
    }

    // Shopping items
    public static CollectionReference shoppingItems(
            String familyId) {
        return family(familyId)
                .collection(Constants.COLLECTION_SHOPPING);
    }

    // History
    public static CollectionReference history(String familyId) {
        return family(familyId)
                .collection(Constants.COLLECTION_HISTORY);
    }

    // Invite codes
    public static CollectionReference inviteCodes() {
        return db.collection(
                Constants.COLLECTION_INVITE_CODES);
    }
}
