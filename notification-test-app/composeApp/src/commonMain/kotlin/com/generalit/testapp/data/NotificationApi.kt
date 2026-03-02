package com.generalit.testapp.data

import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class NotificationApi(private val baseUrl: String) {

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
            })
        }
    }

    suspend fun registerDevice(userId: String, token: String, platform: String): Result<String> {
        return try {
            val response: HttpResponse = client.post("$baseUrl/api/v1/devices") {
                contentType(ContentType.Application.Json)
                setBody("""{"userId":"$userId","token":"$token","platform":"$platform"}""")
            }
            Result.success(response.bodyAsText())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
