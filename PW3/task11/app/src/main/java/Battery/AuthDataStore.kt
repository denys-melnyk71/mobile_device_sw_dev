package Battery

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

private val Context.batteryAuthDataStore by preferencesDataStore(name = "battery_auth_prefs")

/**
 * Зберігає токен та роль користувача у DataStore.
 */
class AuthDataStore(private val context: Context) {

    private val tokenKey = stringPreferencesKey("auth_token")
    private val roleKey = stringPreferencesKey("user_role")

    val tokenFlow: Flow<String?> = context.batteryAuthDataStore.data.map { it[tokenKey] }
    val roleFlow: Flow<String?> = context.batteryAuthDataStore.data.map { it[roleKey] }

    suspend fun saveSession(token: String, role: String) {
        context.batteryAuthDataStore.edit { prefs ->
            prefs[tokenKey] = token
            prefs[roleKey] = role
        }
    }

    suspend fun setTokenOnly(token: String?) {
        context.batteryAuthDataStore.edit { prefs ->
            if (token == null) prefs.remove(tokenKey) else prefs[tokenKey] = token
        }
    }

    suspend fun clearSession() {
        context.batteryAuthDataStore.edit { prefs ->
            prefs.remove(tokenKey)
            prefs.remove(roleKey)
        }
    }
}

