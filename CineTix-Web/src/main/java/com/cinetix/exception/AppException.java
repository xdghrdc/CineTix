package com.cinetix.exception;

/**
 * Checked exception umum aplikasi Cinetix.
 */
public class AppException extends Exception {
    private static final String DEFAULT_ERROR_CODE = "APP_ERROR";

    private final String errorCode;

    public AppException(String message) {
        this(message, DEFAULT_ERROR_CODE);
    }

    public AppException(String message, String errorCode) {
        super(message);
        this.errorCode = normalizeErrorCode(errorCode);
    }

    public AppException(String message, Throwable cause) {
        this(message, DEFAULT_ERROR_CODE, cause);
    }

    public AppException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = normalizeErrorCode(errorCode);
    }

    public String getErrorCode() {
        return errorCode;
    }

    private static String normalizeErrorCode(String code) {
        return (code == null || code.trim().isEmpty()) ? DEFAULT_ERROR_CODE : code.trim();
    }
}
