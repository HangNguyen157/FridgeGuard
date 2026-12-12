package com.example.fridgeguard;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.fridgeguard.ui.dashboard.DashboardFragment;
import com.example.fridgeguard.ui.recipe.RecipeFragment;
import com.example.fridgeguard.ui.shopping.ShoppingFragment;
import com.example.fridgeguard.ui.profile.ProfileFragment;
import com.example.fridgeguard.utils.ThemeUtils;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        ThemeUtils.applySavedTheme(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            0);

                    return insets;
                });

        BottomNavigationView bottomNavigation =
                findViewById(R.id.bottom_navigation);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                openFragment(new DashboardFragment());

            } else if (id == R.id.nav_recipe) {
                openFragment(new RecipeFragment());

            } else if (id == R.id.nav_shopping) {
                openFragment(new ShoppingFragment());

            } else if (id == R.id.nav_profile) {
                openFragment(new ProfileFragment());

            } else {
                return false;
            }

            return true;
        });

        if (savedInstanceState == null) {
            openFragment(new DashboardFragment());
        }
    }

    private void openFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
