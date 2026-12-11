
package com.autoxpress;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {

    private static final String URL =
            // Use IPv4 explicitly so MySQL matches the admin@127.0.0.1 account
            // created by database/setup.sql on machines where localhost resolves
            // to IPv6 (::1).
            "jdbc:mysql://127.0.0.1:3306/autoxpress_db"
                    + "?useSSL=false"
                    + "&serverTimezone=Africa/Kampala"
                    + "&allowPublicKeyRetrieval=true";

    // Keep the desktop client connection aligned with database/setup.sql.
    private static final String USER = configuredValue("AUTOXPRESS_DB_USER", "admin");

    // Use the same new password you set in MySQL Workbench
    private static final String PASSWORD = configuredValue("AUTOXPRESS_DB_PASSWORD", "TEMP123");

    private DatabaseConnection() {
        // Prevent creating objects of this class
    }

    private static String configuredValue(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static String getConfiguredUrl() {
        return URL;
    }
}
