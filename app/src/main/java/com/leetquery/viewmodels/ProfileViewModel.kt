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

class ProfileViewModel : ViewModel() {
    private val solvedProblemsRepository = SolvedProblemsRepository()
    
    private val _stats = MutableStateFlow(ProfileStats())
    val stats: StateFlow<ProfileStats> = _stats.asStateFlow()
    
    init {
        loadStats()
    }
    
    private fun loadStats() {
        viewModelScope.launch {
            try {
                val userId = SupabaseService.client?.gotrue?.currentUserOrNull()?.id ?: return@launch
                
                // Get count of solved problems from Problem Solving page
                val solvedCount = solvedProblemsRepository.getSolvedProblemsCount(userId)
                
                _stats.value = ProfileStats(
                    problemsSolved = solvedCount,
                    totalProblems = 50 // This can be dynamic based on backend
                )
            } catch (e: Exception) {
                // Keep default stats on error
            }
        }
    }
    
    fun refreshStats() {
        loadStats()
    }
}
