package Battery

import retrofit2.HttpException
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * Retrofit-інтерфейс для автентифікації та доступу до захищених ресурсів
 * системи накопичення енергії (Battery Storage).
 */
interface BatteryAuthApi {

    @POST("login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("battery/protected")
    suspend fun getProtectedBatteryData(
        @Header("Authorization") authHeader: String? = null
    ): ProtectedBatteryMessage

    @GET("battery/admin-units")
    suspend fun getAdminBatteryUnits(
        @Header("Authorization") authHeader: String? = null
    ): List<BatteryStorageUnit>

    @POST("battery/admin-units/rebalance")
    suspend fun rebalanceStorage(
        @Header("Authorization") authHeader: String? = null
    ): Response<Unit>
}

/**
 * Локальна імітація (mock) захищеного API для тестування без зовнішнього сервера.
 * Перевіряє:
 * 1) чи передано Bearer-токен;
 * 2) чи токен не пошкоджений/не невалідний;
 * 3) чи відповідає роль користувача вимогам ендпоінту.
 */
class MockBatteryAuthApi : BatteryAuthApi {

    // Тестові (mocked) користувачі з різними ролями
    private data class MockUser(
        val username: String,
        val password: String,
        val role: String,
        val token: String
    )

    private val users = listOf(
        MockUser(
            username = "admin",
            password = "123",
            role = "ADMIN",
            // Mock JWT-подібний токен із закодованою роллю ADMIN
            token = "mock.jwt.ADMIN.admin_session_2026"
        ),
        MockUser(
            username = "user",
            password = "123",
            role = "USER",
            // Mock JWT-подібний токен із закодованою роллю USER
            token = "mock.jwt.USER.user_session_2026"
        )
    )

    override suspend fun login(request: LoginRequest): LoginResponse {
        if (request.username.isBlank() || request.password.isBlank()) {
            throw IllegalArgumentException("Логін і пароль не повинні бути порожніми")
        }

        val found = users.find {
            it.username.equals(request.username.trim(), ignoreCase = true) &&
                    it.password == request.password
        } ?: throw SecurityException("HTTP 401 Unauthorized: Невірний логін або пароль")

        return LoginResponse(token = found.token, role = found.role)
    }

    override suspend fun getProtectedBatteryData(authHeader: String?): ProtectedBatteryMessage {
        val role = extractAndValidateRole(authHeader)
        return ProtectedBatteryMessage(
            message = "Доступ надано для ролі $role. Система Battery Storage стабільна.",
            gridFrequencyHz = 50.02,
            overallStateOfChargePercent = 78
        )
    }

    override suspend fun getAdminBatteryUnits(authHeader: String?): List<BatteryStorageUnit> {
        val role = extractAndValidateRole(authHeader)
        if (role != "ADMIN") {
            throw SecurityException("HTTP 403 Forbidden: Недостатньо прав. Потрібна роль ADMIN")
        }

        return listOf(
            BatteryStorageUnit(
                id = 1,
                name = "BESS-North Rack A1",
                capacityMwh = 12.5,
                chargePercent = 84,
                status = "Charging"
            ),
            BatteryStorageUnit(
                id = 2,
                name = "BESS-Central Inverter B2",
                capacityMwh = 20.0,
                chargePercent = 71,
                status = "Grid Stabilizing"
            ),
            BatteryStorageUnit(
                id = 3,
                name = "BESS-Reserve Bank C4",
                capacityMwh = 8.0,
                chargePercent = 95,
                status = "Standby"
            )
        )
    }

    override suspend fun rebalanceStorage(authHeader: String?): Response<Unit> {
        val role = extractAndValidateRole(authHeader)
        if (role != "ADMIN") {
            throw SecurityException("HTTP 403 Forbidden: Балансування доступне лише для ADMIN")
        }
        return Response.success(Unit)
    }

    /**
     * Перевіряє наявність заголовка Bearer та витягує роль із mock-токена.
     * Кидає виняток, якщо токен відсутній або некоректний.
     */
    private fun extractAndValidateRole(authHeader: String?): String {
        if (authHeader.isNullOrBlank() || !authHeader.startsWith("Bearer ")) {
            throw SecurityException("HTTP 401 Unauthorized: Відсутній токен авторизації")
        }

        val rawToken = authHeader.removePrefix("Bearer ").trim()
        if (rawToken.isEmpty() || rawToken == "INVALID_TOKEN") {
            throw SecurityException("HTTP 401 Unauthorized: Некоректний або недійсний токен")
        }

        val parts = rawToken.split(".")
        // Очікуваний формат mock-токена: mock.jwt.<ROLE>.<payload>
        if (parts.size < 4 || parts[0] != "mock" || parts[1] != "jwt") {
            throw SecurityException("HTTP 401 Unauthorized: Пошкоджений формат токена")
        }

        val role = parts[2]
        if (role != "ADMIN" && role != "USER") {
            throw SecurityException("HTTP 401 Unauthorized: Невідома роль у токені")
        }

        return role
    }

    /**
     * Допоміжний метод для мапінгу HttpException (якщо використовується реальний Retrofit-сервер).
     */
    fun mapHttpError(e: Throwable): String = when (e) {
        is HttpException -> when (e.code()) {
            401 -> "HTTP 401 Unauthorized: Токен відсутній або недійсний"
            403 -> "HTTP 403 Forbidden: Доступ заборонено для поточної ролі"
            else -> "HTTP ${e.code()}: Помилка запиту до сервера"
        }
        else -> e.localizedMessage ?: "Невідома помилка авторизації"
    }
}