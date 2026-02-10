package com.leetquery.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leetquery.services.SupabaseService
import io.github.jan.supabase.gotrue.gotrue
import io.github.jan.supabase.gotrue.SessionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import com.leetquery.BuildConfig
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import io.github.jan.supabase.gotrue.providers.builtin.IDToken

class AuthViewModel : ViewModel() {
    
    // Expose session status safely
    val sessionStatus: Flow<SessionStatus> = SupabaseService.client?.gotrue?.sessionStatus 
        ?: flowOf(SessionStatus.NotAuthenticated)

    fun isUserLoggedIn(): Boolean {
        return SupabaseService.client?.gotrue?.currentSessionOrNull() != null
    }

    fun signIn(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        val client = SupabaseService.client
        if (client == null) {
            val url = BuildConfig.SUPABASE_URL
            val key = BuildConfig.SUPABASE_ANON_KEY
            val errorMsg = when {
                url.isEmpty() || url == "null" -> "Supabase URL is missing. Check local.properties and Rebuild."
                !url.startsWith("http") -> "Invalid Supabase URL format: $url"
                key.isEmpty() || key == "null" -> "Supabase Anon Key is missing. Check local.properties and Rebuild."
                else -> "Supabase initialization failed. Check your keys and Internet connection."
            }
            onResult(false, errorMsg)
            return
        }
        viewModelScope.launch {
            try {
                client.gotrue.loginWith(io.github.jan.supabase.gotrue.providers.builtin.Email) {
                    this.email = email
                    this.password = password
                }
                android.util.Log.d("TOKEN", client.gotrue.currentSessionOrNull()?.accessToken ?: "NO TOKEN")
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, e.message)
            }
        }
    }

    fun signUp(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        val client = SupabaseService.client
        if (client == null) {
            val url = BuildConfig.SUPABASE_URL
            val key = BuildConfig.SUPABASE_ANON_KEY
            val errorMsg = when {
                url.isEmpty() || url == "null" -> "Supabase URL is missing. Check local.properties and Rebuild."
                !url.startsWith("http") -> "Invalid Supabase URL format: $url"
                key.isEmpty() || key == "null" -> "Supabase Anon Key is missing. Check local.properties and Rebuild."
                else -> "Supabase initialization failed. Check your keys and Internet connection."
            }
            onResult(false, errorMsg)
            return
        }
        viewModelScope.launch {
            try {
                client.gotrue.signUpWith(io.github.jan.supabase.gotrue.providers.builtin.Email) {
                    this.email = email
                    this.password = password
                }
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, e.message)
            }
        }
    }

    fun signInWithGoogle(context: Context, onResult: (Boolean, String?) -> Unit) {
        val client = SupabaseService.client
        if (client == null) {
            val url = BuildConfig.SUPABASE_URL
            val key = BuildConfig.SUPABASE_ANON_KEY
            val errorMsg = when {
                url.isEmpty() || url == "null" -> "Supabase URL is missing. Check local.properties and Rebuild."
                !url.startsWith("http") -> "Invalid Supabase URL format: $url"
                key.isEmpty() || key == "null" -> "Supabase Anon Key is missing. Check local.properties and Rebuild."
                else -> "Supabase initialization failed. Check your keys and Internet connection."
            }
            onResult(false, errorMsg)
            return
        }

        val credentialManager = CredentialManager.create(context)
        
        // Generate a unique nonce and hash it for security
        val rawNonce = java.util.UUID.randomUUID().toString()
        val bytes = rawNonce.toByteArray()
        val md = java.security.MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        val hashedNonce = digest.fold("") { str, it -> str + "%02x".format(it) }
        
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .setNonce(hashedNonce)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        viewModelScope.launch {
            try {
                val result = credentialManager.getCredential(context, request)
                val credential = result.credential

                if (credential is GoogleIdTokenCredential) {
                    client.gotrue.loginWith(IDToken) {
                        idToken = credential.idToken
                        nonce = rawNonce
                    }
                    onResult(true, null)
                } else {
                    onResult(false, "Unknown credential type.")
                }
            } catch (e: Exception) {
                onResult(false, e.message)
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            SupabaseService.client?.gotrue?.logout()
        }
    }
}
