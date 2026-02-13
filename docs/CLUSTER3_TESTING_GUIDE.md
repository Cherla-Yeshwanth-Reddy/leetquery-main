# Cluster 3: Authentication & Authorization Testing Guide

## Overview
Cluster 3 implements JWT-based authentication system with user registration, login, and token refresh capabilities.

## Endpoints

### 1. Register User
**Endpoint:** `POST /api/auth/register`  
**Authentication:** Not required

**Request:**
```json
{
  "email": "user@example.com",
  "username": "johndoe",
  "password": "SecurePass123!"
}
```

**Response (201 Created):**
```json
{
  "access_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "token_type": "Bearer",
  "expires_in": 86400,
  "user": {
    "id": 1,
    "email": "user@example.com",
    "username": "johndoe",
    "firstName": null,
    "lastName": null
  }
}
```

**Error Response (400 Bad Request):**
```json
{
  "error": "Validation Failed",
  "message": "Username already exists"
}
```

**Validation Rules:**
- Email: valid email format, unique
- Username: 3-50 characters, alphanumeric + underscore/hyphen, unique
- Password: minimum 8 characters, must contain uppercase, lowercase, digit, and special character

---

### 2. Login User
**Endpoint:** `POST /api/auth/login`  
**Authentication:** Not required

**Request:**
```json
{
  "username": "johndoe",
  "password": "SecurePass123!"
}
```

**Response (200 OK):**
```json
{
  "access_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "token_type": "Bearer",
  "expires_in": 86400,
  "user": {
    "id": 1,
    "email": "user@example.com",
    "username": "johnoe",
    "firstName": null,
    "lastName": null
  }
}
```

**Error Response (401 Unauthorized):**
```json
{
  "error": "Unauthorized",
  "message": "Invalid username or password"
}
```

**Notes:**
- Username field accepts either username or email
- Password is case-sensitive

---

### 3. Refresh Token
**Endpoint:** `POST /api/auth/refresh`  
**Authentication:** Required (Bearer token)

**Request Headers:**
```
Authorization: Bearer <refresh_token>
```

**Response (200 OK):**
```json
{
  "access_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "token_type": "Bearer",
  "expires_in": 86400,
  "user": {
    "id": 1,
    "email": "user@example.com",
    "username": "johnone",
    "firstName": null,
    "lastName": null
  }
}
```

**Error Response (401 Unauthorized):**
```json
{
  "error": "Unauthorized",
  "message": "Invalid or expired refresh token"
}
```

---

### 4. Logout
**Endpoint:** `POST /api/auth/logout`  
**Authentication:** Optional

**Response (200 OK):**
```json
{
  "message": "Logged out successfully. Please discard your token."
}
```

**Notes:**
- This is informational; actual logout happens client-side by discarding tokens

---

### 5. Get Current User
**Endpoint:** `GET /api/auth/me`  
**Authentication:** Required (Bearer token)

**Request Headers:**
```
Authorization: Bearer <access_token>
```

**Response (200 OK):**
```json
{
  "message": "User authenticated successfully"
}
```

**Error Response (401 Unauthorized):**
```json
{
  "error": "Unauthorized",
  "message": "Not authenticated"
}
```

---

## Testing with cURL

### Register
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "username": "testuser",
    "password": "TestPass123!"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "TestPass123!"
  }'
```

### Refresh Token
```bash
curl -X POST http://localhost:8080/api/auth/refresh \
  -H "Authorization: Bearer <refresh_token>"
```

### Access Protected Endpoint
```bash
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer <access_token>"
```

---

## JWT Token Structure

### Header
```json
{
  "alg": "HS256",
  "typ": "JWT"
}
```

### Payload (Access Token)
```json
{
  "sub": "username",
  "iat": 1676161234,
  "exp": 1676247634,
  "iss": "leetquery"
}
```

### Payload (Refresh Token)
```json
{
  "sub": "username",
  "type": "refresh",
  "iat": 1676161234,
  "exp": 1676766034,
  "iss": "leetquery"
}
```

**Token Expiration:**
- Access Token: 24 hours
- Refresh Token: 30 days

---

## Security Features

✅ **Password Encryption:** BCrypt with strength 12  
✅ **Token Signing:** HMAC-SHA256  
✅ **Token Validation:** Signature verification + expiration check  
✅ **Input Validation:** All fields validated on registration & login  
✅ **Rate Limiting:** 100 requests/minute per IP  
✅ **CORS:** Configured with specific origins  
✅ **Security Headers:** X-Frame-Options, CSP, HSTS, etc.  
✅ **SQL Injection Prevention:** Parameterized queries via JPA  
✅ **XSS Prevention:** Input sanitization  

---

## Protected Endpoints

Endpoints requiring authentication (Bearer token):
- `POST /api/auth/refresh`
- `GET /api/auth/me`
- All endpoints except `/auth/register`, `/auth/login`, `/auth/refresh`, `/health`, `/actuator`

---

## Error Codes

| Code | Message | Cause |
|------|---------|-------|
| 400 | Validation Failed | Invalid input data |
| 401 | Unauthorized | Missing/invalid/expired token |
| 403 | Forbidden | User doesn't have permission |
| 404 | Not Found | Resource not found |
| 429 | Too Many Requests | Rate limit exceeded |
| 500 | Internal Server Error | Server error |

---

## Implementation Checklist

- ✅ User entity with JPA annotations
- ✅ UserRepository with findByUsername and findByEmail
- ✅ JwtTokenProvider for token generation/validation
- ✅ JwtAuthenticationFilter for intercepting requests
- ✅ CustomUserDetailsService for loading users
- ✅ PasswordEncoderConfig with BCrypt
- ✅ AuthenticationService for business logic
- ✅ AuthController with REST endpoints
- ✅ SecurityConfig with Spring Security
- ✅ LoginRequest and RegisterRequest DTOs
- ✅ AuthResponse DTO
- ✅ Input validation on all DTOs
- ✅ Global exception handling

---

## Next Steps

1. Configure database connection in `application.properties`
2. Run database migrations (Flyway)
3. Test endpoints with Postman or cURL
4. Implement Android TokenManager and AuthInterceptor
5. Integrate with Android login/registration screens
6. Test end-to-end authentication flow
7. Implement token refresh logic on Android
8. Add biometric authentication support (optional)

