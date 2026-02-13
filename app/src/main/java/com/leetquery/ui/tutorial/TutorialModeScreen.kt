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
import com.leetquery.viewmodels.SqlExecutionViewModel
import com.leetquery.viewmodels.ExecutionState
import com.leetquery.models.ValidationError
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorialModeScreen(
    viewModel: SqlExecutionViewModel,
    onNavigateBack: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    
    val executionState by viewModel.executionState.collectAsState()
    val currentChallenge by viewModel.currentChallenge.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val revealedHintIndex by viewModel.revealedHintIndex.collectAsState()
    
    var showResetDialog by remember { mutableStateOf(false) }
    var userQuery by viewModel.currentQuery.collectAsState()
    
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            TutorialDrawer(
                viewModel = viewModel,
                onStageSelected = { week, challengeId ->
                    viewModel.enterTutorialMode(week, challengeId)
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
                        schema = null, // Schema can be integrated into the VM later
                        hintRevealed = revealedHintIndex >= 0,
                        onHintReveal = { viewModel.revealNextHint() },
                        schemaExpanded = false,
                        onSchemaToggle = { /* Schema toggle */ },
                        onDifficultySelected = { /* Already in Tutorial mode with specific ID */ }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // SQL Editor
                    SqlEditorSection(
                        query = userQuery,
                        onQueryChange = { viewModel.updateQuery(it) },
                        onExecute = { viewModel.executeQuery() },
                        isLoading = isLoading
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Result Panel
                    ResultPanel(
                        executionState = executionState,
                        challengeType = challenge.challengeType
                    )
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
    executionState: ExecutionState,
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
                    0 -> ResultsTab(executionState)
                    1 -> RelationalAlgebraTab(executionState, challengeType)
                    2 -> TutorTipsTab(executionState)
                }
            }
        }
    }
}

@Composable
fun ResultsTab(executionState: ExecutionState) {
    when (executionState) {
        is ExecutionState.Idle -> Text("Execute a query to see results")
        is ExecutionState.Loading -> CircularProgressIndicator()
        is ExecutionState.Success -> {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                val data = executionState.rows
                Text("${data.size} rows returned", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                data.forEach { row ->
                    Text(row.toString(), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        is ExecutionState.Error -> Text("Error: ${executionState.message}", color = Color.Red)
    }
}

@Composable
fun RelationalAlgebraTab(
    executionState: ExecutionState,
    challengeType: String
) {
    if (challengeType == "DQL" && executionState is ExecutionState.Success) {
        Text(
            text = executionState.relationalAlgebra ?: "Relational algebra visualization coming soon!",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    } else {
        Text("Relational algebra only shown for successful DQL queries")
    }
}

@Composable
fun TutorTipsTab(executionState: ExecutionState) {
    when (executionState) {
        is ExecutionState.Error -> {
            Column {
                Text(executionState.message, color = Color.Red)
                executionState.errors.forEach { error ->
                    Text("• ${error.message}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        is ExecutionState.Success -> Text("Great job! Your query is correct.", color = Color.Green)
        else -> Text("No feedback yet")
    }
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
