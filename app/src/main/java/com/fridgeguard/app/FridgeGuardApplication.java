package com.fridgeguard.app;

import android.app.Application;

import com.fridgeguard.app.utils.ThemeManager;

public class FridgeGuardApplication extends Application {

    @Override
    public void onCreate() {

        super.onCreate();

        ThemeManager.applyTheme(this);
    }
}