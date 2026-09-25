package com.sharynin.myfirstapp

import android.content.Context
import android.content.SharedPreferences

object AuthRepository {
    private const val PREFS_NAME = "auth_prefs"
    private const val KEY_LOGIN = "login"
    private const val KEY_PASSWORD = "password"
    private const val KEY_AUTO_LOGIN = "auto_login"

    private fun getPrefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    //  запись
    fun saveUser(context: Context, login: String, password: String) {
        getPrefs(context).edit()
            .putString(KEY_LOGIN, login)
            .putString(KEY_PASSWORD, password)
            .apply()
    }

    fun setAutoLogin(context: Context, enabled: Boolean) {
        getPrefs(context).edit()
            .putBoolean(KEY_AUTO_LOGIN, enabled)
            .apply()
    }

    // чтение
    fun getLogin(context: Context): String =
        getPrefs(context).getString(KEY_LOGIN, "") ?: ""

    fun getPassword(context: Context): String =
        getPrefs(context).getString(KEY_PASSWORD, "") ?: ""

    fun isAutoLoginEnabled(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_AUTO_LOGIN, false)

    // Зарегистрирован = записаны логин и пароль
    fun isUserRegistered(context: Context): Boolean =
        getLogin(context).isNotEmpty() && getPassword(context).isNotEmpty()

    // выход из аккаунта / сброс
    fun clearAll(context: Context) {
        getPrefs(context).edit().clear().apply()
    }
}