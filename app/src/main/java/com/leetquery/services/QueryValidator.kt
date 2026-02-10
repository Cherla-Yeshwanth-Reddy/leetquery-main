package com.leetquery.services

import com.leetquery.models.ErrorType
import com.leetquery.models.QueryType
import com.leetquery.models.ValidationError
import com.leetquery.models.ValidationResult

/**
 * The brain of Tutorial Mode.
 * Validates SQL queries against strict standards and expected results.
 */
class QueryValidator {

    /**
     * Validates a query against stage requirements.
     * 
     * @param query The SQL query to validate
     * @param expectedType The expected query type for this stage
     * @param expectedResult The expected query result (for SELECT queries)
     * @param actualResult The actual result from executing the query
     * @param relationalAlgebra The relational algebra to show on success
     * @return ValidationResult with success/failure and detailed feedback
     */
    fun validate(
        query: String,
        expectedType: QueryType,
        expectedResult: String? = null,
        actualResult: String? = null,
        relationalAlgebra: String? = null
    ): ValidationResult {
        val errors = mutableListOf<ValidationError>()
        
        // 1. Detect query type
        val detectedType = QueryType.fromQuery(query)
        
        // 2. Check if query type matches expected
        if (detectedType != expectedType) {
            errors.add(
                ValidationError(
                    type = ErrorType.WRONG_QUERY_TYPE,
                    message = "Expected a $expectedType query, but got $detectedType",
                    suggestion = "This stage requires a $expectedType statement. Start your query with ${expectedType.name}."
                )
            )
        }
        
        // 3. Check UPPERCASE keywords
        val lowercaseKeywordErrors = checkKeywordCase(query)
        errors.addAll(lowercaseKeywordErrors)
        
        // 4. Check table/column casing (basic check)
        val casingErrors = checkIdentifierCasing(query)
        errors.addAll(casingErrors)
        
        // 5. Compare results (if applicable)
        if (expectedResult != null && actualResult != null) {
            if (!resultsMatch(expectedResult, actualResult)) {
                errors.add(
                    ValidationError(
                        type = ErrorType.INCORRECT_RESULT,
                        message = "Query result doesn't match expected output",
                        suggestion = "Review the stage requirements and check your WHERE clause, JOIN conditions, or column selections."
                    )
                )
            }
        }
        
        // Generate feedback
        return if (errors.isEmpty()) {
            ValidationResult.success(
                queryType = detectedType,
                feedback = "Perfect! Your query follows all SQL standards and produces the correct result.",
                relationalAlgebra = relationalAlgebra
            )
        } else {
            val feedback = buildFeedbackMessage(errors)
            ValidationResult.failure(
                queryType = detectedType,
                errors = errors,
                feedback = feedback
            )
        }
    }

    /**
     * Checks if SQL keywords are in UPPERCASE.
     */
    private fun checkKeywordCase(query: String): List<ValidationError> {
        val keywords = listOf(
            "SELECT", "FROM", "WHERE", "INSERT", "INTO", "VALUES",
            "UPDATE", "SET", "DELETE", "CREATE", "TABLE", "DROP",
            "JOIN", "INNER", "LEFT", "RIGHT", "OUTER", "ON",
            "GROUP", "BY", "ORDER", "HAVING", "AS", "AND", "OR", "NOT"
        )
        
        val errors = mutableListOf<ValidationError>()
        val words = query.split(Regex("\\s+|\\(|\\)|,|;"))
        
        for (word in words) {
            val upperWord = word.uppercase()
            if (keywords.contains(upperWord) && word != upperWord) {
                errors.add(
                    ValidationError(
                        type = ErrorType.LOWERCASE_KEYWORDS,
                        message = "SQL keyword '$word' should be UPPERCASE: '$upperWord'",
                        suggestion = "Always write SQL keywords in UPPERCASE for professional code style."
                    )
                )
            }
        }
        
        return errors
    }

    /**
     * Checks table and column name casing.
     * This is a basic implementation - can be enhanced with schema info.
     */
    private fun checkIdentifierCasing(query: String): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()
        
        // Basic check: common table names should be lowercase
        // This would be enhanced with actual schema information
        val commonTables = listOf("students", "departments", "courses", "enrollments")
        
        for (table in commonTables) {
            val wrongCase = table.uppercase()
            if (query.contains(wrongCase) && !query.contains(table)) {
                errors.add(
                    ValidationError(
                        type = ErrorType.WRONG_TABLE_CASE,
                        message = "Table name should be '$table', not '$wrongCase'",
                        suggestion = "Table and column names are case-sensitive. Use exact casing as defined in the schema."
                    )
                )
            }
        }
        
        return errors
    }

    /**
     * Compares expected and actual query results.
     * This is a simplified comparison - can be enhanced for complex result sets.
     */
    private fun resultsMatch(expected: String, actual: String): Boolean {
        // Normalize whitespace and compare
        val normalizedExpected = expected.trim().replace(Regex("\\s+"), " ")
        val normalizedActual = actual.trim().replace(Regex("\\s+"), " ")
        return normalizedExpected == normalizedActual
    }

    /**
     * Builds a user-friendly feedback message from validation errors.
     */
    private fun buildFeedbackMessage(errors: List<ValidationError>): String {
        if (errors.isEmpty()) return "Query is valid!"
        
        val primaryError = errors.first()
        val errorCount = errors.size
        
        return buildString {
            append("Found $errorCount issue${if (errorCount > 1) "s" else ""}:\n\n")
            append("• ${primaryError.message}\n")
            
            if (primaryError.suggestion != null) {
                append("\n💡 Tip: ${primaryError.suggestion}")
            }
            
            if (errorCount > 1) {
                append("\n\n(${errorCount - 1} more issue${if (errorCount > 2) "s" else ""} to fix)")
            }
        }
    }
}
