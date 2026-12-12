
package com.example.fridgeguard.data.repository;

import com.example.fridgeguard.data.model.Family;
import com.example.fridgeguard.data.model.FamilyMember;
import com.example.fridgeguard.data.model.InviteCode;
import com.example.fridgeguard.data.model.User;

import com.example.fridgeguard.utils.Constants;
import com.example.fridgeguard.utils.ValidationUtils;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.Map;
import java.util.HashMap;

public class FamilyRepository {

    private final FirebaseFirestore db;

    private static final String CODE_CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final SecureRandom RANDOM =
            new SecureRandom();

    public FamilyRepository() {
        db = FirebaseManager.getDb();
    }

    // ==========================================
    // 1. TAO TU LANH GIA DINH
    // ==========================================

    public Task<String> createFamily(String familyName) {

        String uid = FirebaseManager.getCurrentUid();

        if (uid == null) {
            return Tasks.forException(
                    new IllegalStateException(
                            "User is not logged in"));
        }

        if (ValidationUtils.isEmpty(familyName)) {
            return Tasks.forException(
                    new IllegalArgumentException(
                            "Family name is required"));
        }

        DocumentReference familyRef =
                FirebaseManager.families().document();

        DocumentReference userRef =
                FirebaseManager.user(uid);

        String familyId = familyRef.getId();

        return db.runTransaction(transaction -> {

            DocumentSnapshot userSnapshot =
                    transaction.get(userRef);

            User user = userSnapshot.toObject(User.class);

            if (user == null) {
                throw new IllegalStateException(
                        "User profile not found");
            }

            if (user.getFamilyId() != null) {
                throw new IllegalStateException(
                        "User already belongs to a family");
            }

            long now = System.currentTimeMillis();

            Family family = new Family(
                    familyId,
                    familyName.trim(),
                    uid,
                    now
            );

            FamilyMember member = new FamilyMember(
                    uid,
                    user.getFullName(),
                    user.getAvatarUrl(),
                    now
            );

            DocumentReference memberRef =
                    FirebaseManager.members(familyId)
                            .document(uid);

            transaction.set(familyRef, family);

            transaction.set(memberRef, member);

            transaction.update(
                    userRef, "familyId", familyId);

            return familyId;
        });
    }

    // ==========================================
    // 2. LAY THONG TIN GIA DINH
    // ==========================================

    public Task<DocumentSnapshot> getFamily(
            String familyId) {

        return FirebaseManager
                .family(familyId)
                .get();
    }

    // ==========================================
    // 3. LAY DANH SACH THANH VIEN
    // ==========================================

    public Task<QuerySnapshot> getMembers(
            String familyId) {

        return FirebaseManager
                .members(familyId)
                .get();
    }

    // ==========================================
    // 4. LAY THONG TIN MOT THANH VIEN
    // ==========================================

    public Task<DocumentSnapshot> getMember(
            String familyId, String uid) {

        return FirebaseManager
                .members(familyId)
                .document(uid)
                .get();
    }

    // ==========================================
    // 5. SINH MA NGAU NHIEN
    // ==========================================

    private String createRandomCode() {

        StringBuilder builder = new StringBuilder();

        for (int i = 0;
             i < Constants.INVITE_CODE_LENGTH;
             i++) {

            int index = RANDOM.nextInt(
                    CODE_CHARACTERS.length());

            builder.append(
                    CODE_CHARACTERS.charAt(index));
        }

        return builder.toString();
    }

    // ==========================================
    // 6. TAO MA MOI GIA DINH
    // ==========================================

    public Task<String> generateInviteCode(
            String familyId) {

        String uid = FirebaseManager.getCurrentUid();

        if (uid == null) {
            return Tasks.forException(
                    new IllegalStateException(
                            "User is not logged in"));
        }

        if (ValidationUtils.isEmpty(familyId)) {
            return Tasks.forException(
                    new IllegalArgumentException(
                            "Family ID is required"));
        }

        String code = createRandomCode();

        long now = System.currentTimeMillis();

        InviteCode inviteCode = new InviteCode(
                code,
                familyId,
                uid,
                now,
                now + Constants.INVITE_CODE_DURATION,
                true
        );

        return FirebaseManager.inviteCodes()
                .document(code)
                .set(inviteCode)
                .continueWith(task -> {

                    if (!task.isSuccessful()) {
                        throw task.getException();
                    }

                    return code;
                });
    }

    // ==========================================
    // 7. THAM GIA GIA DINH BANG MA MOI
    // ==========================================

    public Task<String> joinFamily(String inputCode) {

        String uid = FirebaseManager.getCurrentUid();

        if (uid == null) {
            return Tasks.forException(
                    new IllegalStateException(
                            "User is not logged in"));
        }

        if (!ValidationUtils.isValidInviteCode(inputCode)) {
            return Tasks.forException(
                    new IllegalArgumentException(
                            "Invalid invitation code"));
        }

        String code = inputCode.trim()
                .toUpperCase(Locale.ROOT);

        DocumentReference userRef =
                FirebaseManager.user(uid);

        DocumentReference inviteRef =
                FirebaseManager.inviteCodes()
                        .document(code);

        return db.runTransaction(transaction -> {

            DocumentSnapshot userSnapshot =
                    transaction.get(userRef);

            User user = userSnapshot.toObject(User.class);

            if (user == null) {
                throw new IllegalStateException(
                        "User profile not found");
            }

            if (user.getFamilyId() != null) {
                throw new IllegalStateException(
                        "User already belongs to a family");
            }

            DocumentSnapshot inviteSnapshot =
                    transaction.get(inviteRef);

            InviteCode invite =
                    inviteSnapshot.toObject(
                            InviteCode.class);

            if (invite == null || !invite.isActive()) {
                throw new IllegalStateException(
                        "Invitation code is invalid");
            }

            long now = System.currentTimeMillis();

            if (invite.getExpiresAt() <= now) {
                throw new IllegalStateException(
                        "Invitation code has expired");
            }

            String familyId = invite.getFamilyId();

            DocumentReference memberRef =
                    FirebaseManager.members(familyId)
                            .document(uid);

            Map<String, Object> member =
                    new HashMap<>();

            member.put("uid", uid);
            member.put("fullName", user.getFullName());
            member.put("avatarUrl", user.getAvatarUrl());
            member.put("joinedAt", now);
            member.put("inviteCode", code);

            transaction.set(memberRef, member);

            transaction.update(
                    userRef, "familyId", familyId);

            return familyId;
        });
    }

    // ==========================================
    // 8. ROI TU LANH GIA DINH
    // ==========================================

    public Task<Void> leaveFamily() {

        String uid = FirebaseManager.getCurrentUid();

        if (uid == null) {
            return Tasks.forException(
                    new IllegalStateException(
                            "User is not logged in"));
        }

        DocumentReference userRef =
                FirebaseManager.user(uid);

        return db.runTransaction(transaction -> {

            DocumentSnapshot userSnapshot =
                    transaction.get(userRef);

            User user = userSnapshot.toObject(User.class);

            if (user == null) {
                throw new IllegalStateException(
                        "User profile not found");
            }

            String familyId = user.getFamilyId();

            if (familyId == null) {
                throw new IllegalStateException(
                        "User does not belong to a family");
            }

            DocumentReference memberRef =
                    FirebaseManager.members(familyId)
                            .document(uid);

            transaction.delete(memberRef);

            transaction.update(
                    userRef, "familyId", null);

            return null;
        });
    }
}
