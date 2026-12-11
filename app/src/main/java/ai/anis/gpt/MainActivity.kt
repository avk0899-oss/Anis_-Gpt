
package ai.anis.gpt

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
private val Background = Color(0xFFF7F7F8)
private val Dark = Color(0xFF202123)

data class ChatMessage(
    val text: String,
    val isUser: Boolean
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AnisGPT()
            }
        }
    }
}

@Composable
fun AnisGPT() {
    val messages = remember {
        mutableStateListOf<ChatMessage>()
    }
    var question by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, loading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    fun sendMessage() {
        val text = question.trim()
        if (text.isEmpty() || loading) return

        messages.add(ChatMessage(text, true))
        question = ""
        loading = true

        Thread {
            var answer: String

            try {
                val connection = URL(
                    "https://anis-gpt-api.avk0899.workers.dev/"
                ).openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.connectTimeout = 20000
                connection.readTimeout = 60000
                connection.doOutput = true
                connection.setRequestProperty(
                    "Content-Type", "application/json"
                )

                val body = JSONObject()
                    .put("message", text)
                    .toString()

                connection.outputStream.use {
                    it.write(body.toByteArray(Charsets.UTF_8))
                }

                val status = connection.responseCode
                val stream = if (status in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val result = stream.bufferedReader().use {
                    it.readText()
                }

                val json = JSONObject(result)

                answer = if (status in 200..299) {
                    json.optString("reply", "Koi jawab nahi mila.")
                } else {
                    "API Error: " +
                        json.optString("error", "Request failed")
                }

                connection.disconnect()

            } catch (e: Exception) {
                answer = "Connection error: ${
                    e.message ?: "Please try again."
                }"
            }

            Handler(Looper.getMainLooper()).post {
                messages.add(ChatMessage(answer, false))
                loading = false
            }
        }.start()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(Red, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("A", color = Color.White, fontSize = 22.sp,
                    fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text("ANIS GPT", fontSize = 19.sp,
                    fontWeight = FontWeight.Bold, color = Dark)
                Text("AI Assistant", fontSize = 12.sp,
                    color = Color.Gray)
            }

            TextButton(onClick = {
                if (!loading) messages.clear()
            }) {
                Text("New chat", color = Red)
            }
        }

        HorizontalDivider(color = Color(0xFFEAEAEA))

        if (messages.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Red, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("A", color = Color.White,
                        fontSize = 34.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    "How can I help you today?",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dark
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Ask anything. ANIS GPT is ready to help.",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                state = listState,
                contentPadding = PaddingValues(
                    horizontal = 14.dp,
                    vertical = 18.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(messages) { message ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (message.isUser)
                            Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (message.isUser)
                                Color(0xFFECECEC) else Color.White,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.widthIn(max = 310.dp)
                        ) {
                            Text(
                                message.text,
                                modifier = Modifier.padding(14.dp),
                                color = Dark,
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }

                if (loading) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Red,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("ANIS GPT is thinking...",
                                color = Color.Gray, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        Surface(
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = question,
                    onValueChange = { question = it },
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            Background,
                            RoundedCornerShape(24.dp)
                        )
                        .padding(horizontal = 17.dp, vertical = 14.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = Dark,
                        fontSize = 15.sp
                    ),
                    singleLine = false,
                    maxLines = 4,
                    decorationBox = { innerTextField ->
                        Box {
                            if (question.isEmpty()) {
                                Text(
                                    "Message ANIS GPT...",
                                    color = Color.Gray,
                                    fontSize = 15.sp
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                Spacer(Modifier.width(9.dp))

                Button(
                    onClick = { sendMessage() },
                    enabled = question.isNotBlank() && !loading,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Red
                    ),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Text("↑", fontSize = 25.sp, color = Color.White)
                }
            }
        }
    }
}
