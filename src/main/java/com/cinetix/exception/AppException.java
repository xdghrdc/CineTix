package com.cinetix.exception;

/**
 * Base unchecked exception untuk penanganan error pada aplikasi CineTix.
 */
public class AppException extends RuntimeException {

    private final String errorCode;

    public AppException(String message) {
        this(message, "APP_ERROR");
    }

    public AppException(String message, String errorCode) {
        super(message);
        this.errorCode = (errorCode == null || errorCode.trim().isEmpty()) ? "APP_ERROR" : errorCode;
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "APP_ERROR";
    }

    public AppException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = (errorCode == null || errorCode.trim().isEmpty()) ? "APP_ERROR" : errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
