package com.hybrid.demowallet.data.local

import android.content.Context
import androidx.core.content.edit

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("wallet_session", Context.MODE_PRIVATE)

    fun saveAuthToken(token: String) {
        prefs.edit {
            putString(KEY_TOKEN, token)
        }
    }

    fun getAuthToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun isLoggedIn(): Boolean = !getAuthToken().isNullOrBlank()

    fun clearSession() {
        prefs.edit {
            clear()
        }
    }

    companion object {
        private const val KEY_TOKEN = "auth_token"
    }
}
