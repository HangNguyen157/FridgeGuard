package com.fridgeguard.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fridgeguard.app.MainActivity;
import com.fridgeguard.app.R;
import com.fridgeguard.app.database.dao.UserDAO;
import com.fridgeguard.app.model.User;
import com.fridgeguard.app.session.SessionManager;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilUsername;
    private TextInputLayout tilPassword;

    private TextInputEditText edtUsername;
    private TextInputEditText edtPassword;

    private MaterialButton btnLogin;
    private MaterialButton btnOpenRegister;

    private TextView tvLoginError;
    private ProgressBar progressLogin;

    private UserDAO userDAO;
    private SessionManager sessionManager;

    private boolean loading = false;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<Intent> registerLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        if (result.getResultCode() == RESULT_OK
                                && result.getData() != null
                                && edtUsername != null) {

                            String username =
                                    result.getData().getStringExtra(
                                            "registered_username"
                                    );

                            edtUsername.setText(username);
                            edtPassword.setText("");

                            tilUsername.setError(null);
                            tilPassword.setError(null);

                            tvLoginError.setVisibility(View.GONE);

                            edtPassword.requestFocus();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        userDAO = new UserDAO(this);
        sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {

            User currentUser = userDAO.getUserById(
                    sessionManager.getCurrentUserId()
            );

            if (currentUser != null) {

                openMainActivity();
                return;
            }

            sessionManager.logout();
        }

        setContentView(R.layout.activity_login);

        applyWindowInsets();
        initViews();
        initListeners();
    }

    private void applyWindowInsets() {

        View root = findViewById(R.id.loginRoot);

        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (view, windowInsets) -> {

                    Insets bars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    Insets ime = windowInsets.getInsets(
                            WindowInsetsCompat.Type.ime()
                    );

                    view.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            Math.max(bars.bottom, ime.bottom)
                    );

                    return windowInsets;
                }
        );

        ViewCompat.requestApplyInsets(root);
    }

    private void initViews() {

        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);

        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);

        btnLogin = findViewById(R.id.btnLogin);
        btnOpenRegister = findViewById(R.id.btnOpenRegister);

        tvLoginError = findViewById(R.id.tvLoginError);
        progressLogin = findViewById(R.id.progressLogin);
    }

    private void initListeners() {

        btnLogin.setOnClickListener(v -> login());

        btnOpenRegister.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    RegisterActivity.class
            );

            registerLauncher.launch(intent);
        });

        edtPassword.setOnEditorActionListener(
                (v, actionId, event) -> {

                    if (actionId == EditorInfo.IME_ACTION_DONE) {

                        login();
                        return true;
                    }

                    return false;
                }
        );
    }

    private String getText(TextInputEditText editText) {

        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString();
    }

    private void login() {

        if (loading) {
            return;
        }

        tilUsername.setError(null);
        tilPassword.setError(null);

        tvLoginError.setVisibility(View.GONE);

        String username = getText(edtUsername).trim();

        String password = getText(edtPassword);

        boolean valid = true;

        if (username.isEmpty()) {

            tilUsername.setError(
                    "Vui lòng nhập tên đăng nhập"
            );

            valid = false;
        }

        if (password.isEmpty()) {

            tilPassword.setError(
                    "Vui lòng nhập mật khẩu"
            );

            valid = false;
        }

        if (!valid) {
            return;
        }

        setLoading(true);

        executor.execute(() -> {

            try {

                User user = userDAO.login(
                        username,
                        password
                );

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    setLoading(false);

                    if (user == null) {

                        showError(
                                "Tên đăng nhập hoặc mật khẩu không đúng."
                        );

                        return;
                    }

                    sessionManager.createSession(
                            user.getId()
                    );

                    openMainActivity();
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    setLoading(false);

                    showError(
                            "Không thể đăng nhập. Vui lòng thử lại."
                    );
                });
            }
        });
    }

    private void setLoading(boolean value) {

        loading = value;

        btnLogin.setEnabled(!value);
        btnOpenRegister.setEnabled(!value);

        edtUsername.setEnabled(!value);
        edtPassword.setEnabled(!value);

        progressLogin.setVisibility(
                value ? View.VISIBLE : View.GONE
        );

        btnLogin.setText(
                value ? "Đang đăng nhập..." : "Đăng nhập"
        );
    }

    private void showError(String message) {

        tvLoginError.setText(message);

        tvLoginError.setVisibility(View.VISIBLE);
    }

    private void openMainActivity() {

        Intent intent = new Intent(
                this,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();
    }

    @Override
    protected void onDestroy() {

        executor.shutdownNow();

        super.onDestroy();
    }
}