
package ai.anis.gpt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val Red = Color(0xFFE53935)
private val Background = Color(0xFFF8F8FA)
private val Ink = Color(0xFF202124)

data class ChatMessage(val text: String, val isUser: Boolean)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { AnisGPT() } }
    }
}

@Composable
fun AnisGPT() {
    var input by remember { mutableStateOf("") }
    var researchMode by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }

    val messages = remember {
        mutableStateListOf(
            ChatMessage("Assalam-o-Alaikum! Main ANIS GPT hoon. Aaj main aapki kya madad kar sakta hoon?", false)
        )
    }

    Column(Modifier.fillMaxSize().background(Background)) {
        Row(
            Modifier.fillMaxWidth().background(Color.White).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(42.dp).background(Red, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("A", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("ANIS GPT", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("Your AI Assistant", fontSize = 12.sp, color = Color.Gray)
            }
            TextButton(onClick = {
                messages.clear()
                messages.add(ChatMessage("Nayi conversation shuru karein.", false))
            }) { Text("New Chat", color = Red) }
        }

        HorizontalDivider(color = Color.LightGray)

        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = !researchMode, onClick = { researchMode = false }, label = { Text("AI Chat") })
            FilterChip(selected = researchMode, onClick = { researchMode = true }, label = { Text("Deep Research") })
        }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(messages) { message ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (message.isUser) Red else Color.White,
                        shape = RoundedCornerShape(18.dp),
                        shadowElevation = 1.dp,
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Text(
                            message.text,
                            Modifier.padding(14.dp),
                            color = if (message.isUser) Color.White else Ink,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        Surface(color = Color.White, shadowElevation = 8.dp) {
            Column(Modifier.padding(12.dp)) {
                Text(
                    if (loading) "ANIS GPT jawab tayyar kar raha hai..." else "Ask ANIS GPT anything",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicTextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier.weight(1f).padding(12.dp),
                        textStyle = LocalTextStyle.current.copy(color = Ink, fontSize = 15.sp),
                        decorationBox = { inner ->
                            if (input.isEmpty()) Text("Message ANIS GPT...", color = Color.Gray)
                            inner()
                        }
                    )
                    Button(
                        enabled = !loading,
                        onClick = {
                            val question = input.trim()
                            if (question.isNotEmpty()) {
                                messages.add(ChatMessage(question, true))
                                input = ""
                                loading = true

                                Thread {
                                    var answer = ""
                                    try {
                                        val connection = URL("https://anis-gpt-api.avk0899.workers.dev/")
                                            .openConnection() as HttpURLConnection

                                        connection.requestMethod = "POST"
                                        connection.setRequestProperty("Content-Type", "application/json")
                                        connection.connectTimeout = 20000
                                        connection.readTimeout = 60000
                                        connection.doOutput = true

                                        val body = JSONObject().put("message", question).toString()
                                        connection.outputStream.use {
                                            it.write(body.toByteArray(Charsets.UTF_8))
                                        }

                                        val status = connection.responseCode
                                        val stream = if (status in 200..299) {
                                            connection.inputStream
                                        } else {
                                            connection.errorStream
                                        }

                                        val result = stream.bufferedReader().use { it.readText() }
                                        val json = JSONObject(result)

                                        answer = if (status in 200..299) {
                                            json.optString("reply", "Koi jawab nahi mila.")
                                        } else {
                                            "API Error: " + json.optString("error", "Request failed")
                                        }

                                        connection.disconnect()
                                    } catch (e: Exception) {
                                        answer = "Connection error: ${e.message ?: "Please try again."}"
                                    }

                                    runOnUiThread {
                                        messages.add(ChatMessage(answer, false))
                                        loading = false
                                    }
                                }.start()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Red),
                        shape = CircleShape
                    ) {
                        Text("Send")
                    }
                }
            }
        }
    }
}
