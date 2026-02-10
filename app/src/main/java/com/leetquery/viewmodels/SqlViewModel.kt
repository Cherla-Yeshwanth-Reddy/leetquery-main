package com.leetquery.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leetquery.models.SqlProblem
import com.leetquery.models.ValidationResult
import com.leetquery.repositories.ProgressRepository
import com.leetquery.repositories.StageRepository
import com.leetquery.services.QueryValidator
import com.leetquery.services.SupabaseService
import com.leetquery.services.TutorialService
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
    val headers: List<String>,
    val rows: List<List<String>>,
    val rowCount: Int,
    val message: String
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
    private val progressRepository = ProgressRepository()
    
    private val httpClient = HttpClient(Android) {
        install(ContentNegotiation) {
            json()
        }
    }
    
    init {
        // Load user progress on initialization
        viewModelScope.launch {
            try {
                // Get current user ID from Supabase
                val userId = SupabaseService.client?.gotrue?.currentUserOrNull()?.id ?: return@launch
                
                // Load unlocked stages
                val unlockedStages = progressRepository.loadUserProgress(userId)
                
                // Unlock stages in StageRepository
                unlockedStages.forEach { stageId ->
                    StageRepository.unlockStage(stageId)
                }
            } catch (e: Exception) {
                // Silently fail - user will start from stage 1
            }
        }
    }
    
    private val _queryResult = MutableStateFlow<QueryResult?>(null)
    val queryResult = _queryResult.asStateFlow()
    
    private val _validationResult = MutableStateFlow<ValidationResult?>(null)
    val validationResult = _validationResult.asStateFlow()
    
    private val _currentStage = MutableStateFlow(TutorialService.getCurrentStage())
    val currentStage = _currentStage.asStateFlow()
    
    private val _stageCompleted = MutableStateFlow(false)
    val stageCompleted = _stageCompleted.asStateFlow()
    
    private val _isCorrectAnswer = MutableStateFlow<Boolean?>(null)
    val isCorrectAnswer = _isCorrectAnswer.asStateFlow()
    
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
            val stage = _currentStage.value
            
            // Execute query against real backend
            val result = executeRealQuery(query)
            _queryResult.value = result
            
            // Validate query using QueryValidator
            val validation = queryValidator.validate(
                query = query,
                expectedType = stage.expectedType,
                expectedResult = stage.expectedResult,
                actualResult = null,  // Could use result data for validation
                relationalAlgebra = stage.relationalAlgebra
            )
            
            _validationResult.value = validation
            
            // Mark stage as completed if validation passed and query succeeded
            if (validation.isValid && result.success) {
                _stageCompleted.value = true
            } else {
                _stageCompleted.value = false
            }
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
                headers = response.headers,
                rows = response.rows,
                message = response.message
            )

        } catch (e: Exception) {
            QueryResult(
                success = false,
                error = e.message ?: "Network error"
            )
        }
    }
    
    fun nextStage() {
        val stage = _currentStage.value
        TutorialService.markStageComplete(stage.id)
        _currentStage.value = TutorialService.getCurrentStage()
        _validationResult.value = null
        _queryResult.value = null
        _stageCompleted.value = false
    }
    
    fun resetStage() {
        _validationResult.value = null
        _queryResult.value = null
        _stageCompleted.value = false
        _isCorrectAnswer.value = null
    }
    
    suspend fun validateQuery(userQuery: String, problem: SqlProblem): Boolean {
        val userResult = executeRealQuery(userQuery)
        val expectedResult = executeRealQuery(problem.expectedSolutionQuery)
        
        val isCorrect = userResult.success && 
                        expectedResult.success && 
                        userResult.rows == expectedResult.rows
        
        _isCorrectAnswer.value = isCorrect
        return isCorrect
    }
    
    fun executeQueryWithValidation(query: String, problem: SqlProblem, stageId: Int) {
        viewModelScope.launch {
            // Execute the query first
            val result = executeRealQuery(query)
            _queryResult.value = result
            
            // Validate against expected solution
            val isCorrect = validateQuery(query, problem)
            _isCorrectAnswer.value = isCorrect
            
            // Unlock next stage if correct
            if (isCorrect) {
                unlockNextStage(stageId)
            }
        }
    }
    
    fun unlockNextStage(currentStageId: Int) {
        val nextStageId = currentStageId + 1
        StageRepository.unlockStage(nextStageId)
        
        // Save progress to Supabase
        viewModelScope.launch {
            try {
                val userId = SupabaseService.client?.gotrue?.currentUserOrNull()?.id ?: return@launch
                progressRepository.saveStageProgress(userId, nextStageId)
            } catch (e: Exception) {
                // Silently fail - progress will be lost but stage is still unlocked locally
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        httpClient.close()
    }
}
