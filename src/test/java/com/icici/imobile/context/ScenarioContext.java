package com.icici.imobile.context;

import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

/**
 * Scenario-scoped storage for sharing data across step definitions.
 *
 * <p>Picocontainer (Cucumber's default DI) injects the same instance into
 * every step-def class for one scenario. Cleared automatically between scenarios.
 */
@Getter
@Setter
public class ScenarioContext {

    private final Map<String, Object> data = new HashMap<>();

    private String scenarioName;
    private long startTime;

    private String currentUserId;
    private String currentTransactionRef;
    private String generatedOtp;

    public void put(String key, Object value)  { data.put(key, value); }

    @SuppressWarnings("unchecked")
    public <T> T get(String key)               { return (T) data.get(key); }

    public boolean has(String key)             { return data.containsKey(key); }

    public void clear()                        { data.clear(); }
}
