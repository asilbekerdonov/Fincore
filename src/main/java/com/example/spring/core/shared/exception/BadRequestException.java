package com.example.spring.core.shared.exception;

public class BadRequestException extends RuntimeException {
    private final String typeSlug;
    private final String title;
    private final String errorCode;

    private BadRequestException(String typeSlug, String title, String errorCode, String message) {
        super(message);
        this.typeSlug = typeSlug;
        this.title = title;
        this.errorCode = errorCode;
    }

    public static BadRequestException invalidSort(String allowedFields) {
        return new BadRequestException("invalid-sort", "Invalid Sort", "INVALID_SORT",
                "Unsupported sort field. Allowed: " + allowedFields);
    }

    public String getTypeSlug() { return typeSlug; }
    public String getTitle() { return title; }
    public String getErrorCode() { return errorCode; }
}