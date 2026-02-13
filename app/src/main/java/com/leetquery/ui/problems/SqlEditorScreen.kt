package com.leetquery.ui.problems

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.leetquery.ui.components.*
import com.leetquery.viewmodels.SqlExecutionViewModel
import com.leetquery.viewmodels.ExecutionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SqlEditorScreen(
    navController: NavController,
    viewModel: SqlExecutionViewModel = viewModel(),
    problemsViewModel: ProblemsViewModel? = null
) {
    val executionState by viewModel.executionState.collectAsState()
    val validationErrors by viewModel.validationErrors.collectAsState()
    val currentProblem by viewModel.currentProblem.collectAsState()
    val isCompleted by viewModel.isCompleted.collectAsState()
    val queryText by viewModel.currentQuery.collectAsState()

    // Problems Mode selection (if provided via ProblemsViewModel)
    val selectedStageState = problemsViewModel?.selectedStage?.collectAsState()
    val selectedProblemState = problemsViewModel?.selectedProblem?.collectAsState()
    val allStagesState = problemsViewModel?.stages?.collectAsState()

    val selectedStage: com.leetquery.viewmodels.Stage? = selectedStageState?.value
    val selectedProblem: com.leetquery.viewmodels.Problem? = selectedProblemState?.value
    val allStages: List<com.leetquery.viewmodels.Stage> = allStagesState?.value ?: emptyList()

    val isProblemsMode = selectedStage != null && selectedProblem != null
    val totalStages = allStages.size.takeIf { it > 0 } ?: 1

    var queryText by remember(selectedProblem?.id) { mutableStateOf("") }
    var showSchema by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    if (showSchema) {
        ModalBottomSheet(
            onDismissRequest = { showSchema = false },
            sheetState = sheetState,
            containerColor = Color(0xFF1A1A2E)
        ) {
            SchemaViewer(schemas = viewModel.schemaData)
        }
    }

    Scaffold(
        topBar = {
            HomeTopBar(navController, "SQL Editor")
        },
        containerColor = Color.Transparent,
        snackbarHost = { /* Snackbar host */ }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1A1A2E),
                            Color(0xFF0F0F1E)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Progress Indicator
                if (currentProblem != null) {
                    StageProgressIndicator(
                        currentStage = 1, // This can be dynamic if we add stage info to VM
                        totalStages = 5
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Header / Problem Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentProblem?.title ?: "SQL Editor",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color(0xFF4FFFB0),
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = currentProblem?.description ?: "Write and execute SQL queries against the learning database.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFFB0B0B0)
                            )
                        )
                    }
                    TextButton(onClick = { showSchema = true }) {
                        Text(
                            "View Schema",
                            color = Color(0xFF4FFFB0)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                // Hint Section
                val revealedHintIndex by viewModel.revealedHintIndex.collectAsState()
                val hints by viewModel.hints.collectAsState()
                val currentHint = if (revealedHintIndex >= 0 && revealedHintIndex < hints.size) hints[revealedHintIndex] else ""
                
                HintSection(hint = currentHint)

                Spacer(modifier = Modifier.height(16.dp))

                // SQL Editor
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .shadow(8.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        BasicTextField(
                            value = queryText,
                            onValueChange = { viewModel.updateQuery(it) },
                            textStyle = TextStyle(
                                color = Color(0xFFCE9178),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 15.sp,
                                lineHeight = 20.sp
                            ),
                            cursorBrush = SolidColor(Color.White),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            
                Spacer(modifier = Modifier.height(16.dp))
                
                // Run Button
                Button(
                    onClick = { viewModel.executeQuery() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(8.dp, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF9D6F)
                    )
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Run Query",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Results / Errors
                when (executionState) {
                    is ExecutionState.Idle -> {}
                    is ExecutionState.Loading -> {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF4FFFB0))
                        }
                    }
                    is ExecutionState.Success -> {
                        if (executionState.headers.isNotEmpty() && executionState.rows.isNotEmpty()) {
                            ResultTable(
                                headers = executionState.headers,
                                rows = executionState.rows
                            )
                        } else {
                            Text("Query executed successfully.", color = Color.White)
                        }
                        
                        if (isCompleted) {
                            Text("Challenge Completed!", color = Color(0xFF4FFFB0), fontWeight = FontWeight.Bold)
                        }
                    }
                    is ExecutionState.Error -> {
                        Text("Error: ${executionState.message}", color = Color(0xFFFF6B6B))
                        validationErrors.forEach { error ->
                            Text("• ${error.message}", color = Color(0xFFFF6B6B), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
