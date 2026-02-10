package com.leetquery.ui.tutorial

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leetquery.repositories.TutorialProgressRepository
import com.leetquery.repositories.TutorialRepository
import com.leetquery.viewmodels.TutorialViewModel
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorialModeScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    
    // Initialize HTTP client
    val httpClient = remember {
        HttpClient(CIO) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
        }
    }
    
    // Initialize repositories and ViewModel
    val tutorialRepository = remember { TutorialRepository(httpClient) }
    val progressRepository = remember { TutorialProgressRepository(context) }
    val viewModel: TutorialViewModel = viewModel {
        TutorialViewModel(tutorialRepository, progressRepository)
    }
    
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val currentChallenge by viewModel.currentChallenge.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val queryResult by viewModel.queryResult.collectAsState()
    val schema by viewModel.schema.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    var showResetDialog by remember { mutableStateOf(false) }
    var userQuery by remember { mutableStateOf("") }
    var hintRevealed by remember { mutableStateOf(false) }
    var schemaExpanded by remember { mutableStateOf(false) }
    
    // Reset hint and schema state when challenge changes
    LaunchedEffect(currentChallenge?.id) {
        hintRevealed = false
        schemaExpanded = false
        userQuery = "" // Clear SQL editor when switching challenges
    }
    
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            TutorialDrawer(
                viewModel = viewModel,
                onStageSelected = { stage, difficulty ->
                    viewModel.selectChallenge(stage, difficulty)
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("SQL Tutorial") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, "Menu")
                        }
                    },
                    actions = {
                        IconButton(onClick = { showResetDialog = true }) {
                            Icon(Icons.Default.Refresh, "Reset Progress")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                currentChallenge?.let { challenge ->
                    // Question Panel
                    QuestionPanel(
                        challenge = challenge,
                        schema = schema?.schemaInfo,
                        hintRevealed = hintRevealed,
                        onHintReveal = { hintRevealed = true },
                        schemaExpanded = schemaExpanded,
                        onSchemaToggle = {
                            schemaExpanded = !schemaExpanded
                            if (schemaExpanded && schema == null) {
                                viewModel.loadSchema()
                            }
                        },
                        onDifficultySelected = { difficulty ->
                            viewModel.selectChallenge(challenge.stageNumber, difficulty)
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // SQL Editor
                    SqlEditorSection(
                        query = userQuery,
                        onQueryChange = { userQuery = it },
                        onExecute = { viewModel.executeQuery(userQuery) },
                        isLoading = isLoading
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Result Panel
                    ResultPanel(
                        queryResult = queryResult,
                        challengeType = challenge.challengeType
                    )
                } ?: run {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val error by viewModel.error.collectAsState()
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (isLoading) {
                                CircularProgressIndicator(color = Color(0xFF4FFFB0))
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("Fetching challenges...", color = Color.White)
                            } else if (error != null) {
                                Text(
                                    text = "⚠️ Error",
                                    color = Color.Red,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = error!!,
                                    color = Color.Red,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { viewModel.loadChallenges() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4FFFB0))
                                ) {
                                    Text("Retry", color = Color(0xFF1A1A2E))
                                }
                            } else {
                                Text(
                                    "No challenges found. Please check your backend connection.",
                                    color = Color.White,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { viewModel.loadChallenges() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4FFFB0))
                                ) {
                                    Text("Refresh", color = Color(0xFF1A1A2E))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Reset Confirmation Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Progress") },
            text = { Text("This will drop all tables and reset progress. Continue?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetProgress()
                    showResetDialog = false
                }) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    
    // Success Overlay
    queryResult?.let { result ->
        if (result.status == "SUCCESS") {
            SuccessOverlay(
                message = currentChallenge?.successMessage ?: "Success!",
                onNext = {
                    // Move to next challenge
                    val nextDiff = when (currentChallenge?.difficulty) {
                        "EASY" -> "MEDIUM"
                        "MEDIUM" -> "HARD"
                        "HARD" -> {
                            val nextStage = (currentChallenge?.stageNumber ?: 1) + 1
                            if (nextStage <= 12) {
                                viewModel.selectChallenge(nextStage, "EASY")
                            }
                            return@SuccessOverlay
                        }
                        else -> "EASY"
                    }
                    currentChallenge?.let { ch ->
                        viewModel.selectChallenge(ch.stageNumber, nextDiff)
                    }
                }
            )
        }
    }
}

@Composable
fun QuestionPanel(
    challenge: com.leetquery.models.Challenge,
    schema: String?,
    hintRevealed: Boolean,
    onHintReveal: () -> Unit,
    schemaExpanded: Boolean,
    onSchemaToggle: () -> Unit,
    onDifficultySelected: (String) -> Unit
) {
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Stage Title
            Text(
                text = "Stage ${challenge.stageNumber}: ${challenge.stageTitle}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Difficulty Tabs
            DifficultyTabs(
                currentDifficulty = challenge.difficulty,
                onDifficultySelected = onDifficultySelected
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Question
            Text(
                text = challenge.description,
                style = MaterialTheme.typography.bodyLarge
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Hint Section
            HintSection(
                hint = challenge.hint,
                revealed = hintRevealed,
                onReveal = onHintReveal
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Schema Panel
            SchemaPanel(
                schema = schema,
                expanded = schemaExpanded,
                onToggle = onSchemaToggle
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DifficultyTabs(
    currentDifficulty: String,
    onDifficultySelected: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        listOf("EASY", "MEDIUM", "HARD").forEach { diff ->
            FilterChip(
                selected = currentDifficulty == diff,
                onClick = { onDifficultySelected(diff) },
                label = { Text(diff) },
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
fun HintSection(
    hint: String?,
    revealed: Boolean,
    onReveal: () -> Unit
) {
    if (hint != null) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                if (revealed) {
                    Text(
                        text = "💡 Hint: $hint",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    TextButton(onClick = onReveal) {
                        Text("Tap to reveal hint")
                    }
                }
            }
        }
    }
}

@Composable
fun SchemaPanel(
    schema: String?,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            TextButton(onClick = onToggle) {
                Text(if (expanded) "▼ Schema" else "▶ Schema")
            }
            
            if (expanded && schema != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = schema,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun SqlEditorSection(
    query: String,
    onQueryChange: (String) -> Unit,
    onExecute: () -> Unit,
    isLoading: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "SQL Editor",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                placeholder = { Text("Enter your SQL query...") },
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Button(
                onClick = onExecute,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && query.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White
                    )
                } else {
                    Text("▶ EXEC QUERY")
                }
            }
        }
    }
}

@Composable
fun ResultPanel(
    queryResult: com.leetquery.models.QueryExecutionResponse?,
    challengeType: String
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Results", "Relational Algebra", "Tutor Tips")
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(16.dp)
            ) {
                when (selectedTab) {
                    0 -> ResultsTab(queryResult)
                    1 -> RelationalAlgebraTab(queryResult, challengeType)
                    2 -> TutorTipsTab(queryResult)
                }
            }
        }
    }
}

@Composable
fun ResultsTab(queryResult: com.leetquery.models.QueryExecutionResponse?) {
    if (queryResult == null) {
        Text("Execute a query to see results")
    } else {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            queryResult.resultData?.let { data ->
                Text("${data.size} rows returned", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                // Simple table display
                data.forEach { row ->
                    Text(row.toString(), style = MaterialTheme.typography.bodySmall)
                }
            } ?: run {
                Text("Query executed successfully (no results)")
            }
        }
    }
}

@Composable
fun RelationalAlgebraTab(
    queryResult: com.leetquery.models.QueryExecutionResponse?,
    challengeType: String
) {
    if (challengeType == "DQL" && queryResult?.status == "SUCCESS") {
        // Relational algebra feature not yet implemented in backend
        Text(
            text = "Relational algebra visualization coming soon!",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    } else {
        Text("Relational algebra only shown for successful DQL queries")
    }
}

@Composable
fun TutorTipsTab(queryResult: com.leetquery.models.QueryExecutionResponse?) {
    val color = when (queryResult?.status) {
        "SUCCESS" -> Color.Green
        "WARNING" -> Color(0xFFFFA500)
        "ERROR" -> Color.Red
        else -> Color.Gray
    }
    
    Text(
        text = queryResult?.message ?: "No feedback yet",
        color = color,
        style = MaterialTheme.typography.bodyMedium
    )
}

@Composable
fun SuccessOverlay(
    message: String,
    onNext: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onNext,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("⚡", style = MaterialTheme.typography.displayLarge)
                Text("Command Accepted")
            }
        },
        text = { Text(message, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            Button(onClick = onNext) {
                Text("NEXT")
            }
        }
    )
}
