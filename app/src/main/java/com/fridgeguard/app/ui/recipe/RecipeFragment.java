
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
import com.fridgeguard.app.model.RecipeMatch;
import com.fridgeguard.app.service.RecipeService;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class RecipeFragment extends Fragment {

    private RecipeService recipeService;

    private LinearLayout recipeList;
    private TextView tvRecipeEmpty;
    private TextView tvFilterEnough;
    private TextView tvFilterAll;

    private List<RecipeMatch> suggestions =
            new ArrayList<>();

    private boolean onlyEnough = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_recipe,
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

        recipeList = view.findViewById(R.id.recipeList);
        tvRecipeEmpty = view.findViewById(R.id.tvRecipeEmpty);
        tvFilterEnough = view.findViewById(R.id.tvFilterEnough);
        tvFilterAll = view.findViewById(R.id.tvFilterAll);

        view.findViewById(R.id.btnRandomRecipe)
                .setOnClickListener(v -> randomRecipe());

        tvFilterEnough.setOnClickListener(v -> {
            onlyEnough = true;
            renderRecipes();
        });

        tvFilterAll.setOnClickListener(v -> {
            onlyEnough = false;
            renderRecipes();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadSuggestions();
    }

    private void loadSuggestions() {

        try {

            suggestions = recipeService.getSuggestions();

            renderRecipes();

        } catch (Exception e) {

            suggestions.clear();
            recipeList.removeAllViews();

            tvRecipeEmpty.setVisibility(View.VISIBLE);
            tvRecipeEmpty.setText(
                    "Không thể tải danh sách món ăn"
            );

            Toast.makeText(
                    requireContext(),
                    e.getMessage(),
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void renderRecipes() {

        recipeList.removeAllViews();

        int displayedCount = 0;

        for (RecipeMatch match : suggestions) {

            if (onlyEnough && !match.isEnough()) {
                continue;
            }

            View item = getLayoutInflater().inflate(
                    R.layout.item_recipe,
                    recipeList,
                    false
            );

            TextView name =
                    item.findViewById(R.id.rsRecipeName);

            TextView status =
                    item.findViewById(R.id.rsRecipeStatus);

            MaterialCardView indicator =
                    item.findViewById(R.id.rsRecipeIndicator);

            name.setText(match.getRecipe().getName());

            String statusText;

            if (match.isEnough()) {

                statusText = "Đủ nguyên liệu";

                indicator.setCardBackgroundColor(
                        ContextCompat.getColor(
                                requireContext(),
                                R.color.rs_success_bg
                        )
                );

            } else {

                statusText = "Thiếu "
                        + match.getMissingCount()
                        + " nguyên liệu";

                indicator.setCardBackgroundColor(
                        ContextCompat.getColor(
                                requireContext(),
                                R.color.rs_warning_bg
                        )
                );
            }

            status.setText(
                    statusText + " · "
                            + match.getRecipe().getMinutes()
                            + " phút"
            );

            item.setOnClickListener(
                    v -> openRecipe(match)
            );

            recipeList.addView(item);

            displayedCount++;
        }

        tvRecipeEmpty.setText(
                onlyEnough
                        ? "Chưa có món đủ nguyên liệu"
                        : "Chưa có món ăn phù hợp"
        );

        tvRecipeEmpty.setVisibility(
                displayedCount == 0
                        ? View.VISIBLE
                        : View.GONE
        );

        updateFilter();
    }

    private void updateFilter() {

        int activeColor = ContextCompat.getColor(
                requireContext(),
                R.color.rs_primary_dark
        );

        int inactiveColor = ContextCompat.getColor(
                requireContext(),
                R.color.rs_text_secondary
        );

        tvFilterEnough.setTextColor(
                onlyEnough ? activeColor : inactiveColor
        );

        tvFilterAll.setTextColor(
                onlyEnough ? inactiveColor : activeColor
        );
    }



    private void randomRecipe() {

        if (suggestions.isEmpty()) {

            Toast.makeText(
                    requireContext(),
                    "Không có dữ liệu món ăn",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        RecipeMatch result =
                recipeService.randomRecipe(suggestions);

        Fragment fragment;

        if (result == null || !result.isEnough()) {

            fragment = new NoRecipeFragment();

        } else {

            fragment = RandomRecipeFragment.newInstance(
                    result.getRecipe().getRecipeId()
            );
        }

        getParentFragmentManager()
                .beginTransaction()
                .replace(getId(), fragment)
                .addToBackStack(null)
                .commit();
    }




    private void openRecipe(RecipeMatch match) {

        RecipeDetailFragment fragment =
                RecipeDetailFragment.newInstance(
                        match.getRecipe().getRecipeId()
                );

        getParentFragmentManager()
                .beginTransaction()
                .replace(getId(), fragment)
                .addToBackStack(null)
                .commit();
    }

}
