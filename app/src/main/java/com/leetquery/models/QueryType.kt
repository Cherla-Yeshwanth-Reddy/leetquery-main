package com.leetquery.models

enum class QueryType {
    CREATE,
    INSERT,
    SELECT,
    UPDATE,
    DELETE,
    DROP,
    UNKNOWN;

    companion object {
        fun fromQuery(query: String): QueryType {
            val trimmed = query.trim().uppercase()
            return when {
                trimmed.startsWith("CREATE") -> CREATE
                trimmed.startsWith("INSERT") -> INSERT
                trimmed.startsWith("SELECT") -> SELECT
                trimmed.startsWith("UPDATE") -> UPDATE
                trimmed.startsWith("DELETE") -> DELETE
                trimmed.startsWith("DROP") -> DROP
                else -> UNKNOWN
            }
        }
    }
}
