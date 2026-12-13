the ANIS GPT demo. Connect the AI API to receive real AI answers.",
                            false
                        )
                    )
                    input = ""
                }
            },
            onFiles = { onOpen("Files") },
            onVoice = { onOpen("Voice") }
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun FeatureSuggestions(onOpen: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SuggestionCard("⌕", "Web Search") { onOpen("Search") }
            SuggestionCard("▤", "Deep Research") { onOpen("Research") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SuggestionCard("▣", "Upload Files") { onOpen("Files") }
            SuggestionCard("✧", "AI Images") { onOpen("Images") }
        }
    }
}

@Composable
fun SuggestionCard(
    icon: String,
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .weight(1f)
            .height(66.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Color(0xFFE7E7E7)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, fontSize = 25.sp, color = Red)
            Spacer(Modifier.width(8.dp))
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun MessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!message.fromUser) {
            AnisLogo(30)
            Spacer(Modifier.width(8.dp))
        }
        Surface(
            color = if (message.fromUser) Color(0xFFF0F0F0) else Color.White,
            shape = RoundedCornerShape(18.dp),
            border = if (message.fromUser) null else
                androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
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
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Color(0xFFDADCE0)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 13.dp, vertical = 7.dp)) {
            TextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text("Message ANIS GPT...", color = Muted) },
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
                    Text("＋  Attach", color = Dark)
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

    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageHeading("Chat History", "Your saved conversations")
        Spacer(Modifier.height(18.dp))
        if (history.isEmpty()) {
            EmptyMessage("No conversations yet.")
        }
        history.forEach { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                colors = CardDefaults.cardColors(containerColor = Light)
            ) {
                Row(
                    modifier = Modifier.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("▤", color = Red, fontSize = 22.sp)
                    Spacer(Modifier.width(12.dp))
                    Text(item, modifier = Modifier.weight(1f), fontSize = 14.sp)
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

    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageHeading("Web Search", "Search the web with ANIS GPT")
        Spacer(Modifier.height(22.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("What do you want to search?") },
            shape = RoundedCornerShape(18.dp),
            leadingIcon = { Text("⌕", fontSize = 24.sp) }
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { searched = query.isNotBlank() },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp)
        ) {
            Text("⌕   Search")
        }
        Spacer(Modifier.height(28.dp))
        if (searched) {
            InfoCard(
                "Search demo",
                "Your search request is ready. Connect the search API to retrieve live web results."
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

    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageHeading("Deep Research", "Research any topic in depth")
        Spacer(Modifier.height(22.dp))
        OutlinedTextField(
            value = topic,
            onValueChange = { topic = it },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            placeholder = { Text("Enter your research topic...") },
            shape = RoundedCornerShape(15.dp)
        )
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = { started = topic.isNotBlank() },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp)
        ) {
            Text("⌕   Start Research")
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
    var selectedFile by remember { mutableStateOf("No file selected") }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) selectedFile = uri.lastPathSegment ?: "File selected"
    }

    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageHeading("Files", "Upload documents and images")
        Spacer(Modifier.height(24.dp))
        InfoCard(
            "Supported file selection",
            "Choose a PDF, Word document, TXT file or image from your phone."
        )
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = { launcher.launch("*/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("＋   Choose a File")
        }
        Spacer(Modifier.height(16.dp))
        Text("Selected: $selectedFile", color = Muted)
        Spacer(Modifier.height(12.dp))
        Text(
            "File reading and document questions need the document-processing API.",
            color = Muted,
            fontSize = 13.sp
        )
    }
}

@Composable
fun VoicePage() {
    var listening by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PageHeading("Voice Assistant", "Talk with ANIS GPT")
        Spacer(Modifier.height(45.dp))
        Surface(
            color = Color(0xFFFFE9EB),
            shape = CircleShape,
            modifier = Modifier.size(120.dp).clickable {
                listening = !listening
            }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("🎙", fontSize = 48.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            if (listening) "Voice demo selected" else "Tap the microphone",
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

    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageHeading("AI Images", "Create images from your ideas")
        Spacer(Modifier.height(22.dp))
        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            placeholder = { Text("Describe the image you want...") },
            shape = RoundedCornerShape(15.dp)
        )
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = { requested = prompt.isNotBlank() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("✧   Generate Image")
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
        PageHeading("Choose Your Plan", "Upgrade your AI experience")
        Spacer(Modifier.height(14.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                PlanCard(
                    "Free", "$0", "Forever",
                    listOf("5 AI messages per day", "Basic AI chat", "Ads supported"),
                    selectedPlan == "Free"
                ) { onSelect("Free") }
            }
            item {
                PlanCard(
                    "Premium", "$4.99", "month",
                    listOf("100 AI messages per day", "Advanced features", "Deep Research", "No ads"),
                    selectedPlan == "Premium"
                ) { onSelect("Premium") }
            }
            item {
                PlanCard(
                    "Pro", "$9.99", "month",
                    listOf("300 AI messages per day", "Full features", "Priority access", "No ads"),
                    selectedPlan == "Pro"
                ) { onSelect("Pro") }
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
            containerColor = if (selected) Color(0xFFFFF5F5) else Color.White
        ),
        border = androidx.compose.foundation.BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) Red else Color(0xFFE4E4E4)
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(name, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                if (name == "Premium") {
                    Text("POPULAR", color = Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(price, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(5.dp))
                Text("/ $period", color = Muted, fontSize = 13.sp)
            }
            Spacer(Modifier.height(10.dp))
            features.forEach {
                Text("✓  $it", fontSize = 13.sp, modifier = Modifier.padding(vertical = 3.dp))
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onSelect,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Red)
            ) {
                Text(if (selected) "Current Demo Plan" else "Select $name")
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
    var editing by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        PageHeading("My Profile", "Manage your account")
        Spacer(Modifier.height(24.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnisLogo(76)
            Spacer(Modifier.height(12.dp))
            Text(name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(email, color = Muted, fontSize = 13.sp)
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
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { editing = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Profile")
            }
        } else {
            ProfileRow("Edit Profile", "›") { editing = true }
            ProfileRow("Manage Plans", "›") { onOpen("Plans") }
            ProfileRow("Chat History", "›") { onOpen("History") }
            ProfileRow("Files", "›") { onOpen("Files") }
            ProfileRow("Admin Demo", "›") { onOpen("Admin") }
            ProfileRow("About ANIS GPT", "›") { onOpen("About") }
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
        Text(title, modifier = Modifier.weight(1f), fontSize = 15.sp)
        Text(symbol, color = Red, fontSize = 23.sp)
    }
    HorizontalDivider(color = Color(0xFFEEEEEE))
}

@Composable
fun AdminPage() {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageHeading("Admin Dashboard", "Demo overview")
        Spacer(Modifier.height(18.dp))
        InfoCard("Users", "User management preview")
        InfoCard("Subscriptions", "Free, Premium and Pro plan overview")
        InfoCard("Usage", "AI usage statistics preview")
        Text(
            "This is a local demo screen, not a secure live admin system.",
            color = Muted,
            fontSize = 12.sp
        )
    }
}

@Composable
fun InfoCard(title: String, description: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = Light)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(6.dp))
            Text(description, color = Muted, fontSize = 13.sp)
        }
    }
}

@Composable
fun PageHeading(title: String, subtitle: String) {
    Column {
        Text(
            title,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = Dark
        )
        Spacer(Modifier.height(4.dp))
        Text(subtitle, fontSize = 13.sp, color = Muted)
    }
}

@Composable
fun EmptyMessage(text: String) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = 35.dp),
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
