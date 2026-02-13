package com.leetquery.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leetquery.models.QueryType
import com.leetquery.models.SqlProblem
import com.leetquery.models.ValidationResult
import com.leetquery.repositories.ProgressRepository
import com.leetquery.repositories.StageRepository
import com.leetquery.services.QueryValidator
import com.leetquery.services.SupabaseService
import io.github.jan.supabase.gotrue.gotrue
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class QueryResponse(
    val success: Boolean,
    val queryType: String,
    val headers: List<String>? = null,
    val rows: List<List<String>>? = null,
    val rowCount: Int? = null,
    val message: String? = null
)

data class QueryResult(
    val success: Boolean = false,
    val headers: List<String> = emptyList(),
    val rows: List<List<String>> = emptyList(),
    val message: String = "",
    val error: String? = null
)

class SqlViewModel : ViewModel() {
    private val queryValidator = QueryValidator()
    
    private val httpClient = HttpClient(Android) {
        install(ContentNegotiation) {
            json()
        }
    }
    
    init {
        // Load user progress on initialization
        viewModelScope.launch {
            ProgressRepository.loadUserProgress().onSuccess {
                // Unlock stages in StageRepository based on loaded progress
                ProgressRepository.getCompletedStages().forEach { stageId ->
                    StageRepository.unlockStage(stageId)
                }
            }
        }
    }
    
    private val _queryResult = MutableStateFlow<QueryResult?>(null)
    val queryResult = _queryResult.asStateFlow()
    
    private val _validationResult = MutableStateFlow<ValidationResult?>(null)
    val validationResult = _validationResult.asStateFlow()
    
    private val _isCorrectAnswer = MutableStateFlow<Boolean?>(null)
    val isCorrectAnswer = _isCorrectAnswer.asStateFlow()

    private var problemStartTime = 0L
    private var problemAttempts = 0

    fun startProblemTracking() {
        problemStartTime = System.currentTimeMillis()
        problemAttempts = 0
    }
    
    val schemaData = listOf(
        com.leetquery.ui.components.TableSchema(
            "students", 
            listOf("id (INT)", "name (TEXT)", "department_id (INT)", "gpa (REAL)")
        ),
        com.leetquery.ui.components.TableSchema(
            "departments", 
            listOf("id (INT)", "name (TEXT)", "building (TEXT)")
        ),
        com.leetquery.ui.components.TableSchema(
            "courses", 
            listOf("id (INT)", "name (TEXT)", "credits (INT)", "department_id (INT)")
        )
    )

    fun executeQuery(query: String) {
        viewModelScope.launch {
            // Execute query against real backend
            val result = executeRealQuery(query)
            _queryResult.value = result
            
            // Validate query using QueryValidator (mode-agnostic)
            val detectedType = QueryType.fromQuery(query)
            val validation = queryValidator.validate(
                query = query,
                expectedType = detectedType,
                expectedResult = null,
                actualResult = null,
                relationalAlgebra = null
            )

            _validationResult.value = validation
        }
    }
    
    private suspend fun executeRealQuery(query: String): QueryResult {
        return try {
            val response: QueryResponse = httpClient.post(
                "https://web-production-913cf.up.railway.app/executeQuery"
            ) {
                contentType(ContentType.Application.Json)
                setBody(mapOf("query" to query))
            }.body()

            QueryResult(
                success = response.success,
                headers = response.headers ?: emptyList(),
                rows = response.rows ?: emptyList(),
                message = response.message ?: ""
            )

        } catch (e: Exception) {
            QueryResult(
                success = false,
                error = e.message ?: "Network error"
            )
        }
    }
    
    suspend fun validateQuery(userQuery: String, problem: SqlProblem): Boolean {
        val userResult = executeRealQuery(userQuery)
        val expectedResult = executeRealQuery(problem.expectedSolutionQuery)
        
        val isCorrect = userResult.success && 
                        expectedResult.success && 
                        userResult.rows == expectedResult.rows
        
        _isCorrectAnswer.value = isCorrect

        if (isCorrect) {
            val solveTime = if (problemStartTime > 0) System.currentTimeMillis() - problemStartTime else 0L
            viewModelScope.launch {
                SolvedProblemsRepository.markProblemSolved(
                    problemId = problem.id,
                    solveTimeMs = solveTime,
                    attempts = problemAttempts
                )
            }
        }
        
        return isCorrect
    }
    
    fun executeQueryWithValidation(query: String, problem: SqlProblem, stageId: String) {
        problemAttempts++
        viewModelScope.launch {
            // Execute the query first
            val result = executeRealQuery(query)
            _queryResult.value = result
            
            // Validate against expected solution
            val isCorrect = validateQuery(query, problem)
            
            // Unlock next stage if correct
            if (isCorrect) {
                unlockNextStage(stageId)
            }
        }
    }
    
    fun unlockNextStage(currentStageId: String) {
        viewModelScope.launch {
            val nextStage = StageRepository.getNextUnlockedStage(currentStageId)
            if (nextStage != null) {
                StageRepository.unlockStage(nextStage.id)
                // Save progress to Supabase
                ProgressRepository.markStageComplete(nextStage.id)
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        httpClient.close()
    }
}
