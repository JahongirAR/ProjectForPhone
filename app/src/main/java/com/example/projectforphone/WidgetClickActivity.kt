package com.example.projectforphone

import android.app.Activity
import android.os.Bundle

class WidgetClickActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Saqlangan ma'lumotni o'qiymiz
        val shortcutData = PrefsManager.getShortcut(this)

        // Sozlamalarni ochamiz
        SettingsLauncher.launch(this, shortcutData)

        // Ilovani darhol yopamiz (u ko'rinmas edi)
        finish()
    }
}
