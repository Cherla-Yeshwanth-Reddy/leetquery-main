package com.leetquery.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Home : Screen("home")
    object ScenarioList : Screen("scenario_list")
    object ProblemList : Screen("problem_list")
    object SqlEditor : Screen("sql_editor/{problemId}")
    object FreeLab : Screen("free_lab")
    object TutorialMode : Screen("tutorial_mode/{weekNumber}/{challengeId}")
    object Settings : Screen("settings")
    
    // Helper to build route with args if needed later
    fun withArgs(vararg args: String): String {
        return buildString {
            append(route)
            args.forEach { arg ->
                append("/$arg")
            }
        }
    }
}
