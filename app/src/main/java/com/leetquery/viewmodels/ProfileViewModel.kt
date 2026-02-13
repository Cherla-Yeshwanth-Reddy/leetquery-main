package com.leetquery.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leetquery.repositories.SolvedProblemsRepository
import com.leetquery.services.SupabaseService
import io.github.jan.supabase.gotrue.gotrue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileStats(
    val problemsSolved: Int = 0,
    val totalProblems: Int = 50
)

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kotlinx.coroutines.flow.collectLatest

class ProfileViewModel : ViewModel() {
    
    private val _stats = MutableStateFlow(ProfileStats())
    val stats: StateFlow<ProfileStats> = _stats.asStateFlow()
    
    init {
        // Observe solves reactively
        viewModelScope.launch {
            SolvedProblemsRepository.solvedCountFlow.collectLatest { count ->
                _stats.value = _stats.value.copy(
                    problemsSolved = count
                )
            }
        }
        
        // Initial load
        refreshStats()
    }
    
    fun refreshStats() {
        viewModelScope.launch {
            SolvedProblemsRepository.loadSolvedProblems()
        }
    }
}
