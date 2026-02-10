package com.leetquery.models

/**
 * Represents user progress in a tutorial scenario.
 * Stored in Supabase for persistence across sessions.
 */
data class UserProgress(
    val id: String? = null,
    val userId: String,
    val scenarioId: String,
    val currentStage: Int,
    val completedStages: List<Int>,
    val lastUpdated: Long = System.currentTimeMillis()
)
