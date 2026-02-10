package com.leetquery.models

data class ValidationError(
    val type: ErrorType,
    val message: String,
    val suggestion: String? = null
)

enum class ErrorType {
    WRONG_QUERY_TYPE,
    LOWERCASE_KEYWORDS,
    WRONG_TABLE_CASE,
    WRONG_COLUMN_CASE,
    INCORRECT_RESULT,
    SYNTAX_ERROR,
    MISSING_CLAUSE,
    EXTRA_CLAUSE
}
