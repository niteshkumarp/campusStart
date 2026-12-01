
package com.nitesh.campusstart.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object AuthRepository {

    private const val BASE_URL =
        "http://10.0.2.2:5000/api/auth"

    suspend fun register(
        fullName: String,
        studentId: String,
        email: String,
        course: String,
        semester: Int,
        password: String
    ): JSONObject {

        val body = JSONObject().apply {
            put("fullName", fullName)
            put("studentId", studentId)
            put("email", email)
            put("course", course)
            put("semester", semester)
            put("password", password)
        }

        return request("/register", "POST", body)
    }

    suspend fun login(
        identifier: String,
        password: String
    ): JSONObject {

        val body = JSONObject().apply {
            put("identifier", identifier)
            put("password", password)
        }

        return request("/login", "POST", body)
    }

    suspend fun getProfile(token: String): JSONObject {

        return request(
            "/profile",
            "GET",
            token = token
        )
    }

    private suspend fun request(
        endpoint: String,
        method: String,
        body: JSONObject? = null,
        token: String? = null
    ): JSONObject = withContext(Dispatchers.IO) {

        val connection = URL(BASE_URL + endpoint)
            .openConnection() as HttpURLConnection

        try {
            connection.requestMethod = method
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            token?.let {
                connection.setRequestProperty(
                    "Authorization",
                    "Bearer $it"
                )
            }

            if (body != null) {
                connection.doOutput = true

                connection.outputStream.bufferedWriter().use {
                    it.write(body.toString())
                }
            }

            val statusCode = connection.responseCode

            val stream = if (statusCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val responseText = stream
                ?.bufferedReader()
                ?.use { it.readText() } ?: "{}"

            val response = JSONObject(responseText)

            if (statusCode !in 200..299) {
                throw Exception(
                    response.optString(
                        "message",
                        "Something went wrong."
                    )
                )
            }

            response

        } finally {
            connection.disconnect()
        }
    }
}
