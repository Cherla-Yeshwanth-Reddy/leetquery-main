package com.leetquery.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leetquery.models.ValidationResult

/**
 * Displays tutor feedback based on validation results.
 */
@Composable
fun TutorFeedback(
    validationResult: ValidationResult?,
    modifier: Modifier = Modifier
) {
    if (validationResult == null) return
    
    val backgroundColor = if (validationResult.isValid) {
        Color(0xFF1B4D3E)  // Dark green
    } else {
        Color(0xFF4D1B1B)  // Dark red
    }
    
    val accentColor = if (validationResult.isValid) {
        Color(0xFF4FFFB0)  // Cyan green
    } else {
        Color(0xFFFF6B6B)  // Red
    }
    
    val icon = if (validationResult.isValid) {
        Icons.Default.CheckCircle
    } else {
        Icons.Default.Error
    }
    
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (validationResult.isValid) "Success!" else "Not Quite Right",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = validationResult.feedback,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White,
                    lineHeight = 20.sp
                )
            )
            
            if (validationResult.tutorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = validationResult.tutorMessage,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFFB0B0B0),
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}
