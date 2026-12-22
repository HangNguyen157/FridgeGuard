
package com.fridgeguard.app.ui.recipe;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.fridgeguard.app.R;
import com.fridgeguard.app.model.Ingredient;
import com.fridgeguard.app.model.RecipeMatch;
import com.fridgeguard.app.service.CookService;
import com.fridgeguard.app.service.RecipeService;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputLayout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class ConfirmCookFragment extends Fragment {

    private static final double EPSILON = 0.000001;

    private RecipeService recipeService;
    private CookService cookService;

    private RecipeMatch selectedRecipe;

    private String recipeId;

    private TextView recipeInfo;
    private TextView errorText;
    private LinearLayout ingredientList;
    private View confirmButton;

    private final List<EditText> quantityInputs =
            new ArrayList<>();

    public static ConfirmCookFragment newInstance(
            String recipeId) {

        ConfirmCookFragment fragment =
                new ConfirmCookFragment();

        Bundle args = new Bundle();

        args.putString("recipe_id", recipeId);

        fragment.setArguments(args);

        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_confirm_cook,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        recipeService = new RecipeService(requireContext());

        cookService = new CookService(requireContext());

        if (getArguments() != null) {

            recipeId =
                    getArguments().getString("recipe_id");
        }

        recipeInfo =
                view.findViewById(R.id.rsCookRecipeInfo);

        errorText =
                view.findViewById(R.id.rsCookError);

        ingredientList =
                view.findViewById(R.id.rsCookIngredientList);

        confirmButton =
                view.findViewById(R.id.rsConfirmCook);

        confirmButton.setOnClickListener(
                v -> confirmCook()
        );

        loadRecipe();

        if (savedInstanceState != null) {

            String[] saved =
                    savedInstanceState.getStringArray(
                            "quantities"
                    );

            if (saved != null
                    && saved.length == quantityInputs.size()) {

                for (int i = 0; i < saved.length; i++) {

                    quantityInputs.get(i).setText(saved[i]);
                }
            }
        }
    }

    @Override
    public void onSaveInstanceState(
            @NonNull Bundle outState) {

        super.onSaveInstanceState(outState);

        String[] values =
                new String[quantityInputs.size()];

        for (int i = 0; i < values.length; i++) {

            values[i] = quantityInputs.get(i)
                    .getText().toString();
        }

        outState.putStringArray("quantities", values);
    }

    private void loadRecipe() {

        selectedRecipe = null;

        ingredientList.removeAllViews();

        quantityInputs.clear();

        try {

            List<RecipeMatch> suggestions =
                    recipeService.getSuggestions();

            for (RecipeMatch match : suggestions) {

                if (match.getRecipe().getRecipeId()
                        .equals(recipeId)) {

                    selectedRecipe = match;

                    break;
                }
            }

            if (selectedRecipe == null) {

                showError("Không tìm thấy món ăn");

                confirmButton.setEnabled(false);

                return;
            }

            recipeInfo.setText(
                    selectedRecipe.getRecipe().getName()
                            + " · "
                            + selectedRecipe.getRecipe()
                            .getServings()
                            + " phần ăn"
            );

            for (RecipeMatch.IngredientMatch match :
                    selectedRecipe.getIngredientMatches()) {

                renderIngredient(match);
            }

            confirmButton.setEnabled(
                    !quantityInputs.isEmpty()
            );

        } catch (Exception e) {

            showError("Không thể tải thông tin nguyên liệu");

            confirmButton.setEnabled(false);
        }
    }

    private void renderIngredient(
            RecipeMatch.IngredientMatch match) {

        Ingredient ingredient = match.getIngredient();

        View item = getLayoutInflater().inflate(
                R.layout.item_cook_ingredient,
                ingredientList,
                false
        );

        MaterialCardView indicator =
                item.findViewById(R.id.rsCookIndicator);

        TextView icon =
                item.findViewById(R.id.rsCookIcon);

        TextView name =
                item.findViewById(R.id.rsCookIngredientName);

        TextView summary =
                item.findViewById(R.id.rsCookIngredientSummary);

        TextView unit =
                item.findViewById(R.id.rsCookIngredientUnit);

        EditText input =
                item.findViewById(R.id.rsCookQuantityInput);

        TextInputLayout inputLayout =
                item.findViewById(R.id.rsCookQuantityLayout);

        name.setText(ingredient.getName());

        unit.setText(ingredient.getUnit());

        input.setSaveEnabled(false);

        input.setText(
                formatQuantity(ingredient.getQuantity())
        );

        Runnable updateSummary = () -> {

            double used = readQuantity(input);

            double available =
                    match.getAvailableQuantity();

            boolean valid =
                    Double.isFinite(used)
                            && used > EPSILON
                            && used <= available + EPSILON;

            if (valid) {

                double remaining =
                        Math.max(0, available - used);

                summary.setText(
                        "Dùng "
                                + formatQuantity(used)
                                + " " + ingredient.getUnit()
                                + " · còn "
                                + formatQuantity(remaining)
                                + " " + ingredient.getUnit()
                );

                indicator.setCardBackgroundColor(
                        color(R.color.rs_success_bg)
                );

                icon.setText("✓");

                icon.setTextColor(
                        color(R.color.rs_success)
                );

                inputLayout.setError(null);

            } else {

                summary.setText(
                        "Hiện có "
                                + formatQuantity(available)
                                + " " + ingredient.getUnit()
                );

                indicator.setCardBackgroundColor(
                        color(R.color.rs_warning_bg)
                );

                icon.setText("!");

                icon.setTextColor(
                        color(R.color.rs_warning)
                );

                if (!Double.isFinite(used)
                        || used <= EPSILON) {

                    inputLayout.setError(
                            "Số lượng phải lớn hơn 0"
                    );

                } else {

                    inputLayout.setError(
                            "Vượt quá số lượng trong kho"
                    );
                }
            }
        };

        input.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count) {

                        updateSummary.run();

                        errorText.setVisibility(View.GONE);
                    }

                    @Override
                    public void afterTextChanged(
                            Editable s) {
                    }
                }
        );

        updateSummary.run();

        quantityInputs.add(input);

        ingredientList.addView(item);
    }

    private void confirmCook() {

        if (selectedRecipe == null) {
            return;
        }

        errorText.setVisibility(View.GONE);

        List<Double> quantities = new ArrayList<>();

        for (int i = 0; i < quantityInputs.size(); i++) {

            EditText input = quantityInputs.get(i);

            double quantity = readQuantity(input);

            double available = selectedRecipe
                    .getIngredientMatches()
                    .get(i)
                    .getAvailableQuantity();

            if (!Double.isFinite(quantity)
                    || quantity <= EPSILON) {

                showError(
                        "Vui lòng nhập số lượng hợp lệ"
                );

                input.requestFocus();

                return;
            }

            if (quantity > available + EPSILON) {

                showError(
                        "Số lượng sử dụng vượt quá tồn kho"
                );

                input.requestFocus();

                return;
            }

            quantities.add(quantity);
        }

        confirmButton.setEnabled(false);

        try {

            cookService.confirmCook(
                    selectedRecipe.getRecipe(),
                    quantities
            );

        } catch (Exception e) {

            showError(
                    e.getMessage() == null
                            ? "Không thể trừ kho"
                            : e.getMessage()
            );

            confirmButton.setEnabled(true);

            return;
        }

        Toast.makeText(
                requireContext(),
                "Đã xác nhận nấu và cập nhật kho",
                Toast.LENGTH_SHORT
        ).show();

        getParentFragmentManager().popBackStack();
    }

    private double readQuantity(EditText input) {

        try {

            return Double.parseDouble(
                    input.getText().toString()
                            .trim().replace(',', '.')
            );

        } catch (NumberFormatException e) {

            return Double.NaN;
        }
    }

    private int color(int resourceId) {

        return ContextCompat.getColor(
                requireContext(),
                resourceId
        );
    }

    private String formatQuantity(double quantity) {

        return BigDecimal.valueOf(quantity)
                .setScale(6, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString();
    }

    private void showError(String message) {

        errorText.setText(message);

        errorText.setVisibility(View.VISIBLE);
    }
}
