package com.fridgeguard.app.ui.profile;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.dao.UserDAO;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.ui.auth.WelcomeActivity;
import com.fridgeguard.app.utils.ReminderManager;

import com.google.android.material.materialswitch.MaterialSwitch;

import java.util.Locale;

public class ReminderActivity extends AppCompatActivity {

    private MaterialSwitch switchReminder;
    private TextView tvReminderStatus;
    private TextView tvReminderTime;

    private int selectedHour;
    private int selectedMinute;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        SessionManager sessionManager =
                new SessionManager(this);

        UserDAO userDAO = new UserDAO(this);

        if (!sessionManager.isLoggedIn()
                || userDAO.getUserById(
                sessionManager.getCurrentUserId()
        ) == null) {

            sessionManager.logout();

            Intent intent = new Intent(
                    this,
                    WelcomeActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_reminder);

        applyWindowInsets();

        switchReminder =
                findViewById(R.id.switchReminderSetting);

        tvReminderStatus =
                findViewById(R.id.tvReminderStatus);

        tvReminderTime =
                findViewById(R.id.tvReminderTime);

        if (savedInstanceState == null) {

            selectedHour =
                    ReminderManager.getHour(this);

            selectedMinute =
                    ReminderManager.getMinute(this);

            switchReminder.setChecked(
                    ReminderManager.isEnabled(this)
            );

        } else {

            selectedHour =
                    savedInstanceState.getInt("hour", 8);

            selectedMinute =
                    savedInstanceState.getInt("minute", 0);

            switchReminder.setChecked(
                    savedInstanceState.getBoolean(
                            "enabled",
                            true
                    )
            );
        }

        updateTimeLabel();

        updateStatusLabel(
                switchReminder.isChecked()
        );

        switchReminder.setOnCheckedChangeListener(
                (buttonView, isChecked) ->
                        updateStatusLabel(isChecked)
        );

        findViewById(R.id.btnBackReminder)
                .setOnClickListener(v -> finish());

        findViewById(R.id.btnReminderTime)
                .setOnClickListener(v -> showTimePicker());

        findViewById(R.id.btnSaveReminder)
                .setOnClickListener(v -> saveSettings());
    }

    private void showTimePicker() {

        TimePickerDialog dialog =
                new TimePickerDialog(
                        this,
                        (view, hour, minute) -> {

                            selectedHour = hour;
                            selectedMinute = minute;

                            updateTimeLabel();
                        },
                        selectedHour,
                        selectedMinute,
                        true
                );

        dialog.setTitle("Chọn giờ nhắc");

        dialog.show();
    }

    private void updateTimeLabel() {

        tvReminderTime.setText(
                String.format(
                        Locale.getDefault(),
                        "%02d:%02d",
                        selectedHour,
                        selectedMinute
                )
        );
    }

    private void updateStatusLabel(boolean enabled) {

        tvReminderStatus.setText(
                enabled ? "Đang bật" : "Đang tắt"
        );
    }

    private void saveSettings() {

        if (switchReminder.isChecked()
                && android.os.Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(
                android.Manifest.permission.POST_NOTIFICATIONS
        ) != android.content.pm.PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{
                            android.Manifest.permission.POST_NOTIFICATIONS
                    },
                    1002
            );

            return;
        }

        finishSavingReminder();
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults
        );

        if (requestCode == 1002) {

            boolean granted = grantResults.length > 0
                    && grantResults[0] ==
                    android.content.pm.PackageManager.PERMISSION_GRANTED;

            if (!granted) {

                switchReminder.setChecked(false);

                Toast.makeText(
                        this,
                        "Chua co quyen thong bao. Hay cap quyen trong cai dat dien thoai.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            finishSavingReminder();
        }
    }

    private void finishSavingReminder() {

        ReminderManager.saveSettings(
                this,
                switchReminder.isChecked(),
                selectedHour,
                selectedMinute
        );

        Toast.makeText(
                this,
                "Đã lưu cài đặt nhắc hạn",
                Toast.LENGTH_SHORT
        ).show();

        finish();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putInt("hour", selectedHour);

        outState.putInt("minute", selectedMinute);

        outState.putBoolean(
                "enabled",
                switchReminder.isChecked()
        );

        super.onSaveInstanceState(outState);
    }

    private void applyWindowInsets() {

        View root = findViewById(R.id.reminderRoot);

        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (view, windowInsets) -> {

                    Insets bars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            bars.bottom
                    );

                    return WindowInsetsCompat.CONSUMED;
                }
        );

        ViewCompat.requestApplyInsets(root);
    }
}