package com.leetquery.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leetquery.models.Challenge
import com.leetquery.models.QueryExecutionResponse
import com.leetquery.models.SchemaInfo
import com.leetquery.models.TutorialProgress
import com.leetquery.repositories.TutorialProgressRepository
import com.leetquery.repositories.TutorialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TutorialViewModel(
    private val repository: TutorialRepository,
    private val progressRepository: TutorialProgressRepository? = null
) : ViewModel() {
    
    private val _challenges = MutableStateFlow<List<Challenge>>(emptyList())
    val challenges: StateFlow<List<Challenge>> = _challenges.asStateFlow()
    
    private val _progress = MutableStateFlow(TutorialProgress())
    val progress: StateFlow<TutorialProgress> = _progress.asStateFlow()
    
    private val _currentChallenge = MutableStateFlow<Challenge?>(null)
    val currentChallenge: StateFlow<Challenge?> = _currentChallenge.asStateFlow()
    
    private val _queryResult = MutableStateFlow<QueryExecutionResponse?>(null)
    val queryResult: StateFlow<QueryExecutionResponse?> = _queryResult.asStateFlow()
    
    private val _schema = MutableStateFlow<SchemaInfo?>(null)
    val schema: StateFlow<SchemaInfo?> = _schema.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    init {
        loadProgress()
        loadChallenges()
        loadSchema()
    }
    
    private fun loadProgress() {
        android.util.Log.d("TutorialViewModel", "loadProgress: Starting collection from repository")
        viewModelScope.launch {
            progressRepository?.completedChallenges?.collect { completed ->
                android.util.Log.d("TutorialViewModel", "loadProgress: Received completed challenges from repository: $completed")
                _progress.value = _progress.value.copy(
                    completedChallenges = completed
                )
                android.util.Log.d("TutorialViewModel", "loadProgress: Updated _progress.value. New size: ${_progress.value.completedChallenges.size}")
            } ?: android.util.Log.w("TutorialViewModel", "loadProgress: progressRepository is null!")
        }
    }
    
    fun loadChallenges() {
        android.util.Log.d("TutorialViewModel", "loadChallenges called")
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            repository.getChallenges().fold(
                onSuccess = { challengeList ->
                    android.util.Log.d("TutorialViewModel", "Loaded ${challengeList.size} challenges")
                    _challenges.value = challengeList
                    if (challengeList.isEmpty()) {
                        _error.value = "Backend returned 0 challenges. Check database seeding."
                    } else if (_currentChallenge.value == null) {
                        selectChallenge(1, "EASY")
                    }
                    _isLoading.value = false
                },
                onFailure = { e ->
                    android.util.Log.e("TutorialViewModel", "Error loading challenges: ${e.message}", e)
                    _error.value = "Failed to load challenges: ${e.message}"
                    _isLoading.value = false
                }
            )
        }
    }
    
    fun loadSchema() {
        android.util.Log.d("TutorialViewModel", "loadSchema called")
        viewModelScope.launch {
            repository.getSchema().fold(
                onSuccess = { schemaInfo ->
                    android.util.Log.d("TutorialViewModel", "Schema loaded: ${schemaInfo.schemaInfo.take(100)}...")
                    _schema.value = schemaInfo
                },
                onFailure = { e ->
                    android.util.Log.e("TutorialViewModel", "Failed to load schema: ${e.message}", e)
                    _error.value = "Failed to load schema: ${e.message}"
                }
            )
        }
    }
    
    fun selectChallenge(stageNumber: Int, difficulty: String) {
        val challenge = _challenges.value.find { 
            it.stageNumber == stageNumber && it.difficulty == difficulty 
        }
        _currentChallenge.value = challenge
        _queryResult.value = null // Clear previous result
    }
    
    fun executeQuery(query: String) {
        val challenge = _currentChallenge.value ?: return
        android.util.Log.d("TutorialViewModel", "Executing query for challenge ${challenge.id}: $query")
        
        viewModelScope.launch {
            _isLoading.value = true
            repository.executeQuery(0, challenge.id, query).fold(
                onSuccess = { response ->
                    android.util.Log.d("TutorialViewModel", "Query result status: ${response.status}")
                    android.util.Log.d("TutorialViewModel", "Query result message: ${response.message}")
                    _queryResult.value = response
                    
                    // If successful, mark challenge as complete
                    if (response.status == "SUCCESS") {
                        val challengeKey = "${challenge.stageNumber}-${challenge.difficulty}"
                        android.util.Log.d("TutorialViewModel", "Marking challenge complete: $challengeKey")
                        completeChallenge(challengeKey)
                    } else {
                        android.util.Log.w("TutorialViewModel", "Query not successful. Status: ${response.status}, Message: ${response.message}")
                    }
                    _isLoading.value = false
                },
                onFailure = { e ->
                    android.util.Log.e("TutorialViewModel", "Query execution failed: ${e.message}", e)
                    _error.value = "Query execution failed: ${e.message}"
                    _isLoading.value = false
                }
            )
        }
    }
    
    fun completeChallenge(challengeKey: String) {
        android.util.Log.d("TutorialViewModel", "completeChallenge: Attempting to mark $challengeKey as complete")
        viewModelScope.launch {
            // Persist to DataStore
            try {
                progressRepository?.markChallengeComplete(challengeKey)
                android.util.Log.d("TutorialViewModel", "completeChallenge: Successfully called markChallengeComplete for $challengeKey")
            } catch (e: Exception) {
                android.util.Log.e("TutorialViewModel", "completeChallenge: Error persisting progress for $challengeKey", e)
            }
        }
        
        val currentProgress = _progress.value
        val updatedCompleted = currentProgress.completedChallenges + challengeKey
        android.util.Log.d("TutorialViewModel", "Updated completed challenges: $updatedCompleted")
        
        // Determine next challenge
        val (stageNum, diff) = challengeKey.split("-")
        val nextDifficulty = when (diff) {
            "EASY" -> "MEDIUM"
            "MEDIUM" -> "HARD"
            "HARD" -> {
                // Move to next stage EASY
                val nextStage = stageNum.toInt() + 1
                if (nextStage <= 12) {
                    _progress.value = currentProgress.copy(
                        completedChallenges = updatedCompleted,
                        currentStage = nextStage,
                        currentDifficulty = "EASY"
                    )
                    android.util.Log.d("TutorialViewModel", "Moving to next stage: $nextStage EASY")
                    return
                } else {
                    // All stages complete!
                    _progress.value = currentProgress.copy(
                        completedChallenges = updatedCompleted
                    )
                    android.util.Log.d("TutorialViewModel", "All stages complete!")
                    return
                }
            }
            else -> "EASY"
        }
        
        _progress.value = currentProgress.copy(
            completedChallenges = updatedCompleted,
            currentStage = stageNum.toInt(),
            currentDifficulty = nextDifficulty
        )
        android.util.Log.d("TutorialViewModel", "Progress updated. Next: Stage $stageNum $nextDifficulty")
    }
    
    fun isUnlocked(stageNumber: Int, difficulty: String): Boolean {
        val completedChallenges = _progress.value.completedChallenges
        
        // Stage 1 EASY is always unlocked
        if (stageNumber == 1 && difficulty == "EASY") return true
        
        // Check if previous difficulty is complete
        when (difficulty) {
            "EASY" -> {
                // EASY is unlocked if previous stage HARD is complete
                if (stageNumber == 1) return true
                return completedChallenges.contains("${stageNumber - 1}-HARD")
            }
            "MEDIUM" -> {
                // MEDIUM is unlocked if same stage EASY is complete
                return completedChallenges.contains("$stageNumber-EASY")
            }
            "HARD" -> {
                // HARD is unlocked if same stage MEDIUM is complete
                return completedChallenges.contains("$stageNumber-MEDIUM")
            }
        }
        return false
    }
    
    fun resetProgress() {
        viewModelScope.launch {
            _isLoading.value = true
            
            // Clear DataStore
            progressRepository?.resetProgress()
            
            repository.resetProgress().fold(
                onSuccess = {
                    _progress.value = TutorialProgress()
                    _currentChallenge.value = null
                    _queryResult.value = null
                    loadChallenges()
                    loadSchema()
                    _isLoading.value = false
                },
                onFailure = { e ->
                    _error.value = "Reset failed: ${e.message}"
                    _isLoading.value = false
                }
            )
        }
    }
    
    fun clearError() {
        _error.value = null
    }
}
