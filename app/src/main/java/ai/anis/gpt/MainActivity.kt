
package ai.anis.gpt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Red = Color(0xFFE31837)
private val Dark = Color(0xFF202124)
private val Muted = Color(0xFF777777)
private val Light = Color(0xFFF7F7F8)
private val BorderColor = Color(0xFFE8E8E8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Red,
                    background = Color.White,
                    surface = Color.White
                )
            ) {
                AnisApp()
            }
        }
    }
}

data class ChatMessage(
    val message: String,
    val fromUser: Boolean
)

@Composable
fun AnisApp() {
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(2000)
        showSplash = false
    }

    if (showSplash) {
        SplashScreen()
    } else {
        MainScreen()
    }
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AnisLogo(110)
            Spacer(Modifier.height(18.dp))
            Row {
                Text(
                    "ANIS ",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dark
                )
                Text(
                    "GPT",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Red
                )
            }
            Text(
                "Smarter AI. Greater Possibilities.",
                color = Muted,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(35.dp))
            CircularProgressIndicator(
                color = Red,
                strokeWidth = 3.dp,
                modifier = Modifier.size(27.dp)
            )
        }
    }
}

@Composable
fun AnisLogo(size: Int = 42) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(Red, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "A",
            color = Color.White,
            fontSize = (size * 0.62f).sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun MainScreen() {
    var currentPage by remember { mutableStateOf("Chat") }
    var selectedPlan by remember { mutableStateOf("Free") }
    var profileName by remember { mutableStateOf("ANIS GPT User") }
    var profileEmail by remember { mutableStateOf("user@example.com") }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopBar(
                page = currentPage,
                onMenu = { currentPage = "More" }
            )
        },
        bottomBar = {
            BottomNavigationBar(
                selected = currentPage,
                onSelect = { currentPage = it }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (currentPage) {
                "Chat" -> ChatPage(
                    onOpen = { currentPage = it }
                )
                "History" -> HistoryPage()
                "Search" -> SearchPage()
                "Plans" -> PlansPage(
                    selectedPlan = selectedPlan,
                    onSelect = { selectedPlan = it }
                )
                "Profile" -> ProfilePage(
                    name = profileName,
                    onNameChange = { profileName = it },
                    email = profileEmail,
                    onEmailChange = { profileEmail = it },
                    onOpen = { currentPage = it }
                )
                "Research" -> ResearchPage()
                "Files" -> FilesPage()
                "Voice" -> VoicePage()
                "Images" -> ImagesPage()
                "Admin" -> AdminPage()
                "More" -> MorePage(
                    onOpen = { currentPage = it }
                )
                "About" -> AboutPage()
                else -> ChatPage(
                    onOpen = { currentPage = it }
                )
            }
        }
    }
}

@Composable
fun TopBar(
    page: String,
    onMenu: () -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "☰",
                fontSize = 23.sp,
                color = Dark,
                modifier = Modifier.clickable { onMenu() }
            )
            Spacer(Modifier.width(17.dp))
            AnisLogo(34)
            Spacer(Modifier.width(9.dp))
            Row {
                Text(
                    "ANIS ",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dark
                )
                Text(
                    "GPT",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = Red
                )
            }
            Spacer(Modifier.weight(1f))
            Text("♛", color = Red, fontSize = 24.sp)
        }
    }
}

@Composable
fun BottomNavigationBar(
    selected: String,
    onSelect: (String) -> Unit
) {
    val items = listOf(
        "Chat" to "⌂",
        "History" to "◷",
        "Search" to "⌕",
        "Plans" to "♛",
        "Profile" to "♙"
    )

    Surface(
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(62.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val active = selected == item.first
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelect(item.first) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        item.second,
                        color = if (active) Red else Muted,
                        fontSize = 23.sp
                    )
                    Text(
                        item.first,
                        color = if (active) Red else Muted,
                        fontSize = 10.sp,
                        fontWeight = if (active) FontWeight.Bold
                        else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun ChatPage(onOpen: (String) -> Unit) {
    var input by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(
            listOf<ChatMessage>()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        if (messages.isEmpty()) {
            Spacer(Modifier.weight(1f))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnisLogo(72)
                Spacer(Modifier.height(15.dp))
                Text(
                    "Welcome to ANIS GPT!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dark
                )
                Text(
                    "How can I help you today?",
                    fontSize = 15.sp,
                    color = Muted
                )
                Spacer(Modifier.height(25.dp))
                FeatureSuggestions(onOpen)
            }
            Spacer(Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 15.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(messages) { message ->
                    MessageBubble(message)
                }
            }
        }

        ChatComposer(
            value = input,
            onValueChange = { input = it },
            onSend = {
                if (input.isNotBlank()) {
                    val question = input.trim()
                    messages = messages + ChatMessage(question, true)
                    messages = messages + ChatMessage(
                        "This is the ANIS GPT demo. Connect the AI API to receive real answers.",
                        false
                    )
                    input = ""
                }
            },
            onFiles = { onOpen("Files") },
            onVoice = { onOpen("Voice") }
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun FeatureSuggestions(onOpen: (String) -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SuggestionCard(
                "⌕", "Web Search",
                Modifier.weight(1f)
            ) { onOpen("Search") }

            SuggestionCard(
                "▤", "Deep Research",
                Modifier.weight(1f)
            ) { onOpen("Research") }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SuggestionCard(
                "▣", "Upload Files",
                Modifier.weight(1f)
            ) { onOpen("Files") }

            SuggestionCard(
                "✧", "AI Images",
                Modifier.weight(1f)
            ) { onOpen("Images") }
        }
    }
}

@Composable
fun SuggestionCard(
    icon: String,
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(70.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                icon,
                fontSize = 25.sp,
                color = Red
            )
            Spacer(Modifier.width(8.dp))
            Text(
                title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Dark
            )
        }
    }
}

@Composable
fun MessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) {
            Arrangement.End
        } else {
            Arrangement.Start
        },
        verticalAlignment = Alignment.Top
    ) {
        if (!message.fromUser) {
            AnisLogo(30)
            Spacer(Modifier.width(8.dp))
        }

        Surface(
            color = if (message.fromUser) {
                Color(0xFFF0F0F0)
            } else {
                Color.White
            },
            shape = RoundedCornerShape(18.dp),
            border = if (message.fromUser) null else {
                BorderStroke(1.dp, BorderColor)
            },
            modifier = Modifier.widthIn(max = 285.dp)
        ) {
            Text(
                message.message,
                modifier = Modifier.padding(13.dp),
                fontSize = 15.sp,
                color = Dark
            )
        }
    }
}

@Composable
fun ChatComposer(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    onFiles: () -> Unit,
    onVoice: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFDADCE0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(
                horizontal = 12.dp,
                vertical = 6.dp
            )
        ) {
            TextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = {
                    Text(
                        "Message ANIS GPT...",
                        color = Muted
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 1,
                maxLines = 4,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onFiles) {
                    Text("＋ Attach", color = Dark)
                }
                TextButton(onClick = onVoice) {
                    Text("🎙", color = Dark)
                }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = onSend,
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(42.dp)
                ) {
                    Text("↑", fontSize = 23.sp)
                }
            }
        }
    }
}

@Composable
fun HistoryPage() {
    var history by remember {
        mutableStateOf(
            listOf(
                "What is Artificial Intelligence?",
                "Explain how solar energy works",
                "Write a professional email",
                "Tell me about Android development"
            )
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        PageHeading(
            "Chat History",
            "Your conversations"
        )
        Spacer(Modifier.height(18.dp))

        if (history.isEmpty()) {
            EmptyMessage("No conversations yet.")
        }

        history.forEach { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Light
                )
            ) {
                Row(
                    modifier = Modifier.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("▤", color = Red, fontSize = 22.sp)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        item,
                        modifier = Modifier.weight(1f),
                        fontSize = 14.sp
                    )
                    Text(
                        "✕",
                        color = Red,
                        modifier = Modifier.clickable {
                            history = history - item
                        }
                    )
                }
            }
        }

        OutlinedButton(
            onClick = { history = emptyList() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Clear History", color = Red)
        }
    }
}

@Composable
fun SearchPage() {
    var query by remember { mutableStateOf("") }
    var searched by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        PageHeading(
            "Web Search",
            "Search the web with ANIS GPT"
        )
        Spacer(Modifier.height(22.dp))

        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                searched = false
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("What do you want to search?")
            },
            shape = RoundedCornerShape(18.dp),
            leadingIcon = {
                Text("⌕", fontSize = 24.sp)
            }
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                searched = query.isNotBlank()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp)
        ) {
            Text("⌕ Search")
        }

        Spacer(Modifier.height(28.dp))

        if (searched) {
            InfoCard(
                "Search demo",
                "Your search request is ready: $query\n\nConnect a search API to retrieve live web results."
            )
        } else {
            EmptyMessage("Search smarter with ANIS GPT")
        }
    }
}

@Composable
fun ResearchPage() {
    var topic by remember { mutableStateOf("") }
    var started by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        PageHeading(
            "Deep Research",
            "Research any topic in depth"
        )
        Spacer(Modifier.height(22.dp))

        OutlinedTextField(
            value = topic,
            onValueChange = {
                topic = it
                started = false
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            placeholder = {
                Text("Enter your research topic...")
            },
            shape = RoundedCornerShape(15.dp)
        )

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = {
                started = topic.isNotBlank()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp)
        ) {
            Text("⌕ Start Research")
        }

        Spacer(Modifier.height(22.dp))

        if (started) {
            InfoCard(
                "Research demo",
                "Topic received: $topic\n\nConnect the research API to generate a detailed report with sources and citations."
            )
        } else {
            EmptyMessage("Get detailed research with sources")
        }
    }
}

@Composable
fun FilesPage() {
    var selectedFile by remember {
        mutableStateOf("No file selected")
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedFile = uri.lastPathSegment ?: "File selected"
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        PageHeading(
            "Files",
            "Upload documents and images"
        )
        Spacer(Modifier.height(24.dp))

        InfoCard(
            "Supported files",
            "Choose a PDF, Word document, TXT file or image from your phone."
        )

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = {
                launcher.launch("*/*")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("＋ Choose a File")
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Selected: $selectedFile",
            color = Muted
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Document reading and questions require document-processing API integration.",
            color = Muted,
            fontSize = 13.sp
        )
    }
}

@Composable
fun VoicePage() {
    var listening by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PageHeading(
            "Voice Assistant",
            "Talk with ANIS GPT"
        )

        Spacer(Modifier.height(45.dp))

        Surface(
            color = Color(0xFFFFE9EB),
            shape = CircleShape,
            modifier = Modifier
                .size(120.dp)
                .clickable {
                    listening = !listening
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("🎙", fontSize = 48.sp)
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            if (listening) "Voice demo selected"
            else "Tap the microphone",
            color = Dark,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(10.dp))

        Text(
            "Speech recognition and spoken AI replies require voice integration.",
            color = Muted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ImagesPage() {
    var prompt by remember { mutableStateOf("") }
    var requested by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        PageHeading(
            "AI Images",
            "Create images from your ideas"
        )
        Spacer(Modifier.height(22.dp))

        OutlinedTextField(
            value = prompt,
            onValueChange = {
                prompt = it
                requested = false
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            placeholder = {
                Text("Describe the image you want...")
            },
            shape = RoundedCornerShape(15.dp)
        )

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = {
                requested = prompt.isNotBlank()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("✧ Generate Image")
        }

        if (requested) {
            Spacer(Modifier.height(16.dp))
            InfoCard(
                "Image demo",
                "Your prompt is ready. Connect an image-generation service to create the image."
            )
        }
    }
}

@Composable
fun PlansPage(
    selectedPlan: String,
    onSelect: (String) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        PageHeading(
            "Choose Your Plan",
            "Upgrade your AI experience"
        )
        Spacer(Modifier.height(14.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PlanCard(
                    "Free",
                    "$0",
                    "Forever",
                    listOf(
                        "5 AI messages per day",
                        "Basic AI chat",
                        "Ads supported"
                    ),
                    selectedPlan == "Free"
                ) {
                    onSelect("Free")
                }
            }

            item {
                PlanCard(
                    "Premium",
                    "$4.99",
                    "month",
                    listOf(
                        "100 AI messages per day",
                        "Advanced features",
                        "Deep Research",
                        "No ads"
                    ),
                    selectedPlan == "Premium"
                ) {
                    onSelect("Premium")
                }
            }

            item {
                PlanCard(
                    "Pro",
                    "$9.99",
                    "month",
                    listOf(
                        "300 AI messages per day",
                        "Full features",
                        "Priority access",
                        "No ads"
                    ),
                    selectedPlan == "Pro"
                ) {
                    onSelect("Pro")
                }
            }

            item {
                Text(
                    "Demo only: selecting a plan does not charge money or activate paid services. Real subscriptions require secure payment verification.",
                    fontSize = 12.sp,
                    color = Muted,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun PlanCard(
    name: String,
    price: String,
    period: String,
    features: List<String>,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                Color(0xFFFFF5F5)
            } else {
                Color.White
            }
        ),
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) Red else BorderColor
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    name,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
                if (name == "Premium") {
                    Text(
                        "POPULAR",
                        color = Red,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(5.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    price,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    "/ $period",
                    color = Muted,
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            features.forEach {
                Text(
                    "✓  $it",
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onSelect,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Red
                )
            ) {
                Text(
                    if (selected) "Current Demo Plan"
                    else "Select $name"
                )
            }
        }
    }
}

@Composable
fun ProfilePage(
    name: String,
    onNameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    onOpen: (String) -> Unit
) {
    var editing by remember {
        mutableStateOf(false)
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        PageHeading(
            "My Profile",
            "Manage your account"
        )
        Spacer(Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnisLogo(76)
            Spacer(Modifier.height(12.dp))
            Text(
                name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                email,
                color = Muted,
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(25.dp))

        if (editing) {
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                )
            )

            Button(
                onClick = { editing = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Profile")
            }
        } else {
            ProfileRow("Edit Profile", "›") {
                editing = true
            }
            ProfileRow("Manage Plans", "›") {
                onOpen("Plans")
            }
            ProfileRow("Chat History", "›") {
                onOpen("History")
            }
            ProfileRow("Files", "›") {
                onOpen("Files")
            }
            ProfileRow("Admin Demo", "›") {
                onOpen("Admin")
            }
            ProfileRow("About ANIS GPT", "›") {
                onOpen("About")
            }
        }
    }
}

@Composable
fun ProfileRow(
    title: String,
    symbol: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            modifier = Modifier.weight(1f),
            fontSize = 15.sp
        )
        Text(
            symbol,
            color = Red,
            fontSize = 23.sp
        )
    }
    HorizontalDivider(color = BorderColor)
}

@Composable
fun MorePage(onOpen: (String) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        PageHeading(
            "More Features",
            "Explore ANIS GPT"
        )
        Spacer(Modifier.height(18.dp))

        ProfileRow("Deep Research", "›") {
            onOpen("Research")
        }
        ProfileRow("Upload Files", "›") {
            onOpen("Files")
        }
        ProfileRow("Voice Assistant", "›") {
            onOpen("Voice")
        }
        ProfileRow("AI Images", "›") {
            onOpen("Images")
        }
        ProfileRow("Admin Dashboard", "›") {
            onOpen("Admin")
        }
        ProfileRow("About ANIS GPT", "›") {
            onOpen("About")
        }
    }
}

@Composable
fun AdminPage() {
    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        PageHeading(
            "Admin Dashboard",
            "Demo overview"
        )
        Spacer(Modifier.height(18.dp))

        InfoCard(
            "Users",
            "User management preview"
        )
        InfoCard(
            "Subscriptions",
            "Free, Premium and Pro plan overview"
        )
        InfoCard(
            "Usage",
            "AI usage statistics preview"
        )

        Text(
            "This is a local demo screen, not a secure live admin system.",
            color = Muted,
            fontSize = 12.sp
        )
    }
}

@Composable
fun AboutPage() {
    Column(
        Modifier
            .fillMaxSize()
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(35.dp))
        AnisLogo(85)
        Spacer(Modifier.height(16.dp))
        Text(
            "ANIS GPT",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Smarter AI. Greater Possibilities.",
            color = Muted
        )
        Spacer(Modifier.height(25.dp))
        InfoCard(
            "About",
            "ANIS GPT is an AI assistant demo designed to bring chat, search, research and creative tools together."
        )
        InfoCard(
            "Version",
            "ANIS GPT Demo 1.0"
        )
    }
}

@Composable
fun InfoCard(
    title: String,
    description: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = Light
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Dark
            )
            Spacer(Modifier.height(6.dp))
            Text(
                description,
                color = Muted,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun PageHeading(
    title: String,
    subtitle: String
) {
    Column {
        Text(
            title,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = Dark
        )
        Spacer(Modifier.height(4.dp))
        Text(
            subtitle,
            fontSize = 13.sp,
            color = Muted
        )
    }
}

@Composable
fun EmptyMessage(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 35.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = Muted,
            textAlign = TextAlign.Center,
            fontSize = 14.sp
        )
    }
}
