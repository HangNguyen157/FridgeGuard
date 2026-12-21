package com.fridgeguard.app.ui.home;

import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.dao.ProductDAO;
import com.fridgeguard.app.model.Product;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.ui.product.ProductDetailActivity;
import com.fridgeguard.app.ui.product.ProductFormActivity;
import com.fridgeguard.app.utils.DateUtils;

import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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
    private TextInputEditText etHomeSearch;

    private String selectedCategory = null;
    private boolean warningOnly = false;
    private String searchKeyword = "";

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
        etHomeSearch = view.findViewById(R.id.etHomeSearch);

        tvCool.setOnClickListener(v -> filterCategory(Product.COOL));
        tvFreezer.setOnClickListener(v -> filterCategory(Product.FREEZER));
        tvMedicine.setOnClickListener(v -> filterCategory(Product.MEDICINE));
        tvDry.setOnClickListener(v -> filterCategory(Product.DRY));

        if (etHomeSearch != null) {
            etHomeSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    searchKeyword = s != null ? s.toString().trim() : "";
                    if (getView() != null && productDAO != null) {
                        loadDashboard();
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        }

        view.findViewById(R.id.btnAddProduct).setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ProductFormActivity.class);
            if (selectedCategory != null) {
                intent.putExtra(ProductFormActivity.EXTRA_PRESET_CATEGORY, selectedCategory);
            }
            startActivity(intent);
        });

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

        List<Product> products = productDAO.getActiveProducts(userId);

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

            long daysLeft = DateUtils.daysLeft(product.getExpireDate());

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

        boolean dark = isDarkMode();

        updateCategory(
                tvCool,
                "Ngăn mát",
                cool,
                "COOL",
                dark ? "#38BDF8" : "#0369A1"
        );

        updateCategory(
                tvFreezer,
                "Ngăn đông",
                freezer,
                "FREEZER",
                dark ? "#22D3EE" : "#0E7490"
        );

        updateCategory(
                tvMedicine,
                "Tủ thuốc",
                medicine,
                "MEDICINE",
                dark ? "#F472B6" : "#BE185D"
        );

        updateCategory(
                tvDry,
                "Đồ khô",
                dry,
                "DRY",
                dark ? "#FBBF24" : "#B45309"
        );

        List<Product> listForRender = products;
        if (!searchKeyword.isEmpty()) {
            listForRender = productDAO.search(userId, searchKeyword);
        }

        renderProducts(listForRender);
    }

    private void updateSummary(
            int total,
            int soon,
            int expired
    ) {

        LinearLayout parent = (LinearLayout) tvTotalProducts.getParent();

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

        LinearLayout badges = new LinearLayout(requireContext());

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

        TextView warningLink = new TextView(requireContext());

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

        TextView badge = createBadge(text, background, foreground);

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
            String categoryTextColor
    ) {

        android.text.SpannableString text =
                new android.text.SpannableString(
                        title + "\n" + count + " món   " + category
                );

        int secondLine = title.length() + 1;
        int categoryStart = text.length() - category.length();

        text.setSpan(
                new android.text.style.StyleSpan(Typeface.BOLD),
                0,
                title.length(),
                0
        );

        text.setSpan(
                new android.text.style.AbsoluteSizeSpan(12, true),
                secondLine,
                categoryStart,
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
                new android.text.style.AbsoluteSizeSpan(13, true),
                categoryStart,
                text.length(),
                0
        );

        text.setSpan(
                new android.text.style.StyleSpan(Typeface.BOLD),
                categoryStart,
                text.length(),
                0
        );

        text.setSpan(
                new android.text.style.ForegroundColorSpan(
                        Color.parseColor(categoryTextColor)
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

            GradientDrawable selected = new GradientDrawable();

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

            view.setBackgroundResource(R.drawable.bg_home_card);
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
                    !searchKeyword.isEmpty()
                            ? "Không tìm thấy kết quả"
                            : "Bắt đầu thêm thực phẩm",
                    !searchKeyword.isEmpty()
                            ? "Không có thực phẩm nào phù hợp với từ khóa \"" + searchKeyword + "\"."
                            : "Tủ lạnh của bạn chưa có thực phẩm."
            );

            return;
        }

        List<Product> visibleProducts = new ArrayList<>();

        for (Product product : products) {

            long days = DateUtils.daysLeft(product.getExpireDate());

            if (warningOnly) {

                if (days <= 3) {
                    visibleProducts.add(product);
                }

            } else if (selectedCategory != null) {

                if (selectedCategory.equals(product.getCategory())) {
                    visibleProducts.add(product);
                }

            } else if (!searchKeyword.isEmpty()) {

                visibleProducts.add(product);

            } else {

                if (days >= 0 && !Product.MEDICINE.equals(product.getCategory())) {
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

        if (selectedCategory == null && !warningOnly && searchKeyword.isEmpty()) {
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

        TextView name = item.findViewById(R.id.tvProductName);
        TextView quantity = item.findViewById(R.id.tvProductQuantity);
        TextView status = item.findViewById(R.id.tvProductStatus);
        ImageView imgThumb = item.findViewById(R.id.imgProductThumb);

        name.setText(product.getName());

        quantity.setText(
                quantityFormat.format(product.getQuantity())
                        + " "
                        + product.getUnit()
        );

        if (imgThumb != null) {
            String path = product.getImagePath();
            if (path != null && !path.isEmpty()) {
                File file = new File(path);
                if (file.exists()) {
                    Bitmap bitmap = loadSampledBitmapFromFile(path, 100, 100);
                    if (bitmap != null) {
                        imgThumb.setImageBitmap(bitmap);
                        imgThumb.clearColorFilter();
                        imgThumb.setPadding(0, 0, 0, 0);
                    } else {
                        imgThumb.setImageResource(R.drawable.ic_nav_fridge);
                    }
                } else {
                    imgThumb.setImageResource(R.drawable.ic_nav_fridge);
                }
            } else {
                imgThumb.setImageResource(R.drawable.ic_nav_fridge);
            }
        }

        long days = DateUtils.daysLeft(product.getExpireDate());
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

        item.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
            intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, product.getId());
            startActivity(intent);
        });

        productList.addView(item);
    }

    private Bitmap loadSampledBitmapFromFile(String path, int reqWidth, int reqHeight) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, options);

            options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
            options.inJustDecodeBounds = false;
            return BitmapFactory.decodeFile(path, options);
        } catch (Exception e) {
            return null;
        }
    }

    private int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    private void showEmptyState(
            String title,
            String description
    ) {

        LinearLayout empty = new LinearLayout(requireContext());

        empty.setOrientation(LinearLayout.VERTICAL);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(
                dp(12),
                dp(24),
                dp(12),
                dp(24)
        );

        ImageView icon = new ImageView(requireContext());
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

        TextView heading = new TextView(requireContext());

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

        TextView subtitle = new TextView(requireContext());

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

        TextView badge = new TextView(requireContext());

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

        GradientDrawable drawable = new GradientDrawable();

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
