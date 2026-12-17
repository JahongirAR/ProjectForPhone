package com.example.projectforphone

import android.content.Context
import android.content.Intent
import android.widget.Toast

object SettingsLauncher {
    fun launch(context: Context, data: ShortcutData) {
        val intent = Intent().apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)

            if (data.action.isNotBlank()) {
                action = data.action
            }
            if (data.packageName.isNotBlank() && data.className.isNotBlank()) {
                setClassName(data.packageName, data.className)
            } else if (data.packageName.isNotBlank()) {
                setPackage(data.packageName)
            }
        }

        try {
            // Asosiy urinish
            context.startActivity(intent)
        } catch (e: Exception) {
            // Agar aniq component ishlamasa, Fallback'ga o'tamiz
            try {
                val fallbackIntent = Intent(data.fallbackAction).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                context.startActivity(fallbackIntent)
                Toast.makeText(context, "Asosiy manzil xatosi. Zaxira sahifa ochildi.", Toast.LENGTH_SHORT).show()
            } catch (e2: Exception) {
                // Ikkalasi ham ishlamasa (masalan fallback ham noto'g'ri bo'lsa) standart sozlamalarni ochamiz
                val defaultIntent = Intent(android.provider.Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(defaultIntent)
                Toast.makeText(context, "Sozlama topilmadi. Asosiy sozlamalar ochildi.", Toast.LENGTH_LONG).show()
            }
        }
    }
}
