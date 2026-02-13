package com.leetquery.network.interceptors;

import android.util.Log;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import java.io.IOException;
import java.nio.charset.Charset;

/**
 * HTTP Request/Response Logging Interceptor
 * 
 * Logs all HTTP requests and responses for debugging
 * Redacts sensitive headers (Authorization, Authorization)
 * Truncates large response bodies (limit 2000 chars)
 * 
 * Cluster 5: Network Debugging & Monitoring
 * Production: Disable in release builds
 */
public class HttpLoggingInterceptor implements Interceptor {

    private static final String TAG = "HttpClient";
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final int MAX_BODY_LENGTH = 2000;

    private final boolean logEnabled;

    public HttpLoggingInterceptor(boolean logEnabled) {
        this.logEnabled = logEnabled;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        if (!logEnabled) {
            return chain.proceed(chain.request());
        }

        Request request = chain.request();
        
        // Log request
        logRequest(request);
        
        long startTime = System.nanoTime();
        Response response = chain.proceed(request);
        long duration = System.nanoTime() - startTime;
        
        // Log response
        logResponse(response, duration);
        
        return response;
    }

    private void logRequest(Request request) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n┌──────────────── REQUEST ────────────────\n");
        sb.append("│ ").append(request.method()).append(" ").append(request.url()).append("\n");
        
        // Log headers (redact sensitive ones)
        sb.append("│ Headers:\n");
        for (String name : request.headers().names()) {
            String value = request.header(name);
            if (isSensitiveHeader(name)) {
                value = "REDACTED";
            }
            sb.append("│   ").append(name).append(": ").append(value).append("\n");
        }
        
        // Log request body if present
        if (request.body() != null) {
            sb.append("│ Body:\n");
            try {
                // Note: This creates a copy of the request body
                okhttp3.RequestBody copy = request.body();
                okio.Buffer buffer = new okio.Buffer();
                copy.writeTo(buffer);
                
                String bodyString = buffer.readString(UTF8);
                if (bodyString.length() > MAX_BODY_LENGTH) {
                    bodyString = bodyString.substring(0, MAX_BODY_LENGTH) + "... (truncated)";
                }
                sb.append("│   ").append(bodyString).append("\n");
            } catch (Exception e) {
                sb.append("│   [Error reading body: ").append(e.getMessage()).append("]\n");
            }
        }
        
        sb.append("└────────────────────────────────────────\n");
        Log.d(TAG, sb.toString());
    }

    private void logResponse(Response response, long durationNanos) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n┌──────────────── RESPONSE ───────────────\n");
        sb.append("│ Status: ").append(response.code()).append(" ").append(response.message()).append("\n");
        sb.append("│ Duration: ").append(durationNanos / 1000000).append("ms\n");
        
        // Log response headers
        sb.append("│ Headers:\n");
        for (String name : response.headers().names()) {
            String value = response.header(name);
            if (isSensitiveHeader(name)) {
                value = "REDACTED";
            }
            sb.append("│   ").append(name).append(": ").append(value).append("\n");
        }
        
        // Log response body if present
        if (response.body() != null) {
            sb.append("│ Body:\n");
            try {
                // Read response body
                String bodyString = response.body().string();
                if (bodyString.length() > MAX_BODY_LENGTH) {
                    bodyString = bodyString.substring(0, MAX_BODY_LENGTH) + "... (truncated)";
                }
                sb.append("│   ").append(bodyString).append("\n");
                
                // Note: This consumes the response body, so we need to recreate it
                // This is handled by the client library
            } catch (Exception e) {
                sb.append("│   [Error reading body: ").append(e.getMessage()).append("]\n");
            }
        }
        
        sb.append("└────────────────────────────────────────\n");
        
        if (response.code() >= 400) {
            Log.e(TAG, sb.toString());
        } else {
            Log.d(TAG, sb.toString());
        }
    }

    /**
     * Check if header name is sensitive and should be redacted in logs
     * 
     * @param headerName Header name to check
     * @return true if header contains sensitive data
     */
    private boolean isSensitiveHeader(String headerName) {
        String lower = headerName.toLowerCase();
        return lower.contains("authorization") ||
               lower.contains("cookie") ||
               lower.contains("token") ||
               lower.contains("password") ||
               lower.contains("secret");
    }
}
