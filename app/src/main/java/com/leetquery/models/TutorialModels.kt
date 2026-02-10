package com.leetquery.models

import kotlinx.serialization.Serializable

/**
 * Represents a single stage in a tutorial scenario.
 * Contains all data needed for validation and feedback.
 */
data class TutorialStage(
    val id: Int,
    val title: String,
    val description: String,
    val initialSql: String = "",
    val expectedQuery: String,
    val expectedType: QueryType,
    val expectedResult: String? = null,  // Expected query result for validation
    val relationalAlgebra: String? = null,  // RA to show on success
    val hint: String,
    val tutorFeedback: Map<String, String> = emptyMap()  // error type -> custom feedback
)

/**
 * Represents a complete learning scenario with multiple stages.
 */
data class Scenario(
    val id: String,
    val name: String,
    val description: String,
    val stages: List<TutorialStage>,
    val schemaInfo: String = ""  // Database schema description
)

/**
 * Challenge from backend API (Tutorial Mode)
 */
@Serializable
data class Challenge(
    val id: Long,
    val stageNumber: Int,
    val stageTitle: String,
    val difficulty: String,
    val description: String,
    val expectedQuery: String,
    val hint: String? = null,
    val relationalAlgebraHint: String? = null,
    val successMessage: String,
    val challengeType: String = "DQL"
)

@Serializable
data class SchemaInfo(
    val schemaInfo: String
)

@Serializable
data class QueryExecutionRequest(
    val weekNumber: Int,
    val challengeId: Long,
    val userQuery: String
)

@Serializable
data class QueryExecutionResponse(
    val success: Boolean,
    val queryType: String,
    val headers: List<String>? = null,
    val rows: List<List<String>>? = null,
    val rowCount: Int? = null,
    val message: String? = null
) {
    // Compatibility property for existing code that checks status
    val status: String
        get() = if (success) "SUCCESS" else "ERROR"
    
    // Compatibility property for existing code that uses resultData
    val resultData: List<Map<String, String>>?
        get() = if (headers != null && rows != null) {
            rows.map { row ->
                headers.zip(row).toMap()
            }
        } else null
    
    // Compatibility property for existing code that uses columns
    val columns: List<String>?
        get() = headers
}

/**
 * Tutorial progress tracking
 */
data class TutorialProgress(
    val completedChallenges: Set<String> = emptySet(), // "stageNumber-difficulty"
    val currentStage: Int = 1,
    val currentDifficulty: String = "EASY"
)
