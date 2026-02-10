package com.leetquery.services

object TutorEngine {
    
    fun analyze(query: String, expectedAnswer: String? = null): String? {
        val trimmed = query.trim()
        
        // Check for missing semicolon
        if (!trimmed.endsWith(";")) {
            return "💡 Tip: Every SQL statement should end with a semicolon (;). It's like a period at the end of a sentence!"
        }
        
        // Check for lowercase keywords (LeetQuery standards)
        val keywords = listOf("SELECT", "FROM", "WHERE", "JOIN", "UPDATE", "INSERT", "DELETE", "CREATE", "DROP")
        val foundLowercase = keywords.any { kw -> 
            trimmed.contains(kw.lowercase()) && !trimmed.contains(kw)
        }
        
        if (foundLowercase) {
            return "👔 Standard Alert: In professional SQL, keywords (like SELECT, FROM) are usually written in UPPERCASE. It makes your code much easier to read!"
        }
        
        // Basic syntax heuristic
        if (!trimmed.contains("FROM", ignoreCase = true) && trimmed.contains("SELECT", ignoreCase = true)) {
            return "🔍 Missing Piece: You have a SELECT, but where are you pulling the data FROM? Don't forget the table name!"
        }

        return null // No tip needed
    }
}
