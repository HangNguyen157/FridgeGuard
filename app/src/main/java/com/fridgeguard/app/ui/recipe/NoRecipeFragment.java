
package com.fridgeguard.app.ui.recipe;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fridgeguard.app.R;
import com.fridgeguard.app.model.RecipeMatch;
import com.fridgeguard.app.service.RecipeService;

import java.util.List;

public class NoRecipeFragment extends Fragment {

    private RecipeService recipeService;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_no_recipe,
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

        view.findViewById(R.id.rsViewMissingRecipes)
                .setOnClickListener(v -> openMissingRecipe());
    }

    private void openMissingRecipe() {

        try {

            List<RecipeMatch> suggestions =
                    recipeService.getSuggestions();

            RecipeMatch best = null;

            for (RecipeMatch match : suggestions) {

                if (match.isEnough()) {
                    continue;
                }

                if (best == null
                        || match.getMissingCount()
                        < best.getMissingCount()) {

                    best = match;

                } else if (match.getMissingCount()
                        == best.getMissingCount()
                        && match.getExpiringCount()
                        > best.getExpiringCount()) {

                    best = match;
                }
            }

            if (best == null) {

                if (!suggestions.isEmpty()) {

                    getParentFragmentManager()
                            .popBackStack();

                } else {

                    Toast.makeText(
                            requireContext(),
                            "Không có món ăn phù hợp",
                            Toast.LENGTH_SHORT
                    ).show();
                }

                return;
            }

            RecipeDetailFragment fragment =
                    RecipeDetailFragment.newInstance(
                            best.getRecipe().getRecipeId()
                    );

            getParentFragmentManager()
                    .beginTransaction()
                    .replace(getId(), fragment)
                    .addToBackStack(null)
                    .commit();

        } catch (Exception e) {

            Toast.makeText(
                    requireContext(),
                    "Không thể tải danh sách món ăn",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
