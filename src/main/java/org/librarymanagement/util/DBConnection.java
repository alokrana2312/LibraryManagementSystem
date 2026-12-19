
package org.librarymanagement.util;

// Import classes required for database connection.
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Read database details from environment variables.
    private static final String URL =
            System.getenv("DB_URL");

    private static final String USER =
            System.getenv("DB_USER");

    private static final String PASSWORD =
            System.getenv("DB_PASSWORD");

    // Create and return database connection.
    public static Connection getConnection() throws SQLException {

        // Check if database configuration is available.
        if (URL == null || USER == null || PASSWORD == null) {
            throw new SQLException(
                    "Database environment variables are missing."
            );
        }

        // Establish database connection.
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
