package id.unsil.lostfound.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Single MySQL connection provider.
 *
 * Configure either the constants below, JVM properties, or environment variables.
 * JVM property names: lostfound.db.url, lostfound.db.user, lostfound.db.password.
 * Environment variable names: LOSTFOUND_DB_URL, LOSTFOUND_DB_USER, LOSTFOUND_DB_PASSWORD.
 */
public final class DatabaseConnection {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/smart_lost_found"
            + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true&characterEncoding=utf8";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        String url = setting("lostfound.db.url", "LOSTFOUND_DB_URL", DEFAULT_URL);
        String user = setting("lostfound.db.user", "LOSTFOUND_DB_USER", DEFAULT_USER);
        String password = setting("lostfound.db.password", "LOSTFOUND_DB_PASSWORD", DEFAULT_PASSWORD);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Driver MySQL tidak ditemukan. Periksa dependency mysql-connector-j pada pom.xml.", ex);
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static String setting(String property, String environment, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) value = System.getenv(environment);
        return value == null ? fallback : value;
    }
}
