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
import com.leetquery.services.TutorialService
import com.leetquery.ui.components.*
import com.leetquery.viewmodels.SqlViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SqlEditorScreen(
    navController: NavController,
    viewModel: SqlViewModel = viewModel()
) {
    val stage by viewModel.currentStage.collectAsState()
    var queryText by remember(stage) { mutableStateOf(stage.initialSql) }
    val queryResult by viewModel.queryResult.collectAsState()
    val validationResult by viewModel.validationResult.collectAsState()
    val stageCompleted by viewModel.stageCompleted.collectAsState()
    var showSchema by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val progress = TutorialService.getProgress()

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
                StageProgressIndicator(
                    currentStage = progress.first,
                    totalStages = progress.second
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Stage Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Stage ${stage.id}: ${stage.title}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color(0xFF4FFFB0),
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = stage.description,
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
                HintSection(hint = stage.hint)
                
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
                            onValueChange = { queryText = it },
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
                    onClick = { viewModel.executeQuery(queryText) },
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
                
                // Tutor Feedback
                TutorFeedback(validationResult = validationResult)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Relational Algebra (shown on success)
                RelationalAlgebraView(
                    relationalAlgebra = validationResult?.relationalAlgebra,
                    isVisible = validationResult?.isValid == true
                )
                
                // Results Table
                queryResult?.let { result ->
                    Spacer(modifier = Modifier.height(16.dp))
                    ResultTable(
                        headers = result.headers,
                        rows = result.rows
                    )
                }
                
                // Next Stage Button (shown only when stage is completed)
                if (stageCompleted && progress.first < progress.second) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { 
                            viewModel.nextStage()
                            queryText = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .shadow(8.dp, RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4FFFB0)
                        )
                    ) {
                        Text(
                            "Next Stage →",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F0F1E)
                            )
                        )
                    }
                } else if (stageCompleted && progress.first == progress.second) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF1B4D3E)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🎉 Congratulations!",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = Color(0xFF4FFFB0),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "You've completed all 12 stages!",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
