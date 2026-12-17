package com.fridgeguard.app.ui.home;

import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.dao.ProductDAO;
import com.fridgeguard.app.model.Product;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.utils.DateUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.text.DecimalFormat;

public class HomeFragment extends Fragment {

    private ProductDAO productDAO;
    private SessionManager sessionManager;

    private TextView tvTotalProducts;
    private TextView tvExpirySummary;

    private TextView tvCool;
    private TextView tvFreezer;
    private TextView tvMedicine;
    private TextView tvDry;

    private LinearLayout productList;

    private String selectedCategory = null;
    private boolean warningOnly = false;

    private final DecimalFormat quantityFormat =
            new DecimalFormat("0.##");

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        productDAO = new ProductDAO(requireContext());
        sessionManager = new SessionManager(requireContext());

        tvTotalProducts = view.findViewById(R.id.tvTotalProducts);
        tvExpirySummary = view.findViewById(R.id.tvExpirySummary);

        tvCool = view.findViewById(R.id.tvCool);
        tvFreezer = view.findViewById(R.id.tvFreezer);
        tvMedicine = view.findViewById(R.id.tvMedicine);
        tvDry = view.findViewById(R.id.tvDry);

        productList = view.findViewById(R.id.productList);

        tvCool.setOnClickListener(v ->
                filterCategory(Product.COOL));

        tvFreezer.setOnClickListener(v ->
                filterCategory(Product.FREEZER));

        tvMedicine.setOnClickListener(v ->
                filterCategory(Product.MEDICINE));

        tvDry.setOnClickListener(v ->
                filterCategory(Product.DRY));

        view.findViewById(R.id.btnAddProduct)
                .setOnClickListener(v ->
                        Toast.makeText(
                                requireContext(),
                                "Chức năng thêm thực phẩm sẽ được tích hợp",
                                Toast.LENGTH_SHORT
                        ).show());

        loadDashboard();
    }

    @Override
    public void onResume() {
        super.onResume();

        if (productDAO != null && getView() != null) {
            loadDashboard();
        }
    }

    private void loadDashboard() {

        long userId = sessionManager.getCurrentUserId();

        if (userId == SessionManager.NO_USER) {
            return;
        }

        List<Product> products =
                productDAO.getActiveProducts(userId);

        int cool = 0;
        int freezer = 0;
        int medicine = 0;
        int dry = 0;

        int expired = 0;
        int expiringSoon = 0;

        for (Product product : products) {

            switch (product.getCategory()) {

                case Product.COOL:
                    cool++;
                    break;

                case Product.FREEZER:
                    freezer++;
                    break;

                case Product.MEDICINE:
                    medicine++;
                    break;

                case Product.DRY:
                    dry++;
                    break;
            }

            long daysLeft =
                    DateUtils.daysLeft(product.getExpireDate());

            if (daysLeft < 0) {
                expired++;
            } else if (daysLeft <= 3) {
                expiringSoon++;
            }
        }

        updateSummary(
                products.size(),
                expiringSoon,
                expired
        );

        updateCategory(
                tvCool,
                "Ngăn mát",
                cool,
                "COOL",
                "#E0F2FE",
                "#0369A1"
        );

        updateCategory(
                tvFreezer,
                "Ngăn đông",
                freezer,
                "FREEZER",
                "#CFFAFE",
                "#155E75"
        );

        updateCategory(
                tvMedicine,
                "Tủ thuốc",
                medicine,
                "MEDICINE",
                "#FCE7F3",
                "#9D174D"
        );

        updateCategory(
                tvDry,
                "Đồ khô",
                dry,
                "DRY",
                "#FEF3C7",
                "#92400E"
        );

        renderProducts(products);
    }

    private void updateSummary(
            int total,
            int soon,
            int expired
    ) {

        LinearLayout parent =
                (LinearLayout) tvTotalProducts.getParent();

        tvTotalProducts.setVisibility(View.GONE);
        tvExpirySummary.setVisibility(View.GONE);

        View previous = parent.findViewWithTag("summary_badges");

        if (previous != null) {
            parent.removeView(previous);
        }

        View oldLink = parent.findViewWithTag("warning_link");

        if (oldLink != null) {
            parent.removeView(oldLink);
        }

        LinearLayout badges =
                new LinearLayout(requireContext());

        badges.setTag("summary_badges");
        badges.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout.LayoutParams badgeParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        badgeParams.topMargin = dp(12);

        badges.setLayoutParams(badgeParams);

        addSummaryBadge(
                badges,
                "● " + total + " món",
                "#D1FAE5",
                "#065F46"
        );

        addSummaryBadge(
                badges,
                "● " + soon + " sắp hết hạn",
                "#FEF3C7",
                "#92400E"
        );

        addSummaryBadge(
                badges,
                "● " + expired + " quá hạn",
                "#FEE2E2",
                "#991B1B"
        );

        parent.addView(badges);

        TextView warningLink =
                new TextView(requireContext());

        warningLink.setTag("warning_link");

        warningLink.setText(
                warningOnly
                        ? "‹ Quay lại ưu tiên sử dụng"
                        : "Xem cảnh báo ›"
        );

        warningLink.setTextColor(Color.WHITE);
        warningLink.setTextSize(12);
        warningLink.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD
        );

        warningLink.setPadding(0, dp(10), 0, 0);

        warningLink.setOnClickListener(v -> {

            warningOnly = !warningOnly;
            selectedCategory = null;

            loadDashboard();
        });

        parent.addView(warningLink);
    }

    private void addSummaryBadge(
            LinearLayout parent,
            String text,
            String background,
            String foreground
    ) {

        TextView badge =
                createBadge(text, background, foreground);

        badge.setTextSize(10);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        params.setMarginEnd(dp(5));

        badge.setLayoutParams(params);
        badge.setGravity(Gravity.CENTER);

        parent.addView(badge);
    }

    private void updateCategory(
            TextView view,
            String title,
            int count,
            String category,
            String badgeBackground,
            String badgeForeground
    ) {

        android.text.SpannableString text =
                new android.text.SpannableString(
                        title + "\n" + count + " món   " + category
                );

        int secondLine = title.length() + 1;
        int categoryStart = text.length() - category.length();

        text.setSpan(
                new android.text.style.StyleSpan(
                        Typeface.BOLD
                ),
                0,
                title.length(),
                0
        );

        text.setSpan(
                new android.text.style.AbsoluteSizeSpan(
                        12,
                        true
                ),
                secondLine,
                text.length(),
                0
        );

        text.setSpan(
                new android.text.style.ForegroundColorSpan(
                        ContextCompat.getColor(
                                requireContext(),
                                R.color.fg_text_secondary
                        )
                ),
                secondLine,
                categoryStart,
                0
        );

        text.setSpan(
                new android.text.style.BackgroundColorSpan(
                        Color.parseColor(badgeBackground)
                ),
                categoryStart,
                text.length(),
                0
        );

        text.setSpan(
                new android.text.style.ForegroundColorSpan(
                        Color.parseColor(badgeForeground)
                ),
                categoryStart,
                text.length(),
                0
        );

        view.setTypeface(Typeface.DEFAULT);
        view.setText(text);
        view.setLineSpacing(dp(5), 1f);

        view.setSelected(
                category.equals(selectedCategory)
        );

        if (category.equals(selectedCategory)) {

            GradientDrawable selected =
                    new GradientDrawable();

            selected.setColor(
                    ContextCompat.getColor(
                            requireContext(),
                            R.color.fg_auth_surface
                    )
            );

            selected.setCornerRadius(dp(16));

            selected.setStroke(
                    dp(2),
                    ContextCompat.getColor(
                            requireContext(),
                            R.color.fg_auth_link
                    )
            );

            view.setBackground(selected);

        } else {

            view.setBackgroundResource(
                    R.drawable.bg_home_card
            );
        }
    }

    private void filterCategory(String category) {

        warningOnly = false;

        if (category.equals(selectedCategory)) {
            selectedCategory = null;
        } else {
            selectedCategory = category;
        }

        loadDashboard();
    }

    private void renderProducts(List<Product> products) {

        productList.removeAllViews();

        if (products.isEmpty()) {

            showEmptyState(
                    "Bắt đầu thêm thực phẩm",
                    "Tủ lạnh của bạn chưa có thực phẩm."
            );

            return;
        }

        List<Product> visibleProducts =
                new ArrayList<>();

        for (Product product : products) {

            long days =
                    DateUtils.daysLeft(
                            product.getExpireDate()
                    );

            if (warningOnly) {

                if (days <= 3) {
                    visibleProducts.add(product);
                }

            } else if (selectedCategory != null) {

                if (selectedCategory.equals(
                        product.getCategory())) {

                    visibleProducts.add(product);
                }

            } else {

                if (days >= 0
                        && !Product.MEDICINE.equals(
                        product.getCategory())) {

                    visibleProducts.add(product);
                }
            }
        }

        visibleProducts.sort(
                Comparator.comparing(Product::getExpireDate)
                        .thenComparingLong(Product::getId)
        );

        if (visibleProducts.isEmpty()) {

            showEmptyState(
                    warningOnly
                            ? "Không có cảnh báo"
                            : "Chưa có thực phẩm phù hợp",
                    warningOnly
                            ? "Chưa có thực phẩm cần cảnh báo hạn sử dụng."
                            : "Hãy thêm thực phẩm vào tủ lạnh."
            );

            return;
        }

        int limit = visibleProducts.size();

        if (selectedCategory == null && !warningOnly) {
            limit = Math.min(limit, 2);
        }

        for (int i = 0; i < limit; i++) {
            addProductCard(visibleProducts.get(i));
        }
    }

    private void addProductCard(Product product) {

        View item = getLayoutInflater().inflate(
                R.layout.item_home_product,
                productList,
                false
        );

        TextView name =
                item.findViewById(R.id.tvProductName);

        TextView quantity =
                item.findViewById(R.id.tvProductQuantity);

        TextView status =
                item.findViewById(R.id.tvProductStatus);

        name.setText(product.getName());

        quantity.setText(
                quantityFormat.format(product.getQuantity())
                        + " "
                        + product.getUnit()
        );

        long days =
                DateUtils.daysLeft(
                        product.getExpireDate()
                );

        boolean dark = isDarkMode();

        if (days < 0) {

            applyBadge(
                    status,
                    "● Quá hạn",
                    dark ? "#7F1D1D" : "#FEE2E2",
                    dark ? "#FCA5A5" : "#991B1B"
            );

        } else if (days <= 3) {

            applyBadge(
                    status,
                    days == 0
                            ? "● Hết hạn hôm nay"
                            : "● Còn " + days + " ngày",
                    dark ? "#78350F" : "#FEF3C7",
                    dark ? "#FCD34D" : "#92400E"
            );

        } else {

            applyBadge(
                    status,
                    "● Còn " + days + " ngày",
                    dark ? "#064E3B" : "#D1FAE5",
                    dark ? "#6EE7B7" : "#065F46"
            );
        }

        productList.addView(item);
    }

    private void showEmptyState(
            String title,
            String description
    ) {

        LinearLayout empty =
                new LinearLayout(requireContext());

        empty.setOrientation(LinearLayout.VERTICAL);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(
                dp(12),
                dp(24),
                dp(12),
                dp(24)
        );

        ImageView icon =
                new ImageView(requireContext());

        icon.setImageResource(R.drawable.ic_nav_fridge);

        icon.setColorFilter(
                ContextCompat.getColor(
                        requireContext(),
                        R.color.fg_auth_link
                )
        );

        icon.setBackground(
                roundedBackground(
                        isDarkMode()
                                ? "#064E3B"
                                : "#D1FAE5",
                        40
                )
        );

        icon.setPadding(
                dp(24),
                dp(24),
                dp(24),
                dp(24)
        );

        empty.addView(
                icon,
                new LinearLayout.LayoutParams(
                        dp(80),
                        dp(80)
                )
        );

        TextView heading =
                new TextView(requireContext());

        heading.setText(title);
        heading.setTextSize(18);
        heading.setGravity(Gravity.CENTER);

        heading.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD
        );

        heading.setTextColor(
                ContextCompat.getColor(
                        requireContext(),
                        R.color.fg_text_primary
                )
        );

        heading.setPadding(0, dp(16), 0, dp(8));

        empty.addView(heading);

        TextView subtitle =
                new TextView(requireContext());

        subtitle.setText(description);
        subtitle.setTextSize(13);
        subtitle.setGravity(Gravity.CENTER);

        subtitle.setTextColor(
                ContextCompat.getColor(
                        requireContext(),
                        R.color.fg_text_secondary
                )
        );

        empty.addView(subtitle);

        productList.addView(empty);
    }

    private TextView createBadge(
            String text,
            String background,
            String foreground
    ) {

        TextView badge =
                new TextView(requireContext());

        badge.setTextSize(10);

        badge.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD
        );

        applyBadge(
                badge,
                text,
                background,
                foreground
        );

        return badge;
    }

    private void applyBadge(
            TextView view,
            String text,
            String background,
            String foreground
    ) {

        view.setText(text);

        view.setTextColor(
                Color.parseColor(foreground)
        );

        view.setBackground(
                roundedBackground(background, 20)
        );

        view.setPadding(
                dp(8),
                dp(4),
                dp(8),
                dp(4)
        );
    }

    private GradientDrawable roundedBackground(
            String color,
            int radius
    ) {

        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(Color.parseColor(color));
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private boolean isDarkMode() {

        int mode =
                getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK;

        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private int dp(float value) {

        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
        );
    }
}