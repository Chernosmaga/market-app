package com.example.market_app.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum SortType {
    NO("NO"), ALPHA("ALPHA"), PRICE("PRICE");

    private final String value;

    SortType(String value) {
        this.value = value;
    }

    public static SortType fromValue(String value) {
        if (value == null || value.trim().isEmpty()) return NO;
        return Arrays.stream(values())
                .filter(type -> type.value.equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown sort type for value " + value));
    }
}
