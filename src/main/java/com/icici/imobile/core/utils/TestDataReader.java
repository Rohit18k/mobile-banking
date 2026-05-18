package com.icici.imobile.core.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icici.imobile.core.config.ConfigManager;
import com.icici.imobile.testdata.Account;
import com.icici.imobile.testdata.Beneficiary;
import com.icici.imobile.testdata.User;
import lombok.extern.log4j.Log4j2;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * Reads JSON test data files from <code>src/test/resources/testdata/</code>
 * and binds them to typed model objects.
 */
@Log4j2
public final class TestDataReader {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final ConfigManager CONFIG = ConfigManager.getInstance();

    private TestDataReader() { }

    /* ---------------------- Users -------------------------------------- */
    public static User getUser(String alias) {
        Map<String, User> users = readMap(CONFIG.get("testdata.users.file", "users.json"),
                new TypeReference<>() {});
        User u = users.get(alias);
        if (u == null) {
            throw new IllegalArgumentException("User not found in testdata: " + alias);
        }
        return u;
    }

    /* ---------------------- Beneficiaries ----------------------------- */
    public static Beneficiary getBeneficiary(String alias) {
        Map<String, Beneficiary> map = readMap(
                CONFIG.get("testdata.beneficiaries.file", "beneficiaries.json"),
                new TypeReference<>() {});
        Beneficiary b = map.get(alias);
        if (b == null) {
            throw new IllegalArgumentException("Beneficiary not found: " + alias);
        }
        return b;
    }

    /* ---------------------- Accounts ---------------------------------- */
    public static List<Account> getAccountsForUser(String userAlias) {
        Map<String, List<Account>> map = readMap(
                CONFIG.get("testdata.accounts.file", "accounts.json"),
                new TypeReference<>() {});
        return map.getOrDefault(userAlias, List.of());
    }

    /* ---------------------- Generic ----------------------------------- */
    public static <T> T readJson(String fileName, Class<T> clazz) {
        try (InputStream in = open(fileName)) {
            return MAPPER.readValue(in, clazz);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read JSON: " + fileName, e);
        }
    }

    private static <T> T readMap(String fileName, TypeReference<T> typeRef) {
        try (InputStream in = open(fileName)) {
            return MAPPER.readValue(in, typeRef);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read JSON: " + fileName, e);
        }
    }

    private static InputStream open(String fileName) throws IOException {
        // 1. Try classpath (testdata/<file>)
        InputStream in = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream("testdata/" + fileName);
        if (in != null) return in;

        // 2. Try filesystem (src/test/resources/testdata/<file>)
        File f = new File(CONFIG.get("testdata.path", "src/test/resources/testdata"), fileName);
        if (f.exists()) {
            log.debug("Reading testdata from filesystem: {}", f.getAbsolutePath());
            return new java.io.FileInputStream(f);
        }
        throw new IOException("Test data file not found: " + fileName);
    }
}
