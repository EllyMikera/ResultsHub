//The codes below create a connection between the database and the service

package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = System.getenv("DB_URL");
    private static final String USER = System.getenv("DB_USER");
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    public static Connection getConnection() throws SQLException {
        if (URL == null || USER == null || PASSWORD == null) {
            throw new IllegalStateException(
                "Set DB_URL, DB_USER and DB_PASSWORD environment variables");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}