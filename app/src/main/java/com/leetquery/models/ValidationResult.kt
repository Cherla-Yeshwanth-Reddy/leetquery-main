package com.leetquery.models

data class ValidationResult(
    val isValid: Boolean,
    val queryType: QueryType,
    val errors: List<ValidationError> = emptyList(),
    val feedback: String,
    val tutorMessage: String? = null,
    val relationalAlgebra: String? = null
) {
    companion object {
        fun success(
            queryType: QueryType,
            feedback: String = "Perfect! Your query is correct.",
            relationalAlgebra: String? = null
        ) = ValidationResult(
            isValid = true,
            queryType = queryType,
            errors = emptyList(),
            feedback = feedback,
            tutorMessage = "Great job! You've mastered this stage.",
            relationalAlgebra = relationalAlgebra
        )

        fun failure(
            queryType: QueryType,
            errors: List<ValidationError>,
            feedback: String
        ) = ValidationResult(
            isValid = false,
            queryType = queryType,
            errors = errors,
            feedback = feedback,
            tutorMessage = "Not quite right. Review the errors and try again."
        )
    }
}
