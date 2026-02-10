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
import com.leetquery.viewmodels.AuthViewModel
import com.leetquery.viewmodels.SqlViewModel

@Composable
fun LeetQueryNavHost(navController: NavHostController) {
    val authViewModel: AuthViewModel = viewModel()
    val sqlViewModel: SqlViewModel = viewModel()
    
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
            ProblemListScreen(navController = navController)
        }
        composable(Screen.SqlEditor.route) {
            SqlEditorScreen(navController = navController, viewModel = sqlViewModel)
        }
        composable(Screen.FreeLab.route) {
            FreeLabScreen(navController = navController, viewModel = sqlViewModel)
        }
        composable(Screen.TutorialMode.route) {
            com.leetquery.ui.tutorial.TutorialModeScreen(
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
