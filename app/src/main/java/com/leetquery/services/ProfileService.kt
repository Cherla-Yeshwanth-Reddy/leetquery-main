package com.leetquery.services

import io.github.jan.supabase.gotrue.gotrue
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val email: String,
    val current_tutorial_stage: Int = 1,
    val problems_solved: Int = 0
)

object ProfileService {
    
    suspend fun getProfile(): UserProfile? {
        val client = SupabaseService.client ?: return null
        val user = client.gotrue.currentUserOrNull() ?: return null
        return try {
            client.postgrest["profiles"]
                .select { 
                    eq("id", user.id) 
                }
                .decodeAs<UserProfile>()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateProgress(stageId: Int) {
        val client = SupabaseService.client ?: return
        val user = client.gotrue.currentUserOrNull() ?: return
        try {
            client.postgrest["profiles"].update(
                {
                    UserProfile::current_tutorial_stage setTo stageId
                }
            ) {
                eq("id", user.id)
            }
        } catch (e: Exception) {
            // Log error
        }
    }
}
