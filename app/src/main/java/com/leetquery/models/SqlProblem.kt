package com.leetquery.models

data class SqlProblem(
    val id: Int,
    val title: String,
    val description: String,
    val expectedSolutionQuery: String
)
