package com.icici.imobile.core.enums;

/**
 * Where tests are executed.
 */
public enum ExecutionMode {
    LOCAL,
    BROWSERSTACK,
    SAUCELABS,
    PERFECTO,
    AWS_DEVICE_FARM;

    public static ExecutionMode fromString(String value) {
        if (value == null) return LOCAL;
        return ExecutionMode.valueOf(value.trim().toUpperCase().replace("-", "_"));
    }

    public boolean isCloud() {
        return this != LOCAL;
    }
}
