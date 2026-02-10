package com.leetquery.repositories

import com.leetquery.models.SqlStage

object StageRepository {
    private val problems = ProblemRepository.problems
    
    val stages = mutableListOf(
        SqlStage(
            id = 1,
            title = "SELECT Basics",
            description = "Learn how to retrieve data using SELECT",
            problems = listOf(
                problems[0]
            ),
            isUnlocked = true
        ),
        
        SqlStage(
            id = 2,
            title = "WHERE Filtering",
            description = "Filter rows using WHERE",
            problems = listOf(
                problems[1]
            )
        ),
        
        SqlStage(
            id = 3,
            title = "JOIN Operations",
            description = "Combine tables using JOIN",
            problems = listOf(
                problems[2]
            )
        )
    )
    
    fun getStageById(id: Int): SqlStage? {
        return stages.find { it.id == id }
    }
    
    fun getAllStages(): List<SqlStage> {
        return stages
    }
    
    fun unlockStage(stageId: Int) {
        stages.find { it.id == stageId }?.isUnlocked = true
    }
}
