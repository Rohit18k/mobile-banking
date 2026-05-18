package com.icici.imobile.core.config;

import com.icici.imobile.core.enums.Environment;
import com.icici.imobile.core.enums.ExecutionMode;
import com.icici.imobile.core.enums.Platform;
import lombok.extern.log4j.Log4j2;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Central configuration manager.
 *
 * <p>Loading order (later overrides earlier):
 * <ol>
 *   <li>config/config.properties           (global defaults)</li>
 *   <li>config/&lt;platform&gt;.properties  (android.properties / ios.properties)</li>
 *   <li>config/env/&lt;env&gt;.properties   (qa / uat / prod)</li>
 *   <li>System properties                  (-Dkey=value)</li>
 * </ol>
 */
@Log4j2
public final class ConfigManager {

    private static final String CONFIG_FILE = "config/config.properties";
    private static final ConfigManager INSTANCE = new ConfigManager();

    private final Properties properties = new Properties();
    private Platform platform;
    private Environment environment;
    private ExecutionMode executionMode;

    private ConfigManager() {
        load();
    }

    public static ConfigManager getInstance() {
        return INSTANCE;
    }

    /* -------------------------------------------------------------------- */
    /*  Loading                                                             */
    /* -------------------------------------------------------------------- */
    private void load() {
        loadFile(CONFIG_FILE);

        // Resolve platform & env from system props or fallback to defaults loaded above
        String platformValue = System.getProperty("platform", properties.getProperty("platform", "android"));
        String envValue      = System.getProperty("env",      properties.getProperty("env",      "qa"));

        this.platform     = Platform.fromString(platformValue);
        this.environment  = Environment.fromString(envValue);

        // Layer in platform & env-specific overrides
        loadFile("config/" + platform.name().toLowerCase() + ".properties");
        loadFile("config/env/" + environment.name().toLowerCase() + ".properties");

        // Highest priority: anything passed via -Dkey=value
        properties.putAll(System.getProperties());

        this.executionMode = ExecutionMode.fromString(get("execution.mode", "local"));

        log.info("ConfigManager initialised → platform={}, env={}, executionMode={}",
                platform, environment, executionMode);
    }

    private void loadFile(String resource) {
        try (InputStream in = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(resource)) {
            if (in == null) {
                log.debug("Config resource not found (skipped): {}", resource);
                return;
            }
            Properties p = new Properties();
            p.load(in);
            properties.putAll(p);
            log.debug("Loaded config: {} ({} keys)", resource, p.size());
        } catch (IOException e) {
            log.warn("Failed to load config: {} - {}", resource, e.getMessage());
        }
    }

    /* -------------------------------------------------------------------- */
    /*  Accessors                                                           */
    /* -------------------------------------------------------------------- */

    public String get(String key) {
        String v = properties.getProperty(key);
        if (v == null) {
            throw new IllegalStateException("Config key not found: " + key);
        }
        return v.trim();
    }

    public String get(String key, String defaultValue) {
        String v = properties.getProperty(key);
        return v == null ? defaultValue : v.trim();
    }

    public int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(get(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public long getLong(String key, long defaultValue) {
        try {
            return Long.parseLong(get(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(get(key, String.valueOf(defaultValue)));
    }

    /* -------------------------------------------------------------------- */
    /*  Convenience                                                         */
    /* -------------------------------------------------------------------- */

    public Platform getPlatform()             { return platform; }
    public Environment getEnvironment()       { return environment; }
    public ExecutionMode getExecutionMode()   { return executionMode; }

    public boolean isAndroid()                { return platform.isAndroid(); }
    public boolean isIOS()                    { return platform.isIOS(); }
    public boolean isProduction()             { return environment.isProduction(); }
    public boolean isCloudExecution()         { return executionMode.isCloud(); }

    public Properties getAllProperties() {
        Properties copy = new Properties();
        copy.putAll(properties);
        return copy;
    }
}
