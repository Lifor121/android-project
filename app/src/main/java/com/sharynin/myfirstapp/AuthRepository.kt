package com.sharynin.myfirstapp

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object AuthRepository {
    private const val PREFS_NAME = "auth_prefs"
    private const val KEY_REGISTERED = "is_registered"
    private const val KEY_AUTHORIZED = "is_authorized"
    private const val KEY_AUTO_LOGIN = "auto_login"

    private const val LEGACY_LOGIN = "login"
    private const val LEGACY_PASSWORD = "password"

    private fun getPrefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun clearLegacyCredentials(context: Context) {
        val prefs = getPrefs(context)
        if (prefs.contains(LEGACY_LOGIN) || prefs.contains(LEGACY_PASSWORD)) {
            prefs.edit {
                remove(LEGACY_LOGIN)
                remove(LEGACY_PASSWORD)
            }
        }
        val legacyData = context.getSharedPreferences("data", Context.MODE_PRIVATE)
        if (legacyData.all.isNotEmpty()) {
            legacyData.edit { clear() }
        }
    }

    fun markRegistered(context: Context) {
        getPrefs(context).edit {
            putBoolean(KEY_REGISTERED, true)
            putBoolean(KEY_AUTHORIZED, true)
            putBoolean(KEY_AUTO_LOGIN, false)
        }
    }

    fun markAuthorized(context: Context, autoLogin: Boolean) {
        getPrefs(context).edit {
            putBoolean(KEY_REGISTERED, true)
            putBoolean(KEY_AUTHORIZED, true)
            putBoolean(KEY_AUTO_LOGIN, autoLogin)
        }
    }

    fun setAuthorized(context: Context, authorized: Boolean) {
        getPrefs(context).edit {
            putBoolean(KEY_AUTHORIZED, authorized)
        }
    }

    fun setAutoLogin(context: Context, enabled: Boolean) {
        getPrefs(context).edit {
            putBoolean(KEY_AUTO_LOGIN, enabled)
        }
    }

    fun onLogout(context: Context) {
        getPrefs(context).edit {
            putBoolean(KEY_AUTHORIZED, false)
            putBoolean(KEY_AUTO_LOGIN, false)
        }
    }

    fun isUserRegistered(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_REGISTERED, false)

    fun isUserAuthorized(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_AUTHORIZED, false)

    fun isAutoLoginEnabled(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_AUTO_LOGIN, false)
}
