package com.leetquery.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.leetquery.models.SqlStage
import com.leetquery.repositories.StageRepository
import com.leetquery.ui.components.HomeTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StageListScreen(
    navController: NavController
) {
    val stages = StageRepository.getAllStages()
    
    Scaffold(
        topBar = {
            HomeTopBar(navController, "SQL Learning Path")
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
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
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Text(
                    text = "SQL Learning Path",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = Color(0xFF4FFFB0),
                        fontWeight = FontWeight.Bold
                    )
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Complete stages to unlock new challenges",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFFB0B0B0)
                    )
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(stages) { stage ->
                        StageCard(
                            stage = stage,
                            onClick = {
                                if (stage.isUnlocked) {
                                    navController.navigate("stage/${stage.id}")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StageCard(
    stage: SqlStage,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = stage.isUnlocked) { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (stage.isUnlocked) 
                Color(0xFF1E1E1E) 
            else 
                Color(0xFF121212)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Stage ${stage.id}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (stage.isUnlocked) 
                                Color(0xFF4FFFB0) 
                            else 
                                Color(0xFF505050)
                        )
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = stage.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (stage.isUnlocked) 
                            Color.White 
                        else 
                            Color(0xFF707070),
                        fontWeight = FontWeight.Bold
                    )
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = stage.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (stage.isUnlocked) 
                            Color(0xFFB0B0B0) 
                        else 
                            Color(0xFF505050)
                    )
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "${stage.problems.size} problem${if (stage.problems.size > 1) "s" else ""}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (stage.isUnlocked) 
                            Color(0xFF4FFFB0) 
                        else 
                            Color(0xFF505050)
                    )
                )
            }
            
            Icon(
                imageVector = if (stage.isUnlocked) 
                    Icons.Default.CheckCircle 
                else 
                    Icons.Default.Lock,
                contentDescription = null,
                tint = if (stage.isUnlocked) 
                    Color(0xFF4FFFB0) 
                else 
                    Color(0xFF505050),
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
