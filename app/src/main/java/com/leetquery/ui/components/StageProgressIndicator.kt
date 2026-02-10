package com.leetquery.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Displays stage progress indicator.
 */
@Composable
fun StageProgressIndicator(
    currentStage: Int,
    totalStages: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Stage $currentStage of $totalStages",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = Color(0xFF4FFFB0),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            )
            Text(
                text = "${(currentStage.toFloat() / totalStages * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = Color(0xFFB0B0B0),
                    fontSize = 12.sp
                )
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        LinearProgressIndicator(
            progress = currentStage.toFloat() / totalStages,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = Color(0xFF4FFFB0),
            trackColor = Color(0xFF2A2A3A)
        )
    }
}
