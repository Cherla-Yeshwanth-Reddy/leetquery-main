package com.leetquery.services

import com.leetquery.models.TutorialStage
import com.leetquery.models.UserProgress
import com.leetquery.repositories.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages stage progression and progress tracking.
 * Coordinates between local state and Supabase persistence.
 */
class StageProgressManager(
    private val progressRepository: ProgressRepository? = null
) {
    private val _currentStageIndex = MutableStateFlow(0)
    val currentStageIndex = _currentStageIndex.asStateFlow()
    
    private val _completedStages = MutableStateFlow<List<Int>>(emptyList())
    val completedStages = _completedStages.asStateFlow()
    
    /**
     * Load progress from Supabase.
     */
    suspend fun loadProgress(userId: String, scenarioId: String) {
        val progress = progressRepository?.loadProgress(userId, scenarioId)
        if (progress != null) {
            _currentStageIndex.value = progress.currentStage - 1  // Convert to 0-indexed
            _completedStages.value = progress.completedStages
        } else {
            // No saved progress, start from beginning
            _currentStageIndex.value = 0
            _completedStages.value = emptyList()
        }
    }
    
    /**
     * Mark current stage as complete and advance.
     */
    suspend fun completeStage(
        userId: String,
        scenarioId: String,
        stageId: Int,
        totalStages: Int
    ): Boolean {
        // Add to completed stages
        val completed = _completedStages.value.toMutableList()
        if (!completed.contains(stageId)) {
            completed.add(stageId)
        }
        _completedStages.value = completed.sorted()
        
        // Advance to next stage if not at the end
        if (_currentStageIndex.value < totalStages - 1) {
            _currentStageIndex.value++
        }
        
        // Save to Supabase
        return progressRepository?.markStageComplete(userId, scenarioId, stageId) ?: true
    }
    
    /**
     * Reset progress to beginning.
     */
    suspend fun resetProgress(userId: String, scenarioId: String) {
        _currentStageIndex.value = 0
        _completedStages.value = emptyList()
        progressRepository?.resetProgress(userId, scenarioId)
    }
    
    /**
     * Get current progress as a pair (current, total).
     */
    fun getProgress(totalStages: Int): Pair<Int, Int> {
        return Pair(_currentStageIndex.value + 1, totalStages)
    }
    
    /**
     * Check if a stage is completed.
     */
    fun isStageCompleted(stageId: Int): Boolean {
        return _completedStages.value.contains(stageId)
    }
}
