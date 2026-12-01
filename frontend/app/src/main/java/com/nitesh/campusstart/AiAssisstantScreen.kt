
package com.nitesh.campusstart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val BASE_URL = "http://10.0.2.2:5000"
//private const val BASE_URL = "http://192.168.0.176:5000"

data class ChatMessage(
    val text: String,
    val isUser: Boolean
)

@Composable
fun AiAssistantScreen() {

    var question by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                "Hello! I'm your CampusStart AI Assistant. Ask me anything about starting university life!",
                false
            )
        )
    }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FB))
            .padding(16.dp)
    ) {

        Text(
            text = "CampusStart AI Assistant",
            style = MaterialTheme.typography.headlineSmall,
            color = Color(0xFF172554)
        )

        Text(
            text = "Your personal guide to university life",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            items(messages) { message ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (message.isUser)
                        Arrangement.End else Arrangement.Start
                ) {

                    Card(
                        modifier = Modifier.widthIn(max = 300.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (message.isUser)
                                Color(0xFF2563EB)
                            else Color.White
                        )
                    ) {

                        Text(
                            text = message.text,
                            modifier = Modifier.padding(14.dp),
                            color = if (message.isUser)
                                Color.White else Color.Black
                        )
                    }
                }
            }
        }

        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(28.dp)
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            OutlinedTextField(
                value = question,
                onValueChange = { question = it },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text("Ask your question...")
                },
                enabled = !loading,
                maxLines = 3
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {

                    val userQuestion = question.trim()

                    if (userQuestion.isNotEmpty() && !loading) {

                        messages.add(
                            ChatMessage(userQuestion, true)
                        )

                        question = ""
                        loading = true

                        scope.launch {

                            try {

                                val answer = withContext(Dispatchers.IO) {

                                    val connection = URL(
                                        "$BASE_URL/api/chat"
                                    ).openConnection() as HttpURLConnection

                                    try {
                                        connection.requestMethod = "POST"
                                        connection.connectTimeout = 15000
                                        connection.readTimeout = 60000
                                        connection.doOutput = true

                                        connection.setRequestProperty(
                                            "Content-Type",
                                            "application/json"
                                        )

                                        val requestBody = JSONObject()
                                            .put("question", userQuestion)
                                            .toString()

                                        connection.outputStream.use {
                                            it.write(
                                                requestBody.toByteArray(
                                                    Charsets.UTF_8
                                                )
                                            )
                                        }

                                        val status = connection.responseCode

                                        val responseText =
                                            if (status in 200..299) {
                                                connection.inputStream
                                            } else {
                                                connection.errorStream
                                            }?.bufferedReader()?.use {
                                                it.readText()
                                            } ?: ""

                                        val json = JSONObject(responseText)

                                        if (status !in 200..299) {
                                            throw Exception(
                                                json.optString(
                                                    "error",
                                                    "Server error: $status"
                                                )
                                            )
                                        }

                                        json.optString(
                                            "answer",
                                            "Sorry, no answer received."
                                        )

                                    } finally {
                                        connection.disconnect()
                                    }
                                }

                                messages.add(
                                    ChatMessage(answer, false)
                                )

                            } catch (e: Exception) {

                                messages.add(
                                    ChatMessage(
                                        "Unable to connect to AI: ${e.message ?: "Please try again."}",
                                        false
                                    )
                                )

                            } finally {
                                loading = false
                            }
                        }
                    }
                },
                enabled = !loading && question.isNotBlank()
            ) {
                Text("Send")
            }
        }
    }
}
