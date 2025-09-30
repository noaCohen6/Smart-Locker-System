package com.example.smartlockersystem.utils

import android.content.Context
import com.example.smartlockersystem.models.User
import com.google.gson.Gson
import androidx.core.content.edit

object CurrentUserStore {
    private const val PREFS_NAME = "SmartLockerSystemPrefs"
    private const val KEY_USER_JSON = "KEY_USER_JSON"

    fun saveUser(context: Context, user: User) {
        val json = Gson().toJson(user)
        context.getSharedPreferences(PREFS_NAME,Context.MODE_PRIVATE).edit {
            putString(KEY_USER_JSON, json)
        }
    }

    fun loadUser(context: Context): User? {
        val prefs = context.getSharedPreferences(PREFS_NAME,Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_USER_JSON, null) ?: return null
        return Gson().fromJson(json, User::class.java)
    }

    fun clearUser(context: Context) {
        context.getSharedPreferences(PREFS_NAME,Context.MODE_PRIVATE).edit {
            remove(KEY_USER_JSON).apply()
        }
    }
}