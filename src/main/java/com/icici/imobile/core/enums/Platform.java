package com.icici.imobile.core.enums;

/**
 * Supported mobile platforms for the ICICI iMobile automation framework.
 */
public enum Platform {
    ANDROID,
    IOS;

    public static Platform fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Platform value cannot be null");
        }
        return Platform.valueOf(value.trim().toUpperCase());
    }

    public boolean isAndroid() {
        return this == ANDROID;
    }

    public boolean isIOS() {
        return this == IOS;
    }
}
