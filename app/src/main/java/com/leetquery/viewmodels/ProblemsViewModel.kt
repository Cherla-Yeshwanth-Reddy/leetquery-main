package com.leetquery.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Problem(
    val id: Int,
    val title: String,
    val description: String
)

@Serializable
data class Stage(
    val stageNumber: Int,
    val stageTitle: String,
    val problems: List<Problem>
)

class ProblemsViewModel : ViewModel() {
    private val httpClient = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    private val _stages = MutableStateFlow<List<Stage>>(emptyList())
    val stages: StateFlow<List<Stage>> = _stages.asStateFlow()

    // Flattened problems for backward compatibility with existing UI
    private val _problems = MutableStateFlow<List<Problem>>(emptyList())
    val problems: StateFlow<List<Problem>> = _problems.asStateFlow()

    // Currently selected problem and its stage (for Problems Mode flow)
    private val _selectedStage = MutableStateFlow<Stage?>(null)
    val selectedStage: StateFlow<Stage?> = _selectedStage.asStateFlow()

    private val _selectedProblem = MutableStateFlow<Problem?>(null)
    val selectedProblem: StateFlow<Problem?> = _selectedProblem.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    suspend fun fetchProblemsFromServer() {
        _isLoading.value = true
        _error.value = null
        
        try {
            val response = httpClient.get("https://web-production-913cf.up.railway.app/problems")
            val stagesList: List<Stage> = response.body()
            _stages.value = stagesList
            
            // Flatten problems from all stages for backward compatibility
            _problems.value = stagesList.flatMap { it.problems }
        } catch (e: Exception) {
            _error.value = e.message ?: "Failed to fetch problems"
            _stages.value = emptyList()
            _problems.value = emptyList()
        } finally {
            _isLoading.value = false
        }
    }

    fun selectProblem(stage: Stage, problem: Problem) {
        _selectedStage.value = stage
        _selectedProblem.value = problem
    }

    override fun onCleared() {
        super.onCleared()
        httpClient.close()
    }
}
