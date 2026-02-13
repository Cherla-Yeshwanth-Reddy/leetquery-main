package com.leetquery.ui.tutorial

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.leetquery.viewmodels.SqlExecutionViewModel

@Composable
fun TutorialDrawer(
    viewModel: SqlExecutionViewModel,
    onStageSelected: (Int, Long) -> Unit
) {
    val challenges by viewModel.challenges.collectAsState()
    val progress by viewModel.tutorialProgress.collectAsState()
    
    // Group challenges by stage
    val stageGroups = challenges.groupBy { it.stageNumber }
    
    // Calculate overall progress
    val totalChallenges = 36
    val completedCount = progress.completedChallenges.size
    val progressPercent = (completedCount * 100) / totalChallenges
    
    ModalDrawerSheet {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(300.dp)
                .padding(16.dp)
        ) {
            // Header with progress
            Text(
                text = "SQL Tutorial",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Overall Progress
            LinearProgressIndicator(
                progress = progressPercent / 100f,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Progress: $progressPercent%",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))
            
            // Stage List
            LazyColumn {
                items(stageGroups.keys.sorted()) { stageNumber ->
                    val stageChallenges = stageGroups[stageNumber] ?: emptyList()
                    val stageTitle = stageChallenges.firstOrNull()?.stageTitle ?: "Stage $stageNumber"
                    
                    StageItem(
                        stageNumber = stageNumber,
                        stageTitle = stageTitle,
                        challenges = stageChallenges,
                        progress = progress,
                        viewModel = viewModel,
                        onStageSelected = onStageSelected
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun StageItem(
    stageNumber: Int,
    stageTitle: String,
    challenges: List<com.leetquery.models.Challenge>,
    progress: com.leetquery.models.TutorialProgress,
    viewModel: SqlExecutionViewModel,
    onStageSelected: (Int, Long) -> Unit
) {
    val difficulties = listOf("EASY", "MEDIUM", "HARD")
    val completedDifficulties = difficulties.count { diff ->
        progress.completedChallenges.contains("$stageNumber-$diff")
    }
    val isStageComplete = completedDifficulties == 3
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isStageComplete) 
                MaterialTheme.colorScheme.primaryContainer 
            else 
                MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Stage number or checkmark
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            if (isStageComplete) Color.Green else MaterialTheme.colorScheme.primary,
                            shape = MaterialTheme.shapes.small
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isStageComplete) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Complete",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = "$stageNumber",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stageTitle,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // Difficulty completion bars
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        difficulties.forEach { diff ->
                            val isCompleted = progress.completedChallenges.contains("$stageNumber-$diff")
                            val isUnlocked = viewModel.isUnlocked(stageNumber, diff)
                            
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .background(
                                        when {
                                            isCompleted -> Color.Green
                                            isUnlocked -> Color.Gray.copy(alpha = 0.3f)
                                            else -> Color.Gray.copy(alpha = 0.1f)
                                        },
                                        shape = MaterialTheme.shapes.small
                                    )
                                    .clickable(enabled = isUnlocked) {
                                        val challenge = challenges.find { it.difficulty == diff }
                                        challenge?.let { onStageSelected(stageNumber, it.id) }
                                    }
                            )
                        }
                    }
                    
                    Text(
                        text = "($completedDifficulties/3)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}
