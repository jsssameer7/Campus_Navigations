package com.example.data.local

import android.content.Context
import com.example.data.i18n.AppLanguage
import com.example.viewmodel.ActiveSession
import java.util.UUID

/**
 * Persistent local authentication cookie & preference store backed by SharedPreferences.
 * Keeps the user signed in across app restarts until they explicitly log out.
 */
class SessionCookieStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "reva_auth_cookie_prefs"
        private const val KEY_COOKIE_TOKEN = "cookie_token"
        private const val KEY_EMAIL = "cookie_email"
        private const val KEY_FULL_NAME = "cookie_full_name"
        private const val KEY_ROLE = "cookie_role"
        private const val KEY_IS_GUEST = "cookie_is_guest"
        private const val KEY_ISSUED_AT = "cookie_issued_at"
        private const val KEY_LANGUAGE = "pref_language"
        private const val KEY_DARK_MODE = "pref_dark_mode"
    }

    fun saveSessionCookie(session: ActiveSession) {
        val existingToken = prefs.getString(KEY_COOKIE_TOKEN, null)
        val token = existingToken?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        prefs.edit()
            .putString(KEY_COOKIE_TOKEN, token)
            .putString(KEY_EMAIL, session.email)
            .putString(KEY_FULL_NAME, session.fullName)
            .putString(KEY_ROLE, session.role)
            .putBoolean(KEY_IS_GUEST, session.isGuest)
            .putLong(KEY_ISSUED_AT, System.currentTimeMillis())
            .apply()
    }

    fun loadSessionCookie(): ActiveSession? {
        val token = prefs.getString(KEY_COOKIE_TOKEN, null)
        val email = prefs.getString(KEY_EMAIL, null)
        val fullName = prefs.getString(KEY_FULL_NAME, null)
        val role = prefs.getString(KEY_ROLE, null)
        if (token.isNullOrBlank() || email.isNullOrBlank() || fullName.isNullOrBlank() || role.isNullOrBlank()) {
            return null
        }
        return ActiveSession(
            email = email,
            fullName = fullName,
            role = role,
            isGuest = prefs.getBoolean(KEY_IS_GUEST, false)
        )
    }

    fun hasActiveCookie(): Boolean {
        return !prefs.getString(KEY_COOKIE_TOKEN, null).isNullOrBlank() &&
            !prefs.getString(KEY_EMAIL, null).isNullOrBlank()
    }

    fun clearSessionCookie() {
        prefs.edit()
            .remove(KEY_COOKIE_TOKEN)
            .remove(KEY_EMAIL)
            .remove(KEY_FULL_NAME)
            .remove(KEY_ROLE)
            .remove(KEY_IS_GUEST)
            .remove(KEY_ISSUED_AT)
            .apply()
    }

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun loadLanguage(): AppLanguage {
        val code = prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code) ?: AppLanguage.ENGLISH.code
        return AppLanguage.fromCode(code)
    }

    fun saveDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
    }

    fun loadDarkMode(): Boolean {
        return prefs.getBoolean(KEY_DARK_MODE, false)
    }
}
