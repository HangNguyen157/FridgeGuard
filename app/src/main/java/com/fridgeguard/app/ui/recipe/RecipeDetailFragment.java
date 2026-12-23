
package com.fridgeguard.app.ui.recipe;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.fridgeguard.app.service.RecipeService;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.math.BigDecimal;
import java.util.List;

public class RecipeDetailFragment extends Fragment {

    private RecipeService recipeService;
    private RecipeMatch selectedRecipe;
    private String recipeId;

    private TextView detailName;
    private TextView detailInfo;
    private TextView detailStatus;
    private TextView detailExpiring;
    private TextView missingNote;

    private MaterialCardView statusCard;
    private LinearLayout ingredientList;
    private LinearLayout stepsList;
    private LinearLayout stepsSection;

    private MaterialButton actionButton;

    public static RecipeDetailFragment newInstance(
            String recipeId) {

        RecipeDetailFragment fragment =
                new RecipeDetailFragment();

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
                R.layout.fragment_recipe_detail,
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

        if (getArguments() != null) {
            recipeId = getArguments().getString("recipe_id");
        }

        detailName = view.findViewById(R.id.rsDetailName);
        detailInfo = view.findViewById(R.id.rsDetailInfo);
        detailStatus = view.findViewById(R.id.rsDetailStatus);
        detailExpiring = view.findViewById(R.id.rsDetailExpiring);

        statusCard = view.findViewById(R.id.rsDetailStatusCard);

        ingredientList =
                view.findViewById(R.id.rsDetailIngredientList);

        stepsList =
                view.findViewById(R.id.rsDetailStepsList);

        stepsSection =
                view.findViewById(R.id.rsDetailStepsSection);

        missingNote =
                view.findViewById(R.id.rsDetailMissingNote);

        actionButton =
                view.findViewById(R.id.rsDetailAction);

        actionButton.setOnClickListener(v -> handleAction());
    }

    @Override
    public void onResume() {
        super.onResume();
        loadRecipe();
    }

    private void loadRecipe() {

        selectedRecipe = null;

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

                return;
            }

            renderRecipe();

        } catch (Exception e) {

            showError("Không thể tải thông tin món ăn");
        }
    }

    private void showError(String message) {

        selectedRecipe = null;

        detailName.setText(message);
        detailInfo.setText("");

        statusCard.setVisibility(View.GONE);
        ingredientList.removeAllViews();
        stepsSection.setVisibility(View.GONE);
        missingNote.setVisibility(View.GONE);

        actionButton.setEnabled(false);

        Toast.makeText(
                requireContext(),
                message,
                Toast.LENGTH_SHORT
        ).show();
    }

    private void renderRecipe() {

        detailName.setText(
                selectedRecipe.getRecipe().getName()
        );

        detailInfo.setText(
                selectedRecipe.getRecipe().getMinutes()
                        + " phút · "
                        + selectedRecipe.getRecipe().getServings()
                        + " phần ăn"
        );

        statusCard.setVisibility(View.VISIBLE);

        if (selectedRecipe.isEnough()) {

            renderEnoughStatus();

        } else {

            renderMissingStatus();
        }

        renderIngredients();
        renderSteps();

        actionButton.setEnabled(true);
    }

    private void renderEnoughStatus() {

        int matched = selectedRecipe.getMatchedCount();

        int total = selectedRecipe.getRecipe()
                .getIngredients().size();

        statusCard.setCardBackgroundColor(
                color(R.color.rs_success_bg)
        );

        detailStatus.setTextColor(
                color(R.color.rs_success)
        );

        detailStatus.setText(
                "Đủ " + matched + "/" + total
                        + " nguyên liệu"
        );

        int expiring = selectedRecipe.getExpiringCount();

        detailExpiring.setVisibility(
                expiring > 0 ? View.VISIBLE : View.GONE
        );

        detailExpiring.setText(
                "Tận dụng " + expiring
                        + " nguyên liệu sắp hết hạn"
        );

        stepsSection.setVisibility(View.VISIBLE);

        missingNote.setVisibility(View.GONE);

        actionButton.setText("Xác nhận đã nấu");
    }

    private void renderMissingStatus() {

        statusCard.setCardBackgroundColor(
                color(R.color.rs_warning_bg)
        );

        detailStatus.setTextColor(
                color(R.color.rs_warning)
        );

        detailStatus.setText(
                "Thiếu "
                        + selectedRecipe.getMissingCount()
                        + " nguyên liệu"
        );

        detailExpiring.setVisibility(View.GONE);

        stepsSection.setVisibility(View.GONE);

        missingNote.setVisibility(View.VISIBLE);

        actionButton.setText(
                "Thêm nguyên liệu thiếu vào đi chợ"
        );
    }

    private void renderIngredients() {

        ingredientList.removeAllViews();

        for (RecipeMatch.IngredientMatch match :
                selectedRecipe.getIngredientMatches()) {

            Ingredient ingredient = match.getIngredient();

            View item = getLayoutInflater().inflate(
                    R.layout.item_recipe_ingredient,
                    ingredientList,
                    false
            );

            MaterialCardView indicator =
                    item.findViewById(
                            R.id.rsIngredientIndicator
                    );

            TextView icon =
                    item.findViewById(
                            R.id.rsIngredientIcon
                    );

            TextView name =
                    item.findViewById(
                            R.id.rsIngredientName
                    );

            TextView quantity =
                    item.findViewById(
                            R.id.rsIngredientQuantity
                    );

            name.setText(ingredient.getName());

            quantity.setText(
                    "Cần "
                            + formatQuantity(
                            ingredient.getQuantity())
                            + " " + ingredient.getUnit()
                            + " · Có "
                            + formatQuantity(
                            match.getAvailableQuantity())
                            + " " + ingredient.getUnit()
            );

            if (match.getMissingQuantity() <= 0.000001) {

                indicator.setCardBackgroundColor(
                        color(R.color.rs_success_bg)
                );

                icon.setText("✓");

                icon.setTextColor(
                        color(R.color.rs_success)
                );

            } else {

                indicator.setCardBackgroundColor(
                        color(R.color.rs_warning_bg)
                );

                icon.setText("!");

                icon.setTextColor(
                        color(R.color.rs_warning)
                );
            }

            ingredientList.addView(item);
        }
    }

    private void renderSteps() {

        stepsList.removeAllViews();

        if (!selectedRecipe.isEnough()) {
            return;
        }

        List<String> steps =
                selectedRecipe.getRecipe().getSteps();

        for (int i = 0; i < steps.size(); i++) {

            TextView step = new TextView(requireContext());

            step.setText(
                    (i + 1) + ". " + steps.get(i)
            );

            step.setTextSize(15);

            step.setTextColor(
                    color(R.color.rs_text_secondary)
            );

            step.setPadding(0, dp(5), 0, dp(8));

            stepsList.addView(step);
        }
    }



    private void handleAction() {

        if (selectedRecipe == null) {
            return;
        }

        String recipeId =
                selectedRecipe.getRecipe().getRecipeId();

        Fragment fragment;

        if (selectedRecipe.isEnough()) {

            fragment =
                    ConfirmCookFragment.newInstance(recipeId);

        } else {

            fragment =
                    AddMissingFragment.newInstance(recipeId);
        }

        getParentFragmentManager()
                .beginTransaction()
                .replace(getId(), fragment)
                .addToBackStack(null)
                .commit();
    }



    private int color(int resourceId) {

        return ContextCompat.getColor(
                requireContext(),
                resourceId
        );
    }

    private int dp(int value) {

        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    private String formatQuantity(double quantity) {

        return BigDecimal.valueOf(quantity)
                .stripTrailingZeros()
                .toPlainString();
    }
}
