package com.example.backend.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorResponse(String message, Map<String, String> fieldErrors) {
    public ApiErrorResponse(String message) {
        this(message, null);
    }
}
