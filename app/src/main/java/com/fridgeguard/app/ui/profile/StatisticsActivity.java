package com.fridgeguard.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.dao.ProductDAO;
import com.fridgeguard.app.database.dao.UserDAO;
import com.fridgeguard.app.model.Product;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.ui.auth.WelcomeActivity;

import java.util.Locale;

public class StatisticsActivity extends AppCompatActivity {

    private ProductDAO productDAO;
    private SessionManager sessionManager;

    private TextView tvConsumedCount;
    private TextView tvDiscardedCount;
    private TextView tvConsumedPercent;
    private TextView tvDiscardedPercent;
    private TextView tvStatsMessage;

    private View barConsumed;
    private View barDiscarded;

    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        userId = sessionManager.getCurrentUserId();

        if (userId <= 0
                || new UserDAO(this).getUserById(userId) == null) {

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

        setContentView(R.layout.activity_statistics);

        applyWindowInsets();

        productDAO = new ProductDAO(this);

        initViews();

        findViewById(R.id.btnBackStatistics)
                .setOnClickListener(v -> finish());
    }

    private void initViews() {

        tvConsumedCount =
                findViewById(R.id.tvConsumedCount);

        tvDiscardedCount =
                findViewById(R.id.tvDiscardedCount);

        tvConsumedPercent =
                findViewById(R.id.tvConsumedPercent);

        tvDiscardedPercent =
                findViewById(R.id.tvDiscardedPercent);

        tvStatsMessage =
                findViewById(R.id.tvStatsMessage);

        barConsumed =
                findViewById(R.id.barConsumed);

        barDiscarded =
                findViewById(R.id.barDiscarded);
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (productDAO != null && !isFinishing()) {
            loadStatistics();
        }
    }

    private void loadStatistics() {

        if (sessionManager.getCurrentUserId() != userId) {

            finish();
            return;
        }

        int consumed = productDAO.countByStatus(
                userId,
                Product.CONSUMED
        );

        int discarded = productDAO.countByStatus(
                userId,
                Product.DISCARDED
        );

        long total = (long) consumed + discarded;

        tvConsumedCount.setText(
                String.valueOf(consumed)
        );

        tvDiscardedCount.setText(
                String.valueOf(discarded)
        );

        if (total == 0) {

            tvConsumedPercent.setText(
                    "Đã sử dụng: —"
            );

            tvDiscardedPercent.setText(
                    "Tỷ lệ lãng phí: —"
            );

            tvStatsMessage.setText(
                    "Chưa có dữ liệu thống kê. "
                            + "Hãy cập nhật trạng thái thực phẩm "
                            + "sau khi sử dụng hoặc bỏ đi."
            );

            updateBar(0, 0);

            return;
        }

        double consumedPercent =
                consumed * 100.0 / total;

        double discardedPercent =
                discarded * 100.0 / total;

        tvConsumedPercent.setText(
                String.format(
                        Locale.getDefault(),
                        "Đã sử dụng: %.1f%%",
                        consumedPercent
                )
        );

        tvDiscardedPercent.setText(
                String.format(
                        Locale.getDefault(),
                        "Tỷ lệ lãng phí: %.1f%%",
                        discardedPercent
                )
        );

        updateBar(
                (float) consumedPercent,
                (float) discardedPercent
        );

        if (discarded == 0) {

            tvStatsMessage.setText(
                    "Chưa ghi nhận lô thực phẩm nào bị bỏ."
            );

        } else {

            tvStatsMessage.setText(
                    "Ưu tiên sử dụng thực phẩm gần hết hạn "
                            + "để giảm lãng phí."
            );
        }
    }

    private void updateBar(
            float consumed,
            float discarded) {

        LinearLayout.LayoutParams consumedParams =
                (LinearLayout.LayoutParams)
                        barConsumed.getLayoutParams();

        consumedParams.width = 0;
        consumedParams.weight = consumed;

        barConsumed.setLayoutParams(consumedParams);

        LinearLayout.LayoutParams discardedParams =
                (LinearLayout.LayoutParams)
                        barDiscarded.getLayoutParams();

        discardedParams.width = 0;
        discardedParams.weight = discarded;

        barDiscarded.setLayoutParams(discardedParams);
    }

    private void applyWindowInsets() {

        View root = findViewById(R.id.statisticsRoot);

        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (view, insets) -> {

                    Insets bars = insets.getInsets(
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