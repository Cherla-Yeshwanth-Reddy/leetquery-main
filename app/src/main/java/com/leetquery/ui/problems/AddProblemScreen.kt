package com.leetquery.ui.problems

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.leetquery.ui.components.HomeTopBar
import io.ktor.client.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class AddProblemRequest(
    val password: String,
    val stageOrder: Int,
    val title: String,
    val description: String,
    val expectedQuery: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProblemScreen(navController: NavController) {
    var stageOrder by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var expectedQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    val httpClient = remember {
        HttpClient(Android) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
        }
    }

    Scaffold(
        topBar = {
            HomeTopBar(navController, "Add Problem")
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
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = stageOrder,
                    onValueChange = { stageOrder = it },
                    label = { Text("Stage Order") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF4FFFB0),
                        unfocusedBorderColor = Color(0xFF4A4A5A),
                        focusedLabelColor = Color(0xFF4FFFB0),
                        unfocusedLabelColor = Color(0xFFB0B0B0)
                    )
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF4FFFB0),
                        unfocusedBorderColor = Color(0xFF4A4A5A),
                        focusedLabelColor = Color(0xFF4FFFB0),
                        unfocusedLabelColor = Color(0xFFB0B0B0)
                    )
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF4FFFB0),
                        unfocusedBorderColor = Color(0xFF4A4A5A),
                        focusedLabelColor = Color(0xFF4FFFB0),
                        unfocusedLabelColor = Color(0xFFB0B0B0)
                    )
                )

                OutlinedTextField(
                    value = expectedQuery,
                    onValueChange = { expectedQuery = it },
                    label = { Text("Expected Query") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF4FFFB0),
                        unfocusedBorderColor = Color(0xFF4A4A5A),
                        focusedLabelColor = Color(0xFF4FFFB0),
                        unfocusedLabelColor = Color(0xFFB0B0B0)
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            try {
                                val response = httpClient.post("https://web-production-913cf.up.railway.app/admin/addProblem") {
                                    contentType(ContentType.Application.Json)
                                    setBody(AddProblemRequest(
                                        password = "siva_yesh",
                                        stageOrder = stageOrder.toIntOrNull() ?: 0,
                                        title = title,
                                        description = description,
                                        expectedQuery = expectedQuery
                                    ))
                                }

                                if (response.status.isSuccess()) {
                                    Toast.makeText(context, "Problem added successfully!", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                } else {
                                    Toast.makeText(context, "Error: ${response.status}", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = !isLoading && stageOrder.isNotEmpty() && title.isNotEmpty() && description.isNotEmpty() && expectedQuery.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4FFFB0),
                        contentColor = Color(0xFF1A1A2E)
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color(0xFF1A1A2E)
                        )
                    } else {
                        Text(
                            "Submit",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            httpClient.close()
        }
    }
}
