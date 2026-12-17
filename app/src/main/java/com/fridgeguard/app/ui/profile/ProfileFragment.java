package com.fridgeguard.app.ui.profile;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.dao.UserDAO;
import com.fridgeguard.app.model.User;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.ui.auth.WelcomeActivity;
import com.fridgeguard.app.utils.ThemeManager;
import com.fridgeguard.app.utils.ReminderManager;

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

        sessionManager =
                new SessionManager(requireContext());

        userDAO =
                new UserDAO(requireContext());

        if (!loadUser(view)) {
            return;
        }

        view.findViewById(R.id.btnAccountInfo)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            requireContext(),
                            AccountActivity.class
                    );

                    startActivity(intent);
                });

        view.findViewById(R.id.btnChangePassword)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            requireContext(),
                            ChangePasswordActivity.class
                    );

                    startActivity(intent);
                });

        view.findViewById(R.id.btnHistory)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            requireContext(),
                            HistoryActivity.class
                    );

                    startActivity(intent);
                });

        view.findViewById(R.id.btnStatistics)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            requireContext(),
                            StatisticsActivity.class
                    );

                    startActivity(intent);
                });

        view.findViewById(R.id.btnTheme)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            requireContext(),
                            ThemeActivity.class
                    );

                    startActivity(intent);
                });

        view.findViewById(R.id.btnLogout)
                .setOnClickListener(v -> confirmLogout());

        setupReminder(view);

        view.findViewById(R.id.btnReminderSettings)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            requireContext(),
                            ReminderActivity.class
                    );

                    startActivity(intent);
                });

        updateThemeLabel();
    }

    private void setupReminder(View view) {

        MaterialSwitch reminder =
                view.findViewById(R.id.switchReminder);

        reminder.setEnabled(true);

        reminder.setChecked(
                ReminderManager.isEnabled(
                        requireContext()
                )
        );

        reminder.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    ReminderManager.setEnabled(
                            requireContext(),
                            isChecked
                    );

                    String message = isChecked
                            ? "Đã bật cài đặt nhắc nhở"
                            : "Đã tắt cài đặt nhắc nhở";

                    Toast.makeText(
                            requireContext(),
                            message,
                            Toast.LENGTH_SHORT
                    ).show();
                }
        );
    }

    @Override
    public void onResume() {

        super.onResume();

        if (!refreshAccountInfo()) {
            return;
        }

        refreshReminderSwitch();

        updateThemeLabel();
    }

    private boolean refreshAccountInfo() {

        View view = getView();

        if (view == null
                || sessionManager == null
                || userDAO == null) {

            return false;
        }

        return loadUser(view);
    }

    private void refreshReminderSwitch() {

        View view = getView();

        if (view == null) {
            return;
        }

        MaterialSwitch reminder =
                view.findViewById(R.id.switchReminder);

        if (reminder != null) {

            reminder.setOnCheckedChangeListener(null);

            setupReminder(view);
        }
    }

    private void updateThemeLabel() {

        View view = getView();

        if (view == null) {
            return;
        }

        TextView tvThemeLabel =
                view.findViewById(R.id.tvThemeLabel);

        if (tvThemeLabel == null) {
            return;
        }

        String currentTheme =
                ThemeManager.getTheme(requireContext());

        String themeLabel;

        switch (currentTheme) {

            case ThemeManager.LIGHT:
                themeLabel = "Sáng";
                break;

            case ThemeManager.DARK:
                themeLabel = "Tối";
                break;

            default:
                themeLabel = "Theo hệ thống";
                break;
        }

        tvThemeLabel.setText(themeLabel);
    }

    private boolean loadUser(View view) {

        long userId =
                sessionManager.getCurrentUserId();

        User user =
                userDAO.getUserById(userId);

        if (user == null) {

            logout();
            return false;
        }

        TextView tvName =
                view.findViewById(R.id.tvProfileName);

        TextView tvUsername =
                view.findViewById(R.id.tvProfileUsername);

        tvName.setText(user.getFullName());

        tvUsername.setText(
                "@" + user.getUsername()
        );

        return true;
    }

    private void confirmLogout() {

        View dialogView = getLayoutInflater().inflate(
                R.layout.dialog_logout,
                null,
                false
        );

        AlertDialog dialog =
                new MaterialAlertDialogBuilder(
                        requireContext()
                )
                        .setView(dialogView)
                        .create();

        dialogView.findViewById(R.id.btnCancelLogout)
                .setOnClickListener(v -> dialog.dismiss());

        dialogView.findViewById(R.id.btnConfirmLogout)
                .setOnClickListener(v -> {

                    dialog.dismiss();
                    logout();
                });

        dialog.show();

        Window window = dialog.getWindow();

        if (window != null) {

            window.setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT)
            );

            int screenWidth =
                    getResources()
                            .getDisplayMetrics()
                            .widthPixels;

            int margin = dp(24);

            int dialogWidth = Math.min(
                    screenWidth - margin * 2,
                    dp(360)
            );

            window.setLayout(
                    dialogWidth,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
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

    private int dp(float value) {

        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
        );
    }
}