package com.icici.imobile.core.enums;

/**
 * Supported test environments.
 */
public enum Environment {
    QA,
    UAT,
    PROD;

    public static Environment fromString(String value) {
        if (value == null) return QA;
        return Environment.valueOf(value.trim().toUpperCase());
    }

    public boolean isProduction() {
        return this == PROD;
    }
}
