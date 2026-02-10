package com.leetquery.ui.problems

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.leetquery.services.TutorialService
import com.leetquery.ui.components.HomeTopBar
import com.leetquery.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScenarioListScreen(navController: NavController) {
    val scenarios = TutorialService.scenarios

    Scaffold(
        topBar = {
            HomeTopBar(navController, "Learning Scenarios")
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
                    text = "Learning Scenarios",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = Color.White
                    )
                )
                Text(
                    text = "Pick a database to start your guided journey.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 16.sp,
                        color = Color(0xFFB0B0B0)
                    )
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(scenarios) { scenario ->
                        ScenarioItem(scenario) {
                            // In a real app, we'd pass scenario ID. 
                            // For now, we only have one, so we go to the Editor.
                            navController.navigate(Screen.SqlEditor.route)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScenarioItem(scenario: com.leetquery.models.Scenario, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A3A))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = scenario.name,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = scenario.description,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFFB0B0B0)
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "${scenario.stages.size} Stages",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = Color(0xFF4FFFB0),
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
