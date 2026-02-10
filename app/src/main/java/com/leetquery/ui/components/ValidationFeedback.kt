package com.leetquery.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ValidationFeedback(
    isCorrect: Boolean?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isCorrect != null,
        modifier = modifier
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isCorrect == true) 
                    Color(0xFF1B4D3E) 
                else 
                    Color(0xFF4D1B1B)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isCorrect == true) 
                        Icons.Default.CheckCircle 
                    else 
                        Icons.Default.Cancel,
                    contentDescription = null,
                    tint = if (isCorrect == true) 
                        Color(0xFF4FFFB0) 
                    else 
                        Color(0xFFFF6B6B),
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (isCorrect == true) 
                        "✓ Correct Answer!" 
                    else 
                        "✗ Try Again",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isCorrect == true) 
                            Color(0xFF4FFFB0) 
                        else 
                            Color(0xFFFF6B6B)
                    )
                )
            }
        }
    }
}
