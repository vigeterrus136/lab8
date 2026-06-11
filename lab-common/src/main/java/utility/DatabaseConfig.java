package utility;

/**
 * Настройки подключения к PostgreSQL.
 */
public class DatabaseConfig {
    private final String url;
    private final String user;
    private final String password;

    public DatabaseConfig(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static DatabaseConfig fromEnvironment() {
        String host = getEnv("DB_HOST", getEnv("PGHOST", "pg"));
        String port = getEnv("DB_PORT", getEnv("PGPORT", "5432"));
        String database = getEnv("DB_NAME", getEnv("PGDATABASE", "studs"));
        String user = getEnv("DB_USER", getEnv("PGUSER", System.getProperty("user.name")));
        String password = getEnv("DB_PASSWORD", getEnv("PGPASSWORD", ""));
        String url = "jdbc:postgresql://" + host + ":" + port + "/" + database;
        return new DatabaseConfig(url, user, password);
    }

    private static String getEnv(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value;
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }
}
