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
import com.leetquery.ui.components.HomeTopBar
import com.leetquery.ui.components.ResultTable
import com.leetquery.viewmodels.SqlViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FreeLabScreen(
    navController: NavController,
    viewModel: SqlViewModel = viewModel()
) {
    var queryText by remember { mutableStateOf("SELECT * FROM students;") }
    val queryResult by viewModel.queryResult.collectAsState()

    Scaffold(
        topBar = {
            HomeTopBar(navController, "Free Lab")
        },
        containerColor = Color.Transparent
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
            ) {
                // Header
                Text(
                    text = "Free SQL Practice",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Text(
                    text = "Write and execute any SQL query",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFFB0B0B0)
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // SQL Editor
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.4f)
                        .shadow(4.dp, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A3A))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SQL Query",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4FFFB0)
                                )
                            )
                            Button(
                                onClick = { viewModel.executeQuery(queryText) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF4FFFB0)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.PlayArrow,
                                    contentDescription = "Run",
                                    tint = Color(0xFF1A1A2E)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "Run",
                                    color = Color(0xFF1A1A2E),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF1A1A2E), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            BasicTextField(
                                value = queryText,
                                onValueChange = { queryText = it },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                textStyle = TextStyle(
                                    color = Color.White,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp
                                ),
                                cursorBrush = SolidColor(Color(0xFF4FFFB0))
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Results Section
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.6f)
                        .shadow(4.dp, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A3A))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Results",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4FFFB0)
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF1A1A2E), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            when {
                                queryResult == null -> {
                                    Text(
                                        "Run a query to see results",
                                        color = Color(0xFFB0B0B0),
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                }
                                queryResult!!.success -> {
                                    ResultTable(
                                        headers = queryResult!!.headers,
                                        rows = queryResult!!.rows
                                    )
                                }
                                else -> {
                                    Text(
                                        "Error: ${queryResult!!.error}",
                                        color = Color(0xFFFF6B6B),
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
