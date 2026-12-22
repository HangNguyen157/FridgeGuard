
package com.fridgeguard.app.ui.recipe;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fridgeguard.app.R;
import com.fridgeguard.app.model.RecipeMatch;
import com.fridgeguard.app.service.RecipeService;

import java.util.ArrayList;
import java.util.List;

public class RandomRecipeFragment extends Fragment {

    private RecipeService recipeService;
    private RecipeMatch selectedRecipe;
    private String selectedRecipeId;

    private TextView tvRandomRecipeName;
    private TextView tvRandomRecipeInfo;
    private View btnViewRecipe;

    public static RandomRecipeFragment newInstance(
            String recipeId) {

        RandomRecipeFragment fragment =
                new RandomRecipeFragment();

        Bundle args = new Bundle();

        args.putString("recipe_id", recipeId);

        fragment.setArguments(args);

        return fragment;
    }

    @Override
    public void onCreate(
            @Nullable Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        if (savedInstanceState != null) {

            selectedRecipeId =
                    savedInstanceState.getString("recipe_id");

        } else if (getArguments() != null) {

            selectedRecipeId =
                    getArguments().getString("recipe_id");
        }
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_random_recipe,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        recipeService =
                new RecipeService(requireContext());

        tvRandomRecipeName =
                view.findViewById(R.id.tvRandomRecipeName);

        tvRandomRecipeInfo =
                view.findViewById(R.id.tvRandomRecipeInfo);

        btnViewRecipe =
                view.findViewById(R.id.btnViewRecipe);

        view.findViewById(R.id.btnRandomAgain)
                .setOnClickListener(v -> loadRecipe(true));

        btnViewRecipe.setOnClickListener(
                v -> openRecipeDetail()
        );
    }

    @Override
    public void onResume() {
        super.onResume();
        loadRecipe(false);
    }

    @Override
    public void onSaveInstanceState(
            @NonNull Bundle outState) {

        super.onSaveInstanceState(outState);

        outState.putString(
                "recipe_id",
                selectedRecipeId
        );
    }

    private void loadRecipe(boolean chooseAnother) {

        try {

            List<RecipeMatch> suggestions =
                    recipeService.getSuggestions();

            List<RecipeMatch> candidates =
                    new ArrayList<>();

            RecipeMatch current = null;

            for (RecipeMatch match : suggestions) {

                if (!match.isEnough()) {
                    continue;
                }

                if (match.getRecipe().getRecipeId()
                        .equals(selectedRecipeId)) {

                    current = match;

                } else {

                    candidates.add(match);
                }
            }

            if (!chooseAnother && current != null) {

                selectedRecipe = current;

            } else if (!candidates.isEmpty()) {

                selectedRecipe =
                        recipeService.randomRecipe(candidates);

            } else {

                selectedRecipe = current;

                if (chooseAnother && current != null) {

                    Toast.makeText(
                            requireContext(),
                            "Chỉ có một món đủ nguyên liệu",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            renderRecipe();

        } catch (Exception e) {

            selectedRecipe = null;

            tvRandomRecipeName.setText(
                    "Không thể tải món ăn"
            );

            tvRandomRecipeInfo.setText("");

            btnViewRecipe.setEnabled(false);

            Toast.makeText(
                    requireContext(),
                    "Không thể tải dữ liệu món ăn",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void renderRecipe() {

        if (selectedRecipe == null) {

            selectedRecipeId = null;

            tvRandomRecipeName.setText(
                    "Không có món phù hợp"
            );

            tvRandomRecipeInfo.setText(
                    "Chưa đủ nguyên liệu để nấu"
            );

            btnViewRecipe.setEnabled(false);

            return;
        }

        selectedRecipeId =
                selectedRecipe.getRecipe().getRecipeId();

        tvRandomRecipeName.setText(
                selectedRecipe.getRecipe().getName()
        );

        int matched =
                selectedRecipe.getMatchedCount();

        int total =
                selectedRecipe.getRecipe()
                        .getIngredients().size();

        int minutes =
                selectedRecipe.getRecipe().getMinutes();

        tvRandomRecipeInfo.setText(
                "Đủ " + matched + "/" + total
                        + " nguyên liệu · "
                        + minutes + " phút"
        );

        btnViewRecipe.setEnabled(true);
    }


    private void openRecipeDetail() {

        if (selectedRecipe == null) {
            return;
        }

        RecipeDetailFragment fragment =
                RecipeDetailFragment.newInstance(
                        selectedRecipe.getRecipe().getRecipeId()
                );

        getParentFragmentManager()
                .beginTransaction()
                .replace(getId(), fragment)
                .addToBackStack(null)
                .commit();
    }

}
