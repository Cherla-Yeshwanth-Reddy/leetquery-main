package com.leetquery.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.leetquery.ui.auth.LoginScreen
import com.leetquery.ui.auth.SignUpScreen
import com.leetquery.ui.home.HomeScreen
import com.leetquery.ui.onboarding.OnboardingScreen
import com.leetquery.ui.problems.AddProblemScreen
import com.leetquery.ui.problems.FreeLabScreen
import com.leetquery.ui.problems.ProblemListScreen
import com.leetquery.ui.problems.ScenarioListScreen
import com.leetquery.ui.problems.SqlEditorScreen
import com.leetquery.ui.settings.SettingsScreen
import com.leetquery.ui.splash.SplashScreen
import androidx.compose.runtime.LaunchedEffect
import com.leetquery.viewmodels.SqlExecutionViewModel

@Composable
fun LeetQueryNavHost(navController: NavHostController) {
    val authViewModel: AuthViewModel = viewModel()
    val executionViewModel: SqlExecutionViewModel = viewModel()
    val problemsViewModel: ProblemsViewModel = viewModel()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController, viewModel = authViewModel)
        }
        composable(Screen.Onboarding.route) {
            OnboardingScreen(navController = navController)
        }
        composable(Screen.Login.route) {
            LoginScreen(navController = navController, viewModel = authViewModel)
        }
        composable(Screen.SignUp.route) {
            SignUpScreen(navController = navController, viewModel = authViewModel)
        }
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(Screen.ScenarioList.route) {
            ScenarioListScreen(navController = navController)
        }
        composable(Screen.ProblemList.route) {
            ProblemListScreen(
                navController = navController,
                viewModel = problemsViewModel
            )
        }
        composable(Screen.SqlEditor.route) { backStackEntry ->
            val problemId = backStackEntry.arguments?.getString("problemId")
            LaunchedEffect(problemId) {
                problemId?.let { executionViewModel.enterProblemMode(it) }
            }
            SqlEditorScreen(
                navController = navController,
                viewModel = executionViewModel,
                problemsViewModel = problemsViewModel
            )
        }
        composable(Screen.FreeLab.route) {
            LaunchedEffect(Unit) {
                executionViewModel.enterFreeLabMode()
            }
            FreeLabScreen(navController = navController, viewModel = executionViewModel)
        }
        composable(Screen.TutorialMode.route) { backStackEntry ->
            val weekNumber = backStackEntry.arguments?.getString("weekNumber")?.toIntOrNull() ?: 1
            val challengeId = backStackEntry.arguments?.getString("challengeId")?.toLongOrNull() ?: 1L
            
            LaunchedEffect(weekNumber, challengeId) {
                executionViewModel.enterTutorialMode(weekNumber, challengeId)
            }
            
            com.leetquery.ui.tutorial.TutorialModeScreen(
                viewModel = executionViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController, authViewModel = authViewModel)
        }
        composable("add_problem") {
            AddProblemScreen(navController = navController)
        }
    }
}
