package com.example.miniproject.utils

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import com.example.miniproject.R

object ThemeManager {
    private const val PREFS_NAME = "theme_prefs"
    private const val KEY_THEME = "selected_theme"
    
    const val THEME_LIGHT = "light"
    const val THEME_DARK = "dark"
    const val THEME_CUSTOM = "custom"

    fun saveTheme(context: Context, theme: String) {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_THEME, theme).apply()
    }

    fun getSavedTheme(context: Context): String {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_THEME, THEME_LIGHT) ?: THEME_LIGHT
    }

    fun applyTheme(activity: Activity) {
        val theme = getSavedTheme(activity)
        when (theme) {
            THEME_LIGHT -> activity.setTheme(R.style.Theme_MiniProject_Light)
            THEME_DARK -> activity.setTheme(R.style.Theme_MiniProject_Dark)
            THEME_CUSTOM -> activity.setTheme(R.style.Theme_MiniProject_Custom)
            else -> activity.setTheme(R.style.Theme_MiniProject_Light)
        }
    }
}
