package ai.withtatva.connect.base;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    private static final Properties P = new Properties();
    private static final Properties DOT_ENV = new Properties();
    static {
        try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
            P.load(in);
        } catch (Exception e) {
            throw new IllegalStateException("config.properties not loaded", e);
        }
        // Machine-specific values belong in this ignored file, never in the shared defaults.
        try (InputStream in = Config.class.getResourceAsStream("/config.local.properties")) {
            if (in != null) P.load(in);
        } catch (Exception e) {
            throw new IllegalStateException("config.local.properties could not be loaded", e);
        }
        loadDotEnv();
    }
    /** System properties override OS environment, .env, local config, and shared defaults. */
    public static String get(String key) {
        String value = System.getProperty(key);
        if (value != null) return value;
        value = System.getenv(environmentName(key));
        if (value != null) return value;
        value = DOT_ENV.getProperty(environmentName(key));
        return value != null ? value : P.getProperty(key);
    }

    private static void loadDotEnv() {
        Path envFile = Path.of(".env");
        if (!Files.isRegularFile(envFile)) return;
        try {
            for (String rawLine : Files.readAllLines(envFile, StandardCharsets.UTF_8)) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int separator = line.indexOf('=');
                if (separator <= 0) continue;
                String name = line.substring(0, separator).trim();
                String value = line.substring(separator + 1).trim();
                if ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }
                DOT_ENV.setProperty(name, value);
            }
        } catch (Exception e) {
            throw new IllegalStateException(".env could not be loaded", e);
        }
    }

    private static String environmentName(String key) {
        return key.replaceAll("([a-z0-9])([A-Z])", "$1_$2")
                .replace('.', '_')
                .replace('-', '_')
                .toUpperCase(java.util.Locale.ROOT);
    }
}
