package com.fridgeguard.app.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.dao.ProductDAO;
import com.fridgeguard.app.model.Product;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.utils.DateUtils;

import java.util.List;

public class HomeFragment extends Fragment {

    private ProductDAO productDAO;
    private SessionManager sessionManager;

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

        view.findViewById(R.id.btnAddProduct)
                .setOnClickListener(v -> Toast.makeText(
                        requireContext(),
                        "Chức năng thêm thực phẩm chưa được tích hợp",
                        Toast.LENGTH_SHORT
                ).show());

        bindCategory(view, R.id.tvCool, Product.COOL);
        bindCategory(view, R.id.tvFreezer, Product.FREEZER);
        bindCategory(view, R.id.tvMedicine, Product.MEDICINE);
        bindCategory(view, R.id.tvDry, Product.DRY);
    }

    @Override
    public void onResume() {
        super.onResume();

        if (getView() != null) {
            loadDashboard(getView());
        }
    }

    private void loadDashboard(View view) {

        long userId = sessionManager.getCurrentUserId();

        if (userId <= 0) {
            return;
        }

        List<Product> products =
                productDAO.getActiveProducts(userId);

        int expired = 0;
        int soon = 0;
        int cool = 0;
        int freezer = 0;
        int medicine = 0;
        int dry = 0;

        for (Product product : products) {

            long days = DateUtils.daysLeft(
                    product.getExpireDate()
            );

            if (days < 0) {
                expired++;
            } else if (days <= 3) {
                soon++;
            }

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
        }

        TextView tvTotal =
                view.findViewById(R.id.tvTotalProducts);

        TextView tvExpiry =
                view.findViewById(R.id.tvExpirySummary);

        tvTotal.setText(
                products.size() + " thực phẩm"
        );

        tvExpiry.setText(
                soon + " sắp hết hạn · "
                        + expired + " hết hạn"
        );

        setCategoryText(
                view, R.id.tvCool, "Ngăn mát", cool
        );

        setCategoryText(
                view, R.id.tvFreezer, "Ngăn đông", freezer
        );

        setCategoryText(
                view, R.id.tvMedicine, "Tủ thuốc", medicine
        );

        setCategoryText(
                view, R.id.tvDry, "Đồ khô", dry
        );

        renderProducts(view, products);
    }

    private void setCategoryText(
            View view,
            int id,
            String name,
            int count
    ) {

        TextView textView = view.findViewById(id);

        textView.setText(
                name + "\n" + count + " thực phẩm"
        );
    }

    private void bindCategory(
            View view,
            int id,
            String category
    ) {

        view.findViewById(id).setOnClickListener(v -> {

            long userId =
                    sessionManager.getCurrentUserId();

            if (userId > 0) {

                renderProducts(
                        view,
                        productDAO.getByCategory(
                                userId,
                                category
                        )
                );
            }
        });
    }

    private void renderProducts(
            View view,
            List<Product> products
    ) {

        LinearLayout container =
                view.findViewById(R.id.productList);

        container.removeAllViews();

        if (products.isEmpty()) {

            TextView empty = new TextView(requireContext());

            empty.setText("Chưa có thực phẩm");
            empty.setTextSize(14);
            empty.setTextColor(requireContext().getColor(
                    R.color.fg_text_secondary
            ));

            container.addView(empty);
            return;
        }

        for (Product product : products) {

            View item = LayoutInflater
                    .from(requireContext())
                    .inflate(
                            R.layout.item_home_product,
                            container,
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
                    product.getQuantity()
                            + " "
                            + product.getUnit()
            );

            long days = DateUtils.daysLeft(
                    product.getExpireDate()
            );

            if (days < 0) {

                status.setText("Hết hạn");
                status.setTextColor(
                        requireContext().getColor(
                                R.color.home_expired_text
                        )
                );

                status.setBackgroundResource(
                        R.drawable.bg_home_expired
                );

            } else if (days <= 3) {

                status.setText("Sắp hết hạn");
                status.setTextColor(
                        requireContext().getColor(
                                R.color.home_soon_text
                        )
                );

                status.setBackgroundResource(
                        R.drawable.bg_home_soon
                );

            } else {

                status.setText("Còn hạn");
                status.setTextColor(
                        requireContext().getColor(
                                R.color.fg_auth_link
                        )
                );

                status.setBackgroundResource(
                        R.drawable.bg_local_badge
                );
            }

            container.addView(item);
        }
    }
}