package com.example.taskmanagercompose.ui.screens.settings

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class UserSettings(context: Context) {
    private val sharedPreferences = context.applicationContext.getSharedPreferences("user_settings", Context.MODE_PRIVATE)

    var username by mutableStateOf(sharedPreferences.getString("username", "Użytkownik") ?: "Użytkownik")
        private set

    var themeMode by mutableStateOf(sharedPreferences.getInt("theme_mode", 0))
        private set

    var customEmojis by mutableStateOf(
        decodeList(sharedPreferences.getString("custom_emojis", "📌,📝,🚀,💡,🍕") ?: "📌,📝,🚀,💡,🍕")
    )
        private set

    var customColors by mutableStateOf(
        decodeList(sharedPreferences.getString("custom_colors", "#E54A50,#EEC76B,#359D73,#1887AB,#704776") ?: "#E54A50,#EEC76B,#359D73,#1887AB,#704776")
    )
        private set


    fun saveUsername(newName: String) {
        val nameToSave = newName.ifBlank { "Użytkownik" }
        username = nameToSave
        sharedPreferences.edit().putString("username", nameToSave).apply()
    }

    fun saveThemeMode(mode: Int) {
        themeMode = mode
        sharedPreferences.edit().putInt("theme_mode", mode).apply()
    }

    fun updateEmojiAt(index: Int, newEmoji: String) {
        val updatedList = customEmojis.toMutableList()
        if (index in updatedList.indices) {
            updatedList[index] = newEmoji
            customEmojis = updatedList
            sharedPreferences.edit().putString("custom_emojis", encodeList(updatedList)).apply()
        }
    }

    fun updateColorAt(index: Int, newColorHex: String) {
        val updatedList = customColors.toMutableList()
        if (index in updatedList.indices) {
            updatedList[index] = newColorHex
            customColors = updatedList
            sharedPreferences.edit().putString("custom_colors", encodeList(updatedList)).apply()
        }
    }

    private fun encodeList(list: List<String>): String = list.joinToString(",")
    private fun decodeList(str: String): List<String> = str.split(",")
}