package com.example.all_in_onecontroller.features.barodalkaga.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Stores and applies user preferences for Baro Dalkaga:
 * - Appearance: System / Light / Dark
 * - Language: Af-Soomaali ("so") / English ("en")
 */
public final class BaroPreferences {

    private static final String PREF_NAME = "baro_dalkaga_prefs";
    private static final String KEY_THEME = "theme_mode";
    private static final String KEY_LANGUAGE = "app_language";

    public static final int THEME_SYSTEM = 0;
    public static final int THEME_LIGHT = 1;
    public static final int THEME_DARK = 2;

    public static final String LANG_SOMALI = "so";
    public static final String LANG_ENGLISH = "en";

    private BaroPreferences() {}

    public static int getThemeMode(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_THEME, THEME_SYSTEM);
    }

    public static void setThemeMode(Context context, int mode) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_THEME, mode).apply();
        applyThemeMode(mode);
    }

    public static void applySavedTheme(Context context) {
        applyThemeMode(getThemeMode(context));
    }

    public static void applyThemeMode(int mode) {
        if (mode == THEME_LIGHT) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else if (mode == THEME_DARK) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    public static String getLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANGUAGE, LANG_SOMALI);
    }

    public static boolean isEnglish(Context context) {
        return LANG_ENGLISH.equals(getLanguage(context));
    }

    public static void setLanguage(Context context, String lang) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LANGUAGE, lang).apply();
    }

    /**
     * Convenience helper returning Somali or English string based on user's Settings choice.
     */
    public static String tr(Context context, String somali, String english) {
        return isEnglish(context) ? english : somali;
    }
}
