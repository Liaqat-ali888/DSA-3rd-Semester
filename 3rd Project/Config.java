package lifelink;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/** Reads settings from config.properties (kept out of GitHub) or environment variables. */
public class Config {
    private static final Properties PROPS = new Properties();

    static {
        String path = System.getProperty("lifelink.config", "config.properties");
        try (FileInputStream in = new FileInputStream(path)) {
            PROPS.load(in);
        } catch (IOException e) {
            // No file: environment variables or defaults are used.
        }
    }

    private static String get(String key, String envName, String fallback) {
        String value = PROPS.getProperty(key);
        if (value == null || value.length() == 0) value = System.getenv(envName);
        if (value == null || value.length() == 0) value = fallback;
        return value;
    }

    public static String dbUrl()      { return get("db.url", "LIFELINK_DB_URL", "jdbc:mysql://localhost:3306/lifelink"); }
    public static String dbUser()     { return get("db.user", "LIFELINK_DB_USER", "root"); }
    public static String dbPassword() { return get("db.password", "LIFELINK_DB_PASSWORD", ""); }
    public static String adminKey()   { return get("admin.key", "LIFELINK_ADMIN_KEY", ""); }
}
