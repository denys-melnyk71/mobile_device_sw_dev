package Battery

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * ViewModel керує станом автентифікації, роллю користувача (ADMIN / USER),
 * даними системи накопичення енергії та обробкою помилок доступу.
 */
class BatteryAuthViewModel(
    private val authDataStore: AuthDataStore,
    private val api: AuthApi
) : ViewModel() {

    var token by mutableStateOf<String?>(null)
        private set

    var role by mutableStateOf<String?>(null)
        private set

    var protectedData by mutableStateOf<ProtectedBatteryMessage?>(null)
        private set

    var adminUnits by mutableStateOf<List<BatteryStorageUnit>?>(null)
        private set

    var actionStatus by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            authDataStore.tokenFlow.collect { savedToken ->
                token = savedToken
                // Витягуємо роль із токена, якщо вона ще не задана
                if (savedToken != null && role == null) {
                    role = parseRoleFromToken(savedToken)
                }
            }
        }
        viewModelScope.launch {
            authDataStore.roleFlow.collect { savedRole ->
                if (savedRole != null) {
                    role = savedRole
                }
            }
        }
    }

    /**
     * Виконує вхід користувача (наприклад, admin/123 або user/123).
     */
    fun login(username: String, password: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            actionStatus = null
            try {
                val response = api.login(LoginRequest(username, password))
                authDataStore.saveSession(response.token, response.role)
                token = response.token
                role = response.role
                actionStatus = "Успішний вхід як ${response.role}"
            } catch (e: Exception) {
                val msg = e.message ?: "Помилка входу"
                errorMessage = msg
                onError(msg)
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Вихід із системи та очищення збереженого токена й ролі.
     */
    fun logout() {
        viewModelScope.launch {
            authDataStore.clearSession()
            token = null
            role = null
            protectedData = null
            adminUnits = null
            actionStatus = null
            errorMessage = null
        }
    }

    /**
     * Завантаження захищених даних про стан системи накопичення енергії.
     * Демонструє обробку помилки при відсутності або невалідності токена.
     */
    fun loadProtectedBatteryData(onError: (String) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val authHeader = token?.let { "Bearer $it" }
                protectedData = api.getProtectedBatteryData(authHeader)
            } catch (e: Exception) {
                protectedData = null
                val msg = e.message ?: "Помилка доступу до захищеного ресурсу"
                errorMessage = msg
                onError(msg)
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Завантаження списку модулів Battery Storage (лише для ролі ADMIN).
     */
    fun loadAdminBatteryUnits(onError: (String) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val authHeader = token?.let { "Bearer $it" }
                adminUnits = api.getAdminBatteryUnits(authHeader)
            } catch (e: Exception) {
                adminUnits = null
                val msg = e.message ?: "Помилка завантаження адміністративних даних"
                errorMessage = msg
                onError(msg)
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Виконання адміністративної дії — балансування накопичувачів енергії.
     */
    fun triggerRebalance(onError: (String) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val authHeader = token?.let { "Bearer $it" }
                val resp = api.rebalanceStorage(authHeader)
                if (resp.isSuccessful) {
                    actionStatus = "⚡ Балансування накопичувачів енергії виконано"
                } else {
                    throw SecurityException("HTTP ${resp.code()}: Операцію відхилено")
                }
            } catch (e: Exception) {
                val msg = e.message ?: "Помилка виконання балансування"
                errorMessage = msg
                onError(msg)
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Допоміжний метод для тестування сценарію: спроба доступу до захищеного ресурсу
     * без токена або з неправильним токеном.
     */
    fun simulateInvalidToken(onError: (String) -> Unit) {
        viewModelScope.launch {
            val corruptedToken = "INVALID_TOKEN"
            token = corruptedToken
            authDataStore.setTokenOnly(corruptedToken)
            loadProtectedBatteryData(onError)
        }
    }

    fun clearTokenForTest() {
        viewModelScope.launch {
            token = null
            protectedData = null
            adminUnits = null
            authDataStore.setTokenOnly(null)
            errorMessage = "Токен видалено. Спробуйте звернутися до захищеного ресурсу."
        }
    }

    private fun parseRoleFromToken(rawToken: String): String? {
        val parts = rawToken.split(".")
        return if (parts.size >= 4 && parts[0] == "mock" && parts[1] == "jwt") parts[2] else null
    }
}

class BatteryAuthViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BatteryAuthViewModel::class.java)) {
            val dataStore = AuthDataStore(context)

            // Ініціалізуємо OkHttpClient з AuthInterceptor (для роботи з реальним Retrofit-сервісом)
            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(dataStore))
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl("http://10.0.2.2:5156/")
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            // Для автономної роботи без бекенду використовуємо MockBatteryAuthApi;
            // при підключенні сервера можна замінити на retrofit.create(BatteryAuthApi::class.java)
            val mockApi: AuthApi = MockAuthApi()

            @Suppress("UNCHECKED_CAST")
            return BatteryAuthViewModel(dataStore, mockApi) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}