package config;
import java.sql.Connection;


public class TestConnection {
    public static void main(String[] args) throws Exception {
        try (Connection connection = DBConnection.getConnection()) {
            System.out.println("Connected to: " + connection.getCatalog());
        }
    }
}