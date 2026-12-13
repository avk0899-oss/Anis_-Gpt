package ai.anis.gpt

import android.os.Bundle
import android.content.Context
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray

private val Red = Color(0xFFE53935)
private val Dark = Color(0xFF202124)
private val LightBg = Color(0xFFF7F7F8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AnisApp()
            }
        }
    }
}

@Composable
fun AnisApp() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("anis_gpt_data", Context.MODE_PRIVATE)
    }

    var page by remember { mutableStateOf("Home") }
    var selectedPlan by remember {
        mutableStateOf(prefs.getString("plan", "Free") ?: "Free")
    }
    var userName by remember {
        mutableStateOf(prefs.getString("name", "ANIS GPT User") ?: "ANIS GPT User")
    }
    var userEmail by remember {
        mutableStateOf(prefs.getString("email", "") ?: "")
    }
    var selectedFile by remember { mutableStateOf("No file selected") }

    val history = remember {
        mutableStateListOf<String>().apply {
            val saved = prefs.getString("history", "[]") ?: "[]"
            try {
                val array = JSONArray(saved)
                for (i in 0 until array.length()) {
                    add(array.getString(i))
                }
            } catch (_: Exception) {
            }
        }
    }

    fun saveHistory() {
        val array = JSONArray()
        history.forEach { array.put(it) }
        prefs.edit().putString("history", array.toString()).apply()
    }

    fun addHistory(question: String) {
        history.add(0, question)
        while (history.size > 100) history.removeAt(history.lastIndex)
        saveHistory()
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedFile = uri.lastPathSegment ?: "Selected file"
            page = "Files"
        }
    }

    Scaffold(
        containerColor = LightBg,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val navItems = listOf("Home", "Chat", "History", "Plans", "Profile")
                navItems.forEach { item ->
                    NavigationBarItem(
                        selected = page == item,
                        onClick = { page = item },
                        icon = {
                            Text(
                                when (item) {
                                    "Home" -> "⌂"
                                    "Chat" -> "✉"
                                    "History" -> "◷"
                                    "Plans" -> "★"
                                    else -> "●"
                                },
                                fontSize = 19.sp
                            )
                        },
                        label = { Text(item) }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 18.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnisLogo()
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        "ANIS GPT",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Red
                    )
                    Text("Smarter. Faster. Better.", fontSize = 10.sp, color = Color.Gray)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    selectedPlan.uppercase(),
                    color = Red,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            when (page) {
                "Home" -> HomePage(
                    userName = userName,
                    selectedPlan = selectedPlan,
                    openPage = { page = it }
                )

                "Chat" -> ChatPage(
                    addHistory = { addHistory(it) }
                )

                "History" -> HistoryPage(
                    history = history,
                    deleteItem = {
                        history.remove(it)
                        saveHistory()
                    },
                    clearHistory = {
                        history.clear()
                        saveHistory()
                    }
                )

                "Search" -> SearchPage()

                "Research" -> ResearchPage()

                "Files" -> FilesPage(
                    selectedFile = selectedFile,
                    openPicker = { filePicker.launch("*/*") }
                )

                "Voice" -> VoicePage()

                "Images" -> ImagePage()

                "Plans" -> PlansPage(
                    selectedPlan = selectedPlan,
                    choosePlan = {
                        selectedPlan = it
                        prefs.edit().putString("plan", it).apply()
                    }
                )

                "Profile" -> ProfilePage(
                    userName = userName,
                    userEmail = userEmail,
                    selectedPlan = selectedPlan,
                    updateName = {
                        userName = it
                        prefs.edit().putString("name", it).apply()
                    },
                    updateEmail = {
                        userEmail = it
                        prefs.edit().putString("email", it).apply()
                    },
                    openPage = { page = it }
                )

                "Admin" -> AdminPage(
                    historyCount = history.size,
                    selectedPlan = selectedPlan
                )

                else -> HomePage(
                    userName = userName,
                    selectedPlan = selectedPlan,
                    openPage = { page = it }
                )
            }
        }
    }
}

@Composable
fun AnisLogo() {
    Box(
        modifier = Modifier
            .size(42.dp)
            .background(Red, RoundedCornerShape(13.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text("A", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun PageHeading(title: String, subtitle: String = "") {
    Column(Modifier.padding(bottom = 14.dp)) {
        Text(title, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Dark)
        if (subtitle.isNotBlank()) {
            Text(subtitle, color = Color.Gray, fontSize = 13.sp)
        }
    }
}

@Composable
fun HomePage(
    userName: String,
    selectedPlan: String,
    openPage: (String) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Text("Welcome back,", color = Color.Gray)
        Text(userName, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Red),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("Your AI Assistant", color = Color.White, fontSize = 22.sp,
                    fontWeight = FontWeight.Bold)
                Text(
                    "Ask anything. Get things done.",
                    color = Color.White
                )
                Spacer(Modifier.height(15.dp))
                Button(
                    onClick = { openPage("Chat") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Text("Start chatting", color = Red)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("AI Tools", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))

        val tools = listOf(
            "Chat" to "Ask questions and get AI answers",
            "Search" to "Web search demo",
            "Research" to "Deep research workspace",
            "Files" to "Select a document or image",
            "Voice" to "Voice assistant demo",
            "Images" to "AI image studio demo",
            "History" to "Your saved chat questions",
            "Plans" to "Free, Premium and Pro plans"
        )

        tools.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { tool ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = 10.dp)
                            .clickable { openPage(tool.first) },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(tool.first, fontWeight = FontWeight.Bold, color = Red)
                            Spacer(Modifier.height(5.dp))
                            Text(tool.second, fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(15.dp)) {
                Text("Current plan: $selectedPlan", fontWeight = FontWeight.Bold)
                Text("Manage your subscription and features.", color = Color.Gray)
                TextButton(onClick = { openPage("Plans") }) {
                    Text("View plans", color = Red)
                }
            }
        }
    }
}

@Composable
fun ChatPage(addHistory: (String) -> Unit) {
    var question by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<Pair<String, String>>() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        PageHeading("ANIS GPT Chat", "Your AI conversation")

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Text(
                        "Assalam-o-Alaikum! Main ANIS GPT demo hoon. Apna sawal likhein.",
                        color = Color.Gray
                    )
                }
            }
            items(messages) { message ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (message.first == "You") {
                            Color(0xFFFFEBEE)
                        } else {
                            Color.White
                        }
                    )
                ) {
                    Column(Modifier.padding(13.dp)) {
                        Text(message.first, color = Red, fontWeight = FontWeight.Bold)
                        Text(message.second)
                    }
                }
            }
        }

        OutlinedTextField(
            value = question,
            onValueChange = { question = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Message ANIS GPT...") },
            shape = RoundedCornerShape(15.dp),
            maxLines = 4
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val q = question.trim()
                if (q.isNotEmpty()) {
                    messages.add("You" to q)
                    addHistory(q)
                    messages.add(
                        "ANIS GPT" to
                            "Yeh demo response hai. Real AI jawab ke liye API backend connect karna hoga."
                    )
                    question = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Red)
        ) {
            Text("Send message")
        }
    }
}

@Composable
fun HistoryPage(
    history: List<String>,
    deleteItem: (String) -> Unit,
    clearHistory: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PageHeading("Chat History", "Saved questions on this device")
            Spacer(Modifier.weight(1f))
            TextButton(onClick = clearHistory) {
                Text("Clear all", color = Red)
            }
        }

        if (history.isEmpty()) {
            Text("Abhi koi history nahi hai.", color = Color.Gray)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(history) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item, modifier = Modifier.weight(1f))
                            TextButton(onClick = { deleteItem(item) }) {
                                Text("Delete", color = Red)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchPage() {
    var query by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        PageHeading("Live Web Search", "Search workspace demo")
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("What do you want to search?") }
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                result = if (query.isBlank()) {
                    "Pehle search query likhein."
                } else {
                    "Search demo: \"$query\"\n\nLive web results abhi connect nahi hain. Tavily ya doosra search API backend se connect karna hoga."
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Red)
        ) {
            Text("Search")
        }
        Spacer(Modifier.height(15.dp))
        if (result.isNotBlank()) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Text(result, Modifier.padding(15.dp))
            }
        }
    }
}

@Composable
fun ResearchPage() {
    var topic by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        PageHeading("Deep Research", "Research workspace demo")
        OutlinedTextField(
            value = topic,
            onValueChange = { topic = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter your research topic") },
            minLines = 3
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                result = if (topic.isBlank()) {
                    "Research topic likhein."
                } else {
                    "Research topic: $topic\n\nDemo mode: Real research, source verification aur citations ke liye research API backend connect karna hoga."
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Red)
        ) {
            Text("Start research")
        }
        Spacer(Modifier.height(15.dp))
        if (result.isNotBlank()) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Text(result, Modifier.padding(15.dp))
            }
        }
    }
}

@Composable
fun FilesPage(selectedFile: String, openPicker: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        PageHeading("File Analysis", "PDF, Word, TXT and images")
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("＋", fontSize = 40.sp, color = Red)
                Text("Upload a file", fontWeight = FontWeight.Bold)
                Text("Choose a file from your phone", color = Color.Gray)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = openPicker,
                    colors = ButtonDefaults.buttonColors(containerColor = Red)
                ) {
                    Text("Select file")
                }
                Spacer(Modifier.height(10.dp))
                Text("Selected: $selectedFile", fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(15.dp))
        Text(
            "Demo note: File select hoti hai, lekin document reading, OCR aur summary ke liye file-analysis backend add karna hoga.",
            color = Color.Gray
        )
    }
}

@Composable
fun VoicePage() {
    var status by remember { mutableStateOf("Voice demo ready") }

    Column(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PageHeading("Voice Assistant", "Speak with ANIS GPT")
        Spacer(Modifier.height(50.dp))
        Text("🎙", fontSize = 75.sp)
        Spacer(Modifier.height(20.dp))
        Text(status, color = Color.Gray)
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                status = "Voice feature demo hai. Microphone aur speech recognition abhi connect nahi."
            },
            colors = ButtonDefaults.buttonColors(containerColor = Red)
        ) {
            Text("Start voice")
        }
    }
}

@Composable
fun ImagePage() {
    var prompt by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        PageHeading("AI Image Studio", "Create images from text")
        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Describe the image you want...") },
            minLines = 3
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                status = if (prompt.isBlank()) {
                    "Pehle image description likhein."
                } else {
                    "Image generation demo hai. Image API connect hone ke baad image generate hogi."
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Red)
        ) {
            Text("Generate image")
        }
        if (status.isNotBlank()) {
            Spacer(Modifier.height(15.dp))
            Text(status, color = Color.Gray)
        }
    }
}

@Composable
fun PlansPage(
    selectedPlan: String,
    choosePlan: (String) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        PageHeading("Choose Your Plan", "Upgrade your AI experience")

        PlanCard(
            name = "Free",
            price = "$0",
            details = listOf(
                "5 AI messages per day",
                "Basic AI chat",
                "Ads supported"
            ),
            selected = selectedPlan == "Free",
            onSelect = { choosePlan("Free") }
        )

        PlanCard(
            name = "Premium",
            price = "$4.99 / month",
            details = listOf(
                "100 AI messages per day",
                "Advanced AI access",
                "Deep Research",
                "Document analysis",
                "No ads"
            ),
            selected = selectedPlan == "Premium",
            onSelect = { choosePlan("Premium") }
        )

        PlanCard(
            name = "Pro",
            price = "$9.99 / month",
            details = listOf(
                "300 AI messages per day",
                "Advanced AI access",
                "Deep Research and document analysis",
                "Priority access",
                "No ads"
            ),
            selected = selectedPlan == "Pro",
            onSelect = { choosePlan("Pro") }
        )

        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))) {
            Text(
                "DEMO ONLY: Plan select karne se abhi payment nahi hoti. Real subscription ke liye Google Play Billing aur secure payment verification backend zaroori hai. Prices final nahi hain.",
                Modifier.padding(14.dp),
                color = Color(0xFF795548),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun PlanCard(
    name: String,
    price: String,
    details: List<String>,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 13.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(0xFFFFEBEE) else Color.White
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(17.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text(price, color = Red, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            details.forEach {
                Text("✓  $it", modifier = Modifier.padding(vertical = 3.dp))
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onSelect,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selected) Color.DarkGray else Red
                )
            ) {
                Text(if (selected) "Selected (Demo)" else "Select $name")
            }
        }
    }
}

@Composable
fun ProfilePage(
    userName: String,
    userEmail: String,
    selectedPlan: String,
    updateName: (String) -> Unit,
    updateEmail: (String) -> Unit,
    openPage: (String) -> Unit
) {
    var name by remember(userName) { mutableStateOf(userName) }
    var email by remember(userEmail) { mutableStateOf(userEmail) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        PageHeading("My Profile", "Account settings")
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Name")
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text("Email")
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        updateName(name)
                        updateEmail(email)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Red)
                ) {
                    Text("Save profile")
                }
            }
        }

        Spacer(Modifier.height(15.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Current plan: $selectedPlan", fontWeight = FontWeight.Bold)
                TextButton(onClick = { openPage("Plans") }) {
                    Text("Manage plans", color = Red)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = { openPage("Admin") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Admin Dashboard (Demo)")
        }

        Text(
            "This is a local demo profile. Real login, account security and admin permissions are not connected.",
            color = Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
fun AdminPage(historyCount: Int, selectedPlan: String) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        PageHeading("Admin Dashboard", "Local demo statistics")

        AdminStat("Saved questions", historyCount.toString())
        AdminStat("Selected plan", selectedPlan)
        AdminStat("App status", "Demo mode")
        AdminStat("Payment verification", "Not connected")
        AdminStat("API services", "Not connected")

        Spacer(Modifier.height(15.dp))
        Text(
            "Security notice: Yeh public demo admin screen hai. Isay real users, payments ya account management ke liye secure admin panel na samjhein. Real admin access server-side authentication se control hoga.",
            color = Color.Gray,
            fontSize = 12.sp
        )
    }
}

@Composable
fun AdminStat(title: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, color = Color.Gray, modifier = Modifier.weight(1f))
            Text(value, fontWeight = FontWeight.Bold, color = Red)
        }
    }
}
