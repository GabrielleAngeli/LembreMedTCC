package br.ifsp.lembremed.core.session

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.annotation.RequiresApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SessionManager(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _isAuthenticated = MutableStateFlow(isUserLoggedIn())
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated

    private val _userType = MutableStateFlow(getUserType())
    val userType: StateFlow<UserType> = _userType

    @RequiresApi(Build.VERSION_CODES.GINGERBREAD)
    fun createSession(userId: String, userType: UserType) {
        with(sharedPreferences.edit()) {
            putString(KEY_USER_ID, userId)
            putString(KEY_USER_TYPE, userType.name)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
        _isAuthenticated.value = true
        _userType.value = userType
    }

    @RequiresApi(Build.VERSION_CODES.GINGERBREAD)
    fun clearSession() {
        with(sharedPreferences.edit()) {
            clear()
            apply()
        }
        _isAuthenticated.value = false
        _userType.value = UserType.NONE
    }

    fun getUserId(): String? {
        return sharedPreferences.getString(KEY_USER_ID, null)
    }

    private fun getUserType(): UserType {
        val typeString = sharedPreferences.getString(KEY_USER_TYPE, null)
        return try {
            if (typeString != null) UserType.valueOf(typeString) else UserType.NONE
        } catch (e: IllegalArgumentException) {
            UserType.NONE
        }
    }

    private fun isUserLoggedIn(): Boolean {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    companion object {
        private const val PREFS_NAME = "LembreMedPrefs"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_TYPE = "user_type"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
    }
}

enum class UserType {
    CAREGIVER,
    ASSISTED,
    NONE
}
