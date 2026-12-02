package com.banking.model;

public record OperationResult(boolean success, String message, String warning) {
    public boolean hasWarning() {
        return warning != null && !warning.isBlank();
    }
}