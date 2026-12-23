
package com.fridgeguard.app.ui.shopping;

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
import com.fridgeguard.app.database.dao.ShoppingDAO;
import com.fridgeguard.app.model.ShoppingItem;
import com.fridgeguard.app.session.SessionManager;

import java.math.BigDecimal;
import java.util.List;

public class ShoppingFragment extends Fragment {

    private ShoppingDAO shoppingDAO;
    private SessionManager sessionManager;

    private LinearLayout shoppingList;

    private View emptyView;
    private View shoppingNote;
    private View addButton;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_shopping,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        shoppingDAO = new ShoppingDAO(requireContext());

        sessionManager =
                new SessionManager(requireContext());

        shoppingList =
                view.findViewById(R.id.rsShoppingList);

        emptyView =
                view.findViewById(R.id.rsShoppingEmpty);

        shoppingNote =
                view.findViewById(R.id.rsShoppingNote);

        addButton =
                view.findViewById(R.id.rsAddShoppingItem);

        addButton.setOnClickListener(
                v -> openAddItem()
        );
    }

    @Override
    public void onResume() {

        super.onResume();

        loadShoppingItems();
    }

    private void loadShoppingItems() {

        shoppingList.removeAllViews();

        emptyView.setVisibility(View.GONE);

        shoppingNote.setVisibility(View.GONE);

        long userId =
                sessionManager.getCurrentUserId();

        addButton.setEnabled(userId > 0);

        if (userId <= 0) {

            showMessage("Phiên đăng nhập không hợp lệ");

            return;
        }

        try {

            List<ShoppingItem> items =
                    shoppingDAO.getAll(userId);

            for (ShoppingItem item : items) {

                renderItem(item);
            }

            emptyView.setVisibility(
                    items.isEmpty()
                            ? View.VISIBLE
                            : View.GONE
            );

            shoppingNote.setVisibility(
                    items.isEmpty()
                            ? View.GONE
                            : View.VISIBLE
            );

        } catch (Exception e) {

            shoppingList.removeAllViews();

            showMessage(
                    "Không thể tải danh sách đi chợ"
            );
        }
    }

    private void renderItem(ShoppingItem item) {

        View row = getLayoutInflater().inflate(
                R.layout.item_shopping,
                shoppingList,
                false
        );

        TextView name =
                row.findViewById(
                        R.id.rsShoppingItemName
                );

        TextView info =
                row.findViewById(
                        R.id.rsShoppingItemInfo
                );

        View purchasedButton =
                row.findViewById(
                        R.id.rsShoppingPurchased
                );

        name.setText(item.getName());

        info.setText(
                formatQuantity(item.getQuantity())
                        + " " + item.getUnit()
                        + " · "
                        + categoryLabel(item.getCategory())
        );

        row.setOnClickListener(
                v -> openEditItem(item)
        );

        purchasedButton.setOnClickListener(
                v -> openPurchased(item)
        );

        shoppingList.addView(row);
    }


    private void openAddItem() {

        getParentFragmentManager()
                .beginTransaction()
                .replace(
                        getId(),
                        new ShoppingFormFragment()
                )
                .addToBackStack(null)
                .commit();
    }



    private void openEditItem(ShoppingItem item) {

        ShoppingFormFragment fragment =
                ShoppingFormFragment.newInstance(
                        item.getId()
                );

        getParentFragmentManager()
                .beginTransaction()
                .replace(getId(), fragment)
                .addToBackStack(null)
                .commit();
    }



    private void openPurchased(ShoppingItem item) {

        ConfirmPurchaseFragment fragment =
                ConfirmPurchaseFragment.newInstance(
                        item.getId()
                );

        getParentFragmentManager()
                .beginTransaction()
                .replace(getId(), fragment)
                .addToBackStack(null)
                .commit();
    }


    private String categoryLabel(String category) {

        if (category == null) {
            return "Chưa phân loại";
        }

        switch (category) {

            case "COOL":
                return "Ngăn mát";

            case "FREEZER":
                return "Ngăn đông";

            case "MEDICINE":
                return "Tủ thuốc";

            case "DRY":
                return "Đồ khô";

            default:
                return "Chưa phân loại";
        }
    }

    private String formatQuantity(double quantity) {

        return BigDecimal.valueOf(quantity)
                .stripTrailingZeros()
                .toPlainString();
    }

    private void showMessage(String message) {

        Toast.makeText(
                requireContext(),
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
