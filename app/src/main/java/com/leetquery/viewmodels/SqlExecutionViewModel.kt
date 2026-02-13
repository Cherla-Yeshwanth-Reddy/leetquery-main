package com.leetquery.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leetquery.models.*
import com.leetquery.repositories.*
import com.leetquery.services.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job

/**
 * UNIFIED: Single ViewModel for all SQL execution scenarios.
 * 
 * Replaces:
 * - SqlViewModel (problem mode execution)
 * - TutorialViewModel (tutorial mode execution)
 * 
 * Benefits:
 * 1. Single source of truth for SQL execution state
 * 2. No duplicate validation/execution logic
 * 3. Consistent error handling across modes
 * 4. Easier to maintain and test
 * 5. Shared progress tracking
 */
class SqlExecutionViewModel : ViewModel() {
    
    // ========================================
    // EXECUTION MODE
    // ========================================
    
    /**
     * Current execution mode.
     */
    sealed class ExecutionMode {
        data class Problem(val problemId: String) : ExecutionMode()
        data class Tutorial(val weekNumber: Int, val challengeId: Long) : ExecutionMode()
        object FreeLab : ExecutionMode()
    }
    
    private val _executionMode = MutableStateFlow<ExecutionMode>(ExecutionMode.FreeLab)
    val executionMode: StateFlow<ExecutionMode> = _executionMode.asStateFlow()
    
    // ========================================
    // QUERY EXECUTION STATE
    // ========================================
    
    /**
     * Current user query being edited.
     */
    private val _currentQuery = MutableStateFlow("")
    val currentQuery: StateFlow<String> = _currentQuery.asStateFlow()
    
    /**
     * Execution result state.
     */
    sealed class ExecutionState {
        object Idle : ExecutionState()
        object Loading : ExecutionState()
        data class Success(
            val queryType: QueryType,
            val headers: List<String>,
            val rows: List<List<String>>,
            val rowCount: Int,
            val executionTimeMs: Long
        ) : ExecutionState()
        data class Error(val message: String, val errors: List<ValidationError>) : ExecutionState()
    }
    
    private val _executionState = MutableStateFlow<ExecutionState>(ExecutionState.Idle)
    val executionState: StateFlow<ExecutionState> = _executionState.asStateFlow()
    
    /**
     * Validation errors (real-time as user types).
     */
    private val _validationErrors = MutableStateFlow<List<ValidationError>>(emptyList())
    val validationErrors: StateFlow<List<ValidationError>> = _validationErrors.asStateFlow()
    
    // ========================================
    // PROBLEM/CHALLENGE CONTEXT
    // ========================================
    
    /**
     * Current problem being solved (if in Problem mode).
     */
    private val _currentProblem = MutableStateFlow<SqlProblem?>(null)
    val currentProblem: StateFlow<SqlProblem?> = _currentProblem.asStateFlow()
    
    /**
     * Current challenge being solved (if in Tutorial mode).
     */
    private val _currentChallenge = MutableStateFlow<Challenge?>(null)
    val currentChallenge: StateFlow<Challenge?> = _currentChallenge.asStateFlow()

    private val _challenges = MutableStateFlow<List<Challenge>>(emptyList())
    val challenges: StateFlow<List<Challenge>> = _challenges.asStateFlow()

    private val _tutorialProgress = MutableStateFlow(TutorialProgress())
    val tutorialProgress: StateFlow<TutorialProgress> = _tutorialProgress.asStateFlow()
    
    /**
     * Expected output for comparison.
     */
    private val _expectedOutput = MutableStateFlow<QueryResult?>(null)
    val expectedOutput: StateFlow<QueryResult?> = _expectedOutput.asStateFlow()
    
    // ========================================
    // HINTS & HELP
    // ========================================
    
    /**
     * Available hints for current problem/challenge.
     */
    private val _hints = MutableStateFlow<List<String>>(emptyList())
    val hints: StateFlow<List<String>> = _hints.asStateFlow()
    
    /**
     * Currently revealed hint index.
     */
    private val _revealedHintIndex = MutableStateFlow(-1)
    val revealedHintIndex: StateFlow<Int> = _revealedHintIndex.asStateFlow()
    
    /**
     * Tutor feedback (AI-powered help).
     */
    private val _tutorFeedback = MutableStateFlow<String?>(null)
    val tutorFeedback: StateFlow<String?> = _tutorFeedback.asStateFlow()
    
    // ========================================
    // PROGRESS TRACKING
    // ========================================
    
    /**
     * Attempt counter for current problem.
     */
    private val _attemptCount = MutableStateFlow(0)
    val attemptCount: StateFlow<Int> = _attemptCount.asStateFlow()
    
    /**
     * Start time for solve time tracking.
     */
    private var problemStartTime = 0L
    
    /**
     * Whether current problem/challenge is completed.
     */
    private val _isCompleted = MutableStateFlow(false)
    val isCompleted: StateFlow<Boolean> = _isCompleted.asStateFlow()
    
    // ========================================
    // UI STATE
    // ========================================
    
    /**
     * Loading state for various operations.
     */
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    /**
     * Success animation trigger.
     */
    private val _showSuccessAnimation = MutableStateFlow(false)
    val showSuccessAnimation: StateFlow<Boolean> = _showSuccessAnimation.asStateFlow()
    
    /**
     * Error message to display.
     */
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    // ========================================
    // SERVICES
    // ========================================
    
    private val queryValidator = QueryValidator()
    private val tutorEngine = TutorEngine()
    private val stageProgressManager = StageProgressManager()
    
    private var executionJob: Job? = null
    
    // ========================================
    // PUBLIC API: MODE SWITCHING
    // ========================================
    
    /**
     * Switches to Problem mode.
     */
    fun enterProblemMode(problemId: String) {
        viewModelScope.launch {
            resetState()
            _executionMode.value = ExecutionMode.Problem(problemId)
            
            // Load problem
            val problem = ProblemRepository.getProblemById(problemId)
            _currentProblem.value = problem
            
            if (problem != null) {
                _hints.value = problem.hints
                loadExpectedOutput(problem.expectedSolutionQuery)
                problemStartTime = System.currentTimeMillis()
                
                // Check if already solved
                _isCompleted.value = SolvedProblemsRepository.isProblemSolved(problemId)
            }
        }
    }
    
    /**
     * Switches to Tutorial mode.
     */
    fun enterTutorialMode(weekNumber: Int, challengeId: Long) {
        viewModelScope.launch {
            resetState()
            _executionMode.value = ExecutionMode.Problem("") // Temporary for reset, will fix below
            _executionMode.value = ExecutionMode.Tutorial(weekNumber, challengeId)
            
            // Load challenges if empty
            if (_challenges.value.isEmpty()) {
                TutorialRepository.getChallenges().onSuccess { _challenges.value = it }
            }

            // Sync progress
            TutorialProgressRepository.completedChallenges.collectLatest { completed ->
                _tutorialProgress.value = _tutorialProgress.value.copy(completedChallenges = completed)
            }
            
            // Load challenge
            val challenge = _challenges.value.find { it.id == challengeId } ?: TutorialService.getChallenge(weekNumber, challengeId)
            _currentChallenge.value = challenge
            
            if (challenge != null) {
                _hints.value = listOfNotNull(challenge.hint)
                loadExpectedOutput(challenge.expectedQuery)
                problemStartTime = System.currentTimeMillis()
                
                // Check if already completed
                _isCompleted.value = _tutorialProgress.value.completedChallenges.contains("${challenge.stageNumber}-${challenge.difficulty}")
            }
        }
    }

    /**
     * Check if a challenge is unlocked.
     */
    fun isUnlocked(stageNumber: Int, difficulty: String): Boolean {
        val completed = _tutorialProgress.value.completedChallenges
        if (stageNumber == 1 && difficulty == "EASY") return true
        
        return when (difficulty) {
            "EASY" -> completed.contains("${stageNumber - 1}-HARD")
            "MEDIUM" -> completed.contains("$stageNumber-EASY")
            "HARD" -> completed.contains("$stageNumber-MEDIUM")
            else -> false
        }
    }
    
    /**
     * Switches to Free Lab mode.
     */
    fun enterFreeLabMode() {
        resetState()
        _executionMode.value = ExecutionMode.FreeLab
    }
    
    // ========================================
    // PUBLIC API: QUERY EDITING
    // ========================================
    
    /**
     * Updates the current query.
     */
    fun updateQuery(query: String) {
        _currentQuery.value = query
        
        // Real-time validation
        if (query.isNotBlank()) {
            val detectedType = QueryType.fromQuery(query)
            val validation = queryValidator.validate(
                query = query,
                expectedType = detectedType
            )
            _validationErrors.value = validation.errors
        } else {
            _validationErrors.value = emptyList()
        }
    }
    
    /**
     * Clears the current query.
     */
    fun clearQuery() {
        _currentQuery.value = ""
        _validationErrors.value = emptyList()
    }
    
    // ========================================
    // PUBLIC API: EXECUTION
    // ========================================
    
    /**
     * Executes the current query.
     */
    fun executeQuery() {
        val query = _currentQuery.value.trim()
        if (query.isEmpty()) {
            _errorMessage.value = "Please enter a SQL query"
            return
        }
        
        // Cancel any previous execution
        executionJob?.cancel()
        
        executionJob = viewModelScope.launch {
            try {
                _isLoading.value = true
                _executionState.value = ExecutionState.Loading
                _attemptCount.value += 1
                
                // Validate query
                val detectedType = QueryType.fromQuery(query)
                val validation = queryValidator.validate(query, detectedType)
                if (!validation.isValid) {
                    _executionState.value = ExecutionState.Error(
                        message = "Query validation failed",
                        errors = validation.errors
                    )
                    return@launch
                }
                
                // Execute based on mode
                val startTime = System.currentTimeMillis()
                val result = when (val mode = _executionMode.value) {
                    is ExecutionMode.Problem -> {
                        executeForProblem(mode.problemId, query)
                    }
                    is ExecutionMode.Tutorial -> {
                        executeForTutorial(mode.weekNumber, mode.challengeId, query)
                    }
                    is ExecutionMode.FreeLab -> {
                        executeForFreeLab(query)
                    }
                }
                val executionTime = System.currentTimeMillis() - startTime
                
                // Update state
                _executionState.value = ExecutionState.Success(
                    queryType = detectedType,
                    headers = result.headers,
                    rows = result.rows,
                    rowCount = result.rows.size,
                    executionTimeMs = executionTime
                )
                
                // Check if answer is correct
                checkAnswer(result)
                
            } catch (e: Exception) {
                _executionState.value = ExecutionState.Error(
                    message = e.message ?: "Execution failed",
                    errors = emptyList()
                )
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Executes query for Problem mode.
     */
    private suspend fun executeForProblem(problemId: String, query: String): QueryResult {
        return SupabaseService.executeQuery(query)
    }
    
    /**
     * Executes query for Tutorial mode.
     */
    private suspend fun executeForTutorial(
        weekNumber: Int,
        challengeId: Long,
        query: String
    ): QueryResult {
        val response = TutorialRepository.executeQuery(weekNumber, challengeId, query)
        return response.getOrThrow().toQueryResult()
    }
    
    /**
     * Executes query for Free Lab mode.
     */
    private suspend fun executeForFreeLab(query: String): QueryResult {
        return SupabaseService.executeQuery(query)
    }
    
    // ========================================
    // PRIVATE: ANSWER CHECKING
    // ========================================
    
    /**
     * Checks if the query result matches expected output.
     */
    private suspend fun checkAnswer(result: QueryResult) {
        val expected = _expectedOutput.value ?: return
        
        // Simple row/column comparison for now
        val isCorrect = result.rows == expected.rows && result.headers == expected.headers
        
        if (isCorrect) {
            handleCorrectAnswer()
        } else {
            handleIncorrectAnswer(result)
        }
    }
    
    /**
     * Handles correct answer.
     */
    private suspend fun handleCorrectAnswer() {
        _isCompleted.value = true
        _showSuccessAnimation.value = true
        
        val solveTime = System.currentTimeMillis() - problemStartTime
        
        when (val mode = _executionMode.value) {
            is ExecutionMode.Problem -> {
                // Mark problem as solved
                SolvedProblemsRepository.markProblemSolved(
                    problemId = mode.problemId,
                    solveTimeMs = solveTime,
                    attempts = _attemptCount.value
                )
                
                // Update stage progress
                _currentProblem.value?.let { problem ->
                    ProgressRepository.markStageComplete(problem.id)
                }
            }
            is ExecutionMode.Tutorial -> {
                // Mark challenge as completed
                TutorialProgressRepository.markChallengeCompleted(
                    weekNumber = mode.weekNumber,
                    challengeId = mode.challengeId
                )
            }
            is ExecutionMode.FreeLab -> {
                // Free lab - no progress tracking
            }
        }
    }
    
    /**
     * Handles incorrect answer.
     */
    private suspend fun handleIncorrectAnswer(result: QueryResult) {
        // Generate tutor feedback if enabled
        if (_attemptCount.value >= 2) {
            generateTutorFeedback(result)
        }
    }
    
    // ========================================
    // PUBLIC API: HINTS
    // ========================================
    
    /**
     * Reveals the next hint.
     */
    fun revealNextHint() {
        val currentIndex = _revealedHintIndex.value
        val maxIndex = _hints.value.size - 1
        
        if (currentIndex < maxIndex) {
            _revealedHintIndex.value = currentIndex + 1
        }
    }
    
    /**
     * Resets revealed hints.
     */
    fun resetHints() {
        _revealedHintIndex.value = -1
    }
    
    // ========================================
    // PUBLIC API: TUTOR FEEDBACK
    // ========================================
    
    /**
     * Generates AI tutor feedback for incorrect attempt.
     */
    private suspend fun generateTutorFeedback(userResult: QueryResult) {
        val context = when (val mode = _executionMode.value) {
            is ExecutionMode.Problem -> _currentProblem.value?.description ?: ""
            is ExecutionMode.Tutorial -> _currentChallenge.value?.description ?: ""
            is ExecutionMode.FreeLab -> ""
        }
        
        val feedback = tutorEngine.generateFeedback(
            userQuery = _currentQuery.value,
            userResult = userResult,
            expectedResult = _expectedOutput.value,
            context = context,
            attemptNumber = _attemptCount.value
        )
        
        _tutorFeedback.value = feedback
    }
    
    /**
     * Clears tutor feedback.
     */
    fun clearTutorFeedback() {
        _tutorFeedback.value = null
    }
    
    // ========================================
    // PUBLIC API: UI ACTIONS
    // ========================================
    
    /**
     * Dismisses success animation.
     */
    fun dismissSuccessAnimation() {
        _showSuccessAnimation.value = false
    }
    
    /**
     * Clears error message.
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * Resets to next challenge (tutorial mode only).
     */
    fun moveToNextChallenge() {
        val mode = _executionMode.value
        if (mode is ExecutionMode.Tutorial) {
            // TutorialService will handle finding next challenge
            val nextChallenge = TutorialService.getNextChallenge(mode.weekNumber, mode.challengeId)
            if (nextChallenge != null) {
                enterTutorialMode(nextChallenge.weekNumber, nextChallenge.id)
            }
        }
    }
    
    // ========================================
    // PRIVATE: STATE MANAGEMENT
    // ========================================
    
    /**
     * Resets all state when switching modes.
     */
    private fun resetState() {
        _currentQuery.value = ""
        _executionState.value = ExecutionState.Idle
        _validationErrors.value = emptyList()
        _currentProblem.value = null
        _currentChallenge.value = null
        _expectedOutput.value = null
        _hints.value = emptyList()
        _revealedHintIndex.value = -1
        _tutorFeedback.value = null
        _attemptCount.value = 0
        _isCompleted.value = false
        _showSuccessAnimation.value = false
        _errorMessage.value = null
        problemStartTime = 0L
    }
    
    /**
     * Loads expected output for answer checking.
     */
    private suspend fun loadExpectedOutput(expectedQuery: String) {
        try {
            val result = SupabaseService.executeQuery(expectedQuery)
            _expectedOutput.value = result
        } catch (e: Exception) {
            _expectedOutput.value = null
        }
    }
    
    // ========================================
    // CLEANUP
    // ========================================
    
    override fun onCleared() {
        super.onCleared()
        executionJob?.cancel()
    }
}

private fun QueryExecutionResponse.toQueryResult(): QueryResult {
    return QueryResult(
        success = success,
        headers = headers ?: emptyList(),
        rows = rows ?: emptyList(),
        message = message ?: ""
    )
}
