package com.leetquery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.Modifier
import com.leetquery.ui.navigation.LeetQueryNavHost
import com.leetquery.ui.theme.LeetQueryMobileTheme

import androidx.lifecycle.lifecycleScope
import com.leetquery.repositories.ProgressRepository
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Load user progress when app starts
        lifecycleScope.launch {
            ProgressRepository.loadUserProgress()
            StageRepository.initialize()
            SolvedProblemsRepository.loadSolvedProblems()
        }

        setContent {
            LeetQueryMobileTheme {
                // A surface container using the 'background' color from the theme
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    LeetQueryNavHost(navController = navController)
                }
            }
        }
    }
}
