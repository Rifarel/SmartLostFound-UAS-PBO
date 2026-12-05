package id.unsil.lostfound.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Central JDBC connection provider for the MySQL database. */
public final class DatabaseConnection {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/smart_lost_found"
            + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true&characterEncoding=utf8";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = ""; // Isi jika MySQL XAMPP Anda memakai password.

    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Driver MySQL tidak ditemukan. Periksa dependency mysql-connector-j pada pom.xml.", ex);
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
