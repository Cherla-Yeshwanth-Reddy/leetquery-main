package com.leetquery.network.errors;

/**
 * Network error wrapper for exception handling
 * 
 * Converts HTTP errors into user-friendly messages
 * Handles:
 * - Network unavailable
 * - Timeout
 * - HTTP errors (4xx, 5xx)
 * - JSON parsing errors
 */
public class NetworkException extends Exception {

    private final ErrorType errorType;
    private final int httpCode;
    private final String apiMessage;

    public enum ErrorType {
        NETWORK_UNAVAILABLE("Network is not available"),
        TIMEOUT("Request timeout. Please check your connection."),
        HTTP_400("Bad request. Please check your input."),
        HTTP_401("Unauthorized. Please login again."),
        HTTP_403("Access forbidden."),
        HTTP_404("Resource not found."),
        HTTP_429("Too many requests. Please try again later."),
        HTTP_500("Server error. Please try again later."),
        PARSE_ERROR("Failed to parse response from server."),
        UNKNOWN("An unexpected error occurred.");

        private final String message;

        ErrorType(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    public NetworkException(ErrorType errorType, int httpCode) {
        this(errorType, httpCode, errorType.getMessage());
    }

    public NetworkException(ErrorType errorType, int httpCode, String apiMessage) {
        super(apiMessage != null ? apiMessage : errorType.getMessage());
        this.errorType = errorType;
        this.httpCode = httpCode;
        this.apiMessage = apiMessage;
    }

    public ErrorType getErrorType() {
        return errorType;
    }

    public int getHttpCode() {
        return httpCode;
    }

    public String getApiMessage() {
        return apiMessage;
    }

    @Override
    public String toString() {
        return "NetworkException{" +
                "errorType=" + errorType +
                ", httpCode=" + httpCode +
                ", apiMessage='" + apiMessage + '\'' +
                '}';
    }
}
