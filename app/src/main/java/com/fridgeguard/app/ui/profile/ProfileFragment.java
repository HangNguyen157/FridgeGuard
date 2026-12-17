package com.fridgeguard.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.dao.UserDAO;
import com.fridgeguard.app.model.User;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.ui.auth.WelcomeActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;

public class ProfileFragment extends Fragment {

    private SessionManager sessionManager;
    private UserDAO userDAO;

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        userDAO = new UserDAO(requireContext());

        if (!loadUser(view)) {
            return;
        }

        view.findViewById(R.id.btnChangePassword)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            requireContext(),
                            ChangePasswordActivity.class
                    );

                    startActivity(intent);
                });

        view.findViewById(R.id.btnHistory)
                .setOnClickListener(v ->
                        showPending("Lịch sử"));

        view.findViewById(R.id.btnStatistics)
                .setOnClickListener(v ->
                        showPending("Thống kê"));

        view.findViewById(R.id.btnTheme)
                .setOnClickListener(v ->
                        showPending("Giao diện"));

        view.findViewById(R.id.btnLogout)
                .setOnClickListener(v -> confirmLogout());

        MaterialSwitch reminder =
                view.findViewById(R.id.switchReminder);

        reminder.setEnabled(false);
    }

    private boolean loadUser(View view) {

        long userId = sessionManager.getCurrentUserId();

        User user = userDAO.getUserById(userId);

        if (user == null) {
            logout();
            return false;
        }

        TextView tvName =
                view.findViewById(R.id.tvProfileName);

        TextView tvUsername =
                view.findViewById(R.id.tvProfileUsername);

        tvName.setText(user.getFullName());

        tvUsername.setText("@" + user.getUsername());

        return true;
    }

    private void confirmLogout() {

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Đăng xuất?")
                .setMessage(
                        "Bạn có chắc chắn muốn đăng xuất?"
                )
                .setNegativeButton("Hủy", null)
                .setPositiveButton(
                        "Đăng xuất",
                        (dialog, which) -> logout()
                )
                .show();
    }

    private void logout() {

        sessionManager.logout();

        Intent intent = new Intent(
                requireContext(),
                WelcomeActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        requireActivity().finish();
    }

    private void showPending(String feature) {

        Toast.makeText(
                requireContext(),
                feature + " chưa được tích hợp",
                Toast.LENGTH_SHORT
        ).show();
    }
}