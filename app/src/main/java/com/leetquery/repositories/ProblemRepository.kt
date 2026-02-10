package com.leetquery.repositories

import com.leetquery.models.SqlProblem

object ProblemRepository {
    val problems = listOf(
        SqlProblem(
            id = 1,
            title = "List all students",
            description = "Write a query to display all students from the students table.",
            expectedSolutionQuery = "SELECT * FROM students;"
        ),
        SqlProblem(
            id = 2,
            title = "Students with GPA > 3.5",
            description = "Display students whose GPA is greater than 3.5",
            expectedSolutionQuery = "SELECT * FROM students WHERE gpa > 3.5;"
        ),
        SqlProblem(
            id = 3,
            title = "Courses with instructors",
            description = "Show course name and instructor name",
            expectedSolutionQuery = "SELECT c.name, i.name FROM courses c JOIN instructors i ON c.instructor_id = i.id;"
        )
    )
    
    fun getProblemById(id: Int): SqlProblem? {
        return problems.find { it.id == id }
    }
    
    fun getAllProblems(): List<SqlProblem> {
        return problems
    }
}
