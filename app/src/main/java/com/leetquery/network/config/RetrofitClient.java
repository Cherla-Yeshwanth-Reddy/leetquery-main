package com.leetquery.network.config;

import android.content.Context;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.leetquery.network.api.AuthService;
import com.leetquery.network.api.ProblemService;
import com.leetquery.network.interceptors.AuthTokenInterceptor;
import com.leetquery.network.interceptors.HttpLoggingInterceptor;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

/**
 * Retrofit Network Client Configuration
 * 
 * Singleton pattern for HTTP client setup
 * Configures:
 * - Base URL (from environment or BuildConfig)
 * - Request/response converters (Gson)
 * - Timeout settings (20s connection, 30s read)
 * - Interceptors (JWT auth, logging)
 * - Certificate pinning (optional, for production)
 * 
 * Cluster 5: Network Infrastructure
 * Production Readiness: Secure transport, token management, error handling
 */
public class RetrofitClient {

    private static final String TAG = "RetrofitClient";
    private static final long CONNECTION_TIMEOUT = 20L; // seconds
    private static final long READ_TIMEOUT = 30L; // seconds
    private static final long WRITE_TIMEOUT = 30L; // seconds

    private static Retrofit retrofit;
    private static RetrofitClient instance;
    
    private AuthService authService;
    private ProblemService problemService;

    private RetrofitClient() {
        // Private constructor for singleton
    }

    /**
     * Get singleton instance of RetrofitClient
     * 
     * @return RetrofitClient singleton
     */
    public static synchronized RetrofitClient getInstance() {
        if (instance == null) {
            instance = new RetrofitClient();
        }
        return instance;
    }

    /**
     * Initialize Retrofit client with context
     * 
     * Must be called once during application startup
     * 
     * @param context Android application context
     * @param baseUrl Server base URL (e.g., "http://localhost:8080/api/")
     * @param tokenRefreshListener Callback for token refresh events
     * @param enableLogging Enable HTTP request/response logging (disable in production)
     */
    public static void initialize(
            Context context,
            String baseUrl,
            AuthTokenInterceptor.TokenRefreshListener tokenRefreshListener,
            boolean enableLogging) {

        if (retrofit != null) {
            return; // Already initialized
        }

        // Configure Gson for JSON serialization
        Gson gson = new GsonBuilder()
                .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ") // ISO 8601
                .create();

        // Build OkHttpClient with interceptors
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                // JWT Authentication Interceptor
                .addInterceptor(new AuthTokenInterceptor(context, tokenRefreshListener))
                // HTTP Logging Interceptor (debug only)
                .addInterceptor(new HttpLoggingInterceptor(enableLogging))
                // Timeouts
                .connectTimeout(CONNECTION_TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
                .build();

        // Build Retrofit instance
        retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }

    /**
     * Check if Retrofit is initialized
     * 
     * @return true if initialize() has been called
     */
    public static boolean isInitialized() {
        return retrofit != null;
    }

    /**
     * Get AuthService API
     * 
     * Used for user registration, login, token refresh
     * 
     * Must call initialize() first
     * 
     * @return AuthService instance
     * @throws IllegalStateException if not initialized
     */
    public AuthService getAuthService() {
        if (retrofit == null) {
            throw new IllegalStateException("RetrofitClient not initialized. Call initialize() first.");
        }
        if (authService == null) {
            authService = retrofit.create(AuthService.class);
        }
        return authService;
    }

    /**
     * Get ProblemService API
     * 
     * Used for fetching learning stages, problems, and problem details
     * 
     * Must call initialize() first
     * 
     * @return ProblemService instance
     * @throws IllegalStateException if not initialized
     */
    public ProblemService getProblemService() {
        if (retrofit == null) {
            throw new IllegalStateException("RetrofitClient not initialized. Call initialize() first.");
        }
        if (problemService == null) {
            problemService = retrofit.create(ProblemService.class);
        }
        return problemService;
    }

    /**
     * Reset client (useful for testing or logout)
     * 
     * Clears all cached service instances
     */
    public static void reset() {
        retrofit = null;
        if (instance != null) {
            instance.authService = null;
            instance.problemService = null;
        }
    }

    /**
     * Get raw Retrofit instance (advanced usage)
     * 
     * @return Retrofit instance
     */
    public static Retrofit getRetrofit() {
        if (retrofit == null) {
            throw new IllegalStateException("RetrofitClient not initialized");
        }
        return retrofit;
    }
}
