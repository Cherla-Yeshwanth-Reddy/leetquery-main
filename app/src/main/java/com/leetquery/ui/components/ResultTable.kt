package com.leetquery.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ResultTable(
    headers: List<String>,
    rows: List<List<String>>
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
    ) {
        // Header Row
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(vertical = 8.dp)
        ) {
            headers.forEach { header ->
                TableCell(text = header, isHeader = true)
            }
        }
        
        Divider(color = MaterialTheme.colorScheme.outline)

        // Data Rows
        LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
            items(rows) { row ->
                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                    row.forEach { cell ->
                        TableCell(text = cell)
                    }
                }
                Divider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
            }
        }
    }
}

@Composable
fun RowScope.TableCell(
    text: String,
    isHeader: Boolean = false
) {
    Text(
        text = text,
        modifier = Modifier
            .width(120.dp) // Fixed width for simple grid or use Weight
            .padding(horizontal = 8.dp),
        style = if (isHeader) {
            MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        } else {
            MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp)
        },
        maxLines = 1,
        color = if (isHeader) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
    )
}
