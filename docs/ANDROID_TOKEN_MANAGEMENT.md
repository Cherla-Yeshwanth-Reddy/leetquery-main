# Android Token Management Documentation

## Overview
This guide explains how to implement JWT token management in the LeetQuery Android app for secure authentication with the backend.

## Components

### 1. TokenManager Class
Manages secure token storage using EncryptedSharedPreferences.

```kotlin
// Location: app/src/main/java/com/leetquery/TokenManager.kt
class TokenManager(private val context: Context) {
    
    private val encryptedSharedPreferences: EncryptedSharedPreferences
    
    init {
        encryptedSharedPreferences = EncryptedSharedPreferences.create(
            PREF_NAME,
            MASTER_KEY_ALIAS,
            context,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SBox,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }
    
    // Save tokens
    fun saveTokens(accessToken: String, refreshToken: String, expiresIn: Long) {
        encryptedSharedPreferences.edit().apply {
            putString(KEY_ACCESS_TOKEN, accessToken)
            putString(KEY_REFRESH_TOKEN, refreshToken)
            putLong(KEY_EXPIRES_IN, System.currentTimeMillis() + (expiresIn * 1000))
            apply()
        }
    }
    
    // Get access token
    fun getAccessToken(): String? = encryptedSharedPreferences.getString(KEY_ACCESS_TOKEN, null)
    
    // Get refresh token
    fun getRefreshToken(): String? = encryptedSharedPreferences.getString(KEY_REFRESH_TOKEN, null)
    
    // Check if token is expired
    fun isTokenExpired(): Boolean {
        val expiresIn = encryptedSharedPreferences.getLong(KEY_EXPIRES_IN, 0)
        return System.currentTimeMillis() > expiresIn
    }
    
    // Clear all tokens (logout)
    fun clearTokens() {
        encryptedSharedPreferences.edit().apply {
            remove(KEY_ACCESS_TOKEN)
            remove(KEY_REFRESH_TOKEN)
            remove(KEY_EXPIRES_IN)
            apply()
        }
    }
}
```

### 2. AuthInterceptor for Retrofit
Adds JWT tokens to request headers automatically.

```kotlin
// Location: app/src/main/java/com/leetquery/network/AuthInterceptor.kt
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        
        val token = tokenManager.getAccessToken()
        if (token != null && !tokenManager.isTokenExpired()) {
            request = request.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        }
        
        return chain.proceed(request)
    }
}
```

### 3. Token Refresh Logic
Automatically refresh token when expired.

```kotlin
// In your API service interface
@POST("auth/refresh")
suspend fun refreshToken(@Header("Authorization") refreshToken: String): AuthResponse

// In your ViewModel or Repository
suspend fun ensureValidToken() {
    if (tokenManager.isTokenExpired()) {
        val refreshToken = tokenManager.getRefreshToken() ?: return
        try {
            val response = apiService.refreshToken("Bearer $refreshToken")
            tokenManager.saveTokens(
                response.accessToken,
                response.refreshToken,
                response.expiresIn
            )
        } catch (e: Exception) {
            // Token refresh failed, clear tokens and redirect to login
            tokenManager.clearTokens()
            // Navigate to login screen
        }
    }
}
```

### 4. Dependencies

Add to `build.gradle`:

```gradle
dependencies {
    // Security & Encryption
    implementation "androidx.security:security-crypto:1.1.0-alpha06"
    
    // Retrofit & HTTP
    implementation "com.squareup.retrofit2:retrofit:2.9.0"
    implementation "com.squareup.okhttp3:okhttp:4.11.0"
    implementation "com.squareup.okhttp3:logging-interceptor:4.11.0"
    
    // Serialization
    implementation "com.google.code.gson:gson:2.10.1"
}
```

### 5. Biometric Authentication (Optional)

For enhanced security with fingerprint/face authentication:

```kotlin
// Location: app/src/main/java/com/leetquery/auth/BiometricAuthManager.kt
class BiometricAuthManager(private val context: Context) {
    
    fun authenticateWithBiometric(
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val biometricPrompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(context),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess("Biometric auth successful")
                }
                
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onError(errString.toString())
                }
            }
        )
        
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Authenticate")
            .setSubtitle("Use your biometric to unlock")
            .setNegativeButtonText("Cancel")
            .build()
        
        biometricPrompt.authenticate(promptInfo)
    }
}
```

### 6. Integration with Compose

```kotlin
// In your LoginScreen composable
@Composable
fun LoginScreen(viewModel: LoginViewModel) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    
    Column {
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username or Email") }
        )
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation()
        )
        
        Button(
            onClick = { 
                isLoading = true
                viewModel.login(username, password) { success ->
                    if (success) {
                        // Navigate to home
                    }
                    isLoading = false
                }
            },
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
            } else {
                Text("Login")
            }
        }
    }
}
```

## Security Best Practices

1. **Always use HTTPS** in production
2. **Validate JWT tokens** before using them
3. **Use EncryptedSharedPreferences** for token storage (not plain SharedPreferences)
4. **Implement token expiration** with automatic refresh
5. **Clear tokens on logout** to prevent unauthorized access
6. **Include refresh token rotation** for enhanced security
7. **Use biometric authentication** for sensitive operations
8. **Implement certificate pinning** to prevent MITM attacks

## Token Lifecycle

```
1. User logs in → receives access_token + refresh_token
2. Store tokens securely in EncryptedSharedPreferences
3. Include access_token in Authorization header for all requests
4. When access_token expires → use refresh_token to get new access_token
5. If refresh_token also expires → redirect to login
6. On logout → clear all tokens
```

## Error Handling

```kotlin
// In your API interceptor, handle 401 responses
if (response.code == 401) {
    // Token expired or invalid
    val refreshToken = tokenManager.getRefreshToken()
    if (refreshToken != null) {
        // Try to refresh token
        // If successful, retry original request
        // If failed, redirect to login
    }
}
```

## Testing

```kotlin
// Unit test for TokenManager
@Test
fun testTokenStorage() {
    val tokenManager = TokenManager(context)
    val token = "test_token"
    val refreshToken = "refresh_token"
    
    tokenManager.saveTokens(token, refreshToken, 3600)
    
    assertEquals(token, tokenManager.getAccessToken())
    assertEquals(refreshToken, tokenManager.getRefreshToken())
    assertFalse(tokenManager.isTokenExpired())
}
```

## References

- [Android Security & Cryptography](https://developer.android.com/training/articles/keystore)
- [Retrofit HTTP Client](https://square.github.io/retrofit/)
- [JWT Best Practices](https://tools.ietf.org/html/rfc8725)
- [Biometric API](https://developer.android.com/training/sign-in)
