package com.example.projectforphone

import android.content.Context
import android.content.SharedPreferences

data class ShortcutData(
    val label: String,
    val action: String,
    val packageName: String,
    val className: String,
    val fallbackAction: String
)

object PrefsManager {
    private const val PREFS_NAME = "shortcut_prefs"
    private const val KEY_LABEL = "key_label"
    private const val KEY_ACTION = "key_action"
    private const val KEY_PACKAGE = "key_package"
    private const val KEY_CLASS = "key_class"
    private const val KEY_FALLBACK = "key_fallback"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveShortcut(context: Context, data: ShortcutData) {
        getPrefs(context).edit().apply {
            putString(KEY_LABEL, data.label)
            putString(KEY_ACTION, data.action)
            putString(KEY_PACKAGE, data.packageName)
            putString(KEY_CLASS, data.className)
            putString(KEY_FALLBACK, data.fallbackAction)
            apply()
        }
    }

    fun getShortcut(context: Context): ShortcutData {
        val prefs = getPrefs(context)
        return ShortcutData(
            label = prefs.getString(KEY_LABEL, context.getString(R.string.settings_not_selected)) ?: "",
            action = prefs.getString(KEY_ACTION, "") ?: "",
            packageName = prefs.getString(KEY_PACKAGE, "") ?: "",
            className = prefs.getString(KEY_CLASS, "") ?: "",
            fallbackAction = prefs.getString(KEY_FALLBACK, "android.settings.SETTINGS") ?: ""
        )
    }
}
