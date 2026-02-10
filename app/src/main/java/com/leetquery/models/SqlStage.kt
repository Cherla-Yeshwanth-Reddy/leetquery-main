package com.leetquery.models

data class SqlStage(
    val id: Int,
    val title: String,
    val description: String,
    val problems: List<SqlProblem>,
    var isUnlocked: Boolean = false
)
