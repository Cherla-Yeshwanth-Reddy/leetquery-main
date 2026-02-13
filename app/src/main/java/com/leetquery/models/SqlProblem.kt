package com.leetquery.models

import kotlinx.serialization.Serializable

@Serializable
data class SqlProblem(
    val id: String,
    val title: String,
    val description: String,
    val expectedSolutionQuery: String
)
