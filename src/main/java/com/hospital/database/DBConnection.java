
package com.hospital.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static String getRequiredSetting(String name)
            throws SQLException {

        String value = System.getenv(name);

        if (value == null || value.trim().isEmpty()) {
            throw new SQLException(
                    "Missing required database configuration: " + name
            );
        }

        return value.trim();
    }

    public static Connection getConnection() throws SQLException {

        String url = getRequiredSetting("HOSPITAL_DB_URL");
        String user = getRequiredSetting("HOSPITAL_DB_USER");
        String password = getRequiredSetting("HOSPITAL_DB_PASSWORD");

        return DriverManager.getConnection(url, user, password);
    }
}
