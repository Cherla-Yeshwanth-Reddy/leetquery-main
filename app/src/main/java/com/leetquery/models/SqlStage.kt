package com.leetquery.models

import kotlinx.serialization.Serializable

@Serializable
data class SqlStage(
    val id: String,
    val weekNumber: Int,
    val stageNumber: Int,
    val title: String,
    val description: String,
    val difficulty: String,
    val sqlQuery: String,
    val expectedOutput: String,
    val hints: List<String>,
    val isLocked: Boolean = true,
    val problems: List<SqlProblem> = emptyList() // Keeping problems for backward compatibility during transition
)
