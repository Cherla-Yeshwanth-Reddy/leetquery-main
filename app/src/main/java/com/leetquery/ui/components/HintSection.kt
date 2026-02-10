package com.leetquery.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Displays a hint with blur effect that can be revealed.
 */
@Composable
fun HintSection(hint: String, modifier: Modifier = Modifier) {
    var isRevealed by remember { mutableStateOf(false) }
    
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF2A2A3A)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = "Hint",
                    tint = Color(0xFFFFB84D),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Hint",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color(0xFFFFB84D),
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
                TextButton(
                    onClick = { isRevealed = !isRevealed }
                ) {
                    Text(
                        text = if (isRevealed) "Hide" else "Show Hint",
                        color = Color(0xFF4FFFB0)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            AnimatedVisibility(visible = isRevealed) {
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFFE0E0E0)
                    ),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            if (!isRevealed) {
                Text(
                    text = "💡 Click 'Show Hint' to reveal guidance",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF808080)
                    ),
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .blur(4.dp)
                )
            }
        }
    }
}
