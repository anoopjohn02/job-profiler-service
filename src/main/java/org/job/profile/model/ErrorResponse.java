package org.smart.apply.model;

public record ErrorResponse(
        int status,
        String message
) {}

