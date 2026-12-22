package com.example.batterystorage.battery

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.util.concurrent.atomic.AtomicInteger

/**
 * Локальний мок-інтерсептор для OkHttpClient.
 *
 * Імітує відповіді сервера без запуску зовнішнього бекенду:
 * - `GET /battery/status`: перші 2 запити повертають `503` (для перевірки retry), 3-й — `200 OK`.
 * - `GET /battery/error/{code}`: повертає відповідний HTTP-код (`400`, `403`, `404`, `500`, `503`).
 */
class MockInterceptor(
    private val failFirstStatusAttempts: Int = 2
) : Interceptor {

    private val statusAttemptCounter = AtomicInteger(0)
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath

        return when {
            path.endsWith("battery/status") -> handleStatusRequest(request)
            path.contains("battery/error/") -> handleErrorRequest(request, path)
            else -> jsonResponse(
                request = request,
                code = 404,
                body = """{"msg":"Endpoint not found: $path"}"""
            )
        }
    }

    private fun handleStatusRequest(request: okhttp3.Request): Response {
        val attempt = statusAttemptCounter.incrementAndGet()
        if (attempt <= failFirstStatusAttempts) {
            return jsonResponse(
                request = request,
                code = 503,
                body = """{"msg":"Temporary Battery Storage outage (attempt $attempt)"}"""
            )
        }

        val payload = """
            {
              "timestamp": "2026-12-20T16:50:00Z",
              "stateOfChargePercent": 84,
              "availableCapacityMwh": 12.5,
              "status": "Charging / Grid Ready"
            }
        """.trimIndent()

        return jsonResponse(request = request, code = 200, body = payload)
    }

    private fun handleErrorRequest(request: okhttp3.Request, path: String): Response {
        val code = path.substringAfterLast("/").toIntOrNull() ?: 400
        return jsonResponse(
            request = request,
            code = code,
            body = """{"msg":"Simulated HTTP error $code"}"""
        )
    }

    private fun jsonResponse(
        request: okhttp3.Request,
        code: Int,
        body: String
    ): Response {
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(httpMessageForCode(code))
            .addHeader("Content-Type", "application/json; charset=utf-8")
            .body(body.toResponseBody(jsonMediaType))
            .build()
    }

    private fun httpMessageForCode(code: Int): String = when (code) {
        200 -> "OK"
        400 -> "Bad Request"
        403 -> "Forbidden"
        404 -> "Not Found"
        500 -> "Internal Server Error"
        503 -> "Service Unavailable"
        else -> "HTTP Error"
    }
}