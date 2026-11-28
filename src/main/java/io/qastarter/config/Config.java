package io.qastarter.config;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;

/**
 * Single source of truth for runtime configuration.
 *
 * <p>Resolution order (first match wins):
 * <ol>
 *   <li>JVM system property, e.g. {@code -Dbase.url=https://staging.example.com}</li>
 *   <li>Environment variable, upper-cased with dots replaced by underscores, e.g. {@code BASE_URL}</li>
 *   <li>{@code config/<env>.properties} on the classpath, where env comes from {@code -Denv=} (default {@code default})</li>
 *   <li>{@code config/default.properties}</li>
 * </ol>
 *
 * <p>Secrets (real passwords, API tokens, grid keys) must never be committed. Provide them through
 * environment variables or CI secret stores; this class picks them up via rule 2.
 */
public final class Config {

    private static final Properties PROPERTIES = load();

    private Config() {
    }

    private static Properties load() {
        Properties props = new Properties();
        readInto(props, "config/default.properties", true);
        String env = System.getProperty("env", System.getenv().getOrDefault("ENV", "default"));
        if (!"default".equals(env)) {
            readInto(props, "config/" + env + ".properties", true);
        }
        return props;
    }

    private static void readInto(Properties props, String resource, boolean required) {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                if (required) {
                    throw new IllegalStateException("Config file not found on classpath: " + resource);
                }
                return;
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config file " + resource, e);
        }
    }

    /** Returns the resolved value or empty if the key is not defined anywhere. */
    public static Optional<String> find(String key) {
        String sys = System.getProperty(key);
        if (isSet(sys)) {
            return Optional.of(sys.trim());
        }
        String envValue = System.getenv(key.toUpperCase(Locale.ROOT).replace('.', '_'));
        if (isSet(envValue)) {
            return Optional.of(envValue.trim());
        }
        String fileValue = PROPERTIES.getProperty(key);
        return isSet(fileValue) ? Optional.of(fileValue.trim()) : Optional.empty();
    }

    /** Returns the resolved value or fails fast with a clear message. */
    public static String get(String key) {
        return find(key).orElseThrow(() -> new IllegalStateException(
                "Missing required config '" + key + "'. Set it with -D" + key + "=..., the "
                        + key.toUpperCase(Locale.ROOT).replace('.', '_') + " env var, or a properties file."));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static int getInt(String key) {
        String raw = get(key);
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Config '" + key + "' must be an integer but was '" + raw + "'", e);
        }
    }

    public static Duration getSeconds(String key) {
        return Duration.ofSeconds(getInt(key));
    }

    // ----- Typed accessors for commonly used keys -----

    public static String baseUrl() {
        String url = get("base.url");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static BrowserType browser() {
        return BrowserType.from(get("browser"));
    }

    public static boolean headless() {
        return getBoolean("headless");
    }

    public static Duration explicitWait() {
        return getSeconds("wait.explicit.seconds");
    }

    public static Duration pageLoadTimeout() {
        return getSeconds("wait.pageload.seconds");
    }

    /** Remote Selenium Grid / cloud endpoint. Empty means run a local browser. */
    public static Optional<String> gridUrl() {
        return find("grid.url");
    }

    private static boolean isSet(String value) {
        return value != null && !value.isBlank();
    }
}
