package com.example.market_app.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum ActionType {
    MINUS("MINUS"), PLUS("PLUS"), DELETE("DELETE");

    private final String value;

    ActionType(String value) {
        this.value = value;
    }

    public static ActionType fromValue(String value) {
        if (value == null || value.trim().isEmpty()) return PLUS;
        return Arrays.stream(values())
                .filter(type -> type.value.equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown action type from value " + value));
    }
}
