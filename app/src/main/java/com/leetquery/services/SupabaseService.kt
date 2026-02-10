package com.leetquery.services

import com.leetquery.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.GoTrue
import io.github.jan.supabase.postgrest.Postgrest

import android.util.Log

object SupabaseService {
    private const val TAG = "SupabaseService"
    
    val client by lazy {
        Log.d(TAG, "Initializing Supabase client...")
        try {
            val url = BuildConfig.SUPABASE_URL
            val key = BuildConfig.SUPABASE_ANON_KEY
            
            Log.d(TAG, "URL: $url")
            Log.d(TAG, "Key length: ${key.length}")
            
            if (url.isEmpty() || url == "null" || !url.startsWith("http")) {
                Log.e(TAG, "Invalid Supabase URL: '$url'")
                null
            } else if (key.isEmpty() || key == "null") {
                Log.e(TAG, "Invalid Supabase Key: '$key'")
                null
            } else {
                val supabaseClient = createSupabaseClient(
                    supabaseUrl = url,
                    supabaseKey = key
                ) {
                    install(GoTrue)
                    install(Postgrest)
                }
                Log.d(TAG, "Supabase client created successfully")
                supabaseClient
            }
        } catch (e: Throwable) {
            Log.e(TAG, "FATAL: Supabase initialization failed", e)
            Log.e(TAG, "Cause: ${e.cause}")
            null
        }
    }
}
