package com.icici.imobile.core.locators;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icici.imobile.core.config.ConfigManager;
import com.icici.imobile.core.enums.Platform;
import io.appium.java_client.AppiumBy;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads locators from JSON files (per page) and resolves them
 * to the correct {@link By} for the active platform.
 *
 * <p>Locator JSON shape:
 * <pre>
 * {
 *   "loginScreen": {
 *     "userIdField": {
 *       "android": { "type": "id", "value": "com.csam...icici:id/edt_user_id" },
 *       "ios":     { "type": "accessibilityId", "value": "user_id_field" }
 *     }
 *   }
 * }
 * </pre>
 */
@Log4j2
public final class LocatorRepository {

    private static final String LOCATOR_DIR = "locators/";
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Map<String, JsonNode> CACHE = new HashMap<>();

    private LocatorRepository() { }

    /**
     * Returns a {@link By} for the given page + element name on the active platform.
     *
     * @param page    page name (matches the JSON file, e.g. "loginScreen")
     * @param element element key inside that page
     */
    public static By get(String page, String element) {
        Platform platform = ConfigManager.getInstance().getPlatform();
        JsonNode root = loadFile(page);
        JsonNode node = root.path(element).path(platform.name().toLowerCase());

        if (node.isMissingNode() || !node.hasNonNull("type") || !node.hasNonNull("value")) {
            throw new IllegalArgumentException(String.format(
                    "Locator not found: page='%s' element='%s' platform=%s",
                    page, element, platform));
        }

        String type  = node.get("type").asText();
        String value = node.get("value").asText();
        return resolve(type, value, page, element);
    }

    /* --------------------- internal ------------------------------------- */
    private static JsonNode loadFile(String page) {
        return CACHE.computeIfAbsent(page, key -> {
            String resource = LOCATOR_DIR + key + ".json";
            try (InputStream in = Thread.currentThread()
                    .getContextClassLoader()
                    .getResourceAsStream(resource)) {
                if (in == null) {
                    throw new IllegalStateException("Locator file not found: " + resource);
                }
                JsonNode node = MAPPER.readTree(in);
                log.debug("Loaded locator file: {}", resource);
                return node;
            } catch (IOException e) {
                throw new RuntimeException("Failed to read locator file: " + resource, e);
            }
        });
    }

    private static By resolve(String type, String value, String page, String element) {
        return switch (type.toLowerCase()) {
            case "id"               -> By.id(value);
            case "name"             -> By.name(value);
            case "classname", "class" -> By.className(value);
            case "tagname", "tag"   -> By.tagName(value);
            case "xpath"            -> By.xpath(value);
            case "css"              -> By.cssSelector(value);
            case "linktext"         -> By.linkText(value);
            case "partiallinktext"  -> By.partialLinkText(value);
            case "accessibilityid"  -> AppiumBy.accessibilityId(value);
            case "androiduiautomator", "uiautomator" -> AppiumBy.androidUIAutomator(value);
            case "iospredicate", "predicate"        -> AppiumBy.iOSNsPredicateString(value);
            case "iosclasschain", "classchain"      -> AppiumBy.iOSClassChain(value);
            default -> throw new IllegalArgumentException(
                    "Unsupported locator type '" + type
                  + "' for " + page + "." + element);
        };
    }
}
