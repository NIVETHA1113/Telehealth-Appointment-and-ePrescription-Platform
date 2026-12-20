package com.telehealth.util;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Establishes connection with MySQL database
    public static Connection getConnection()
            throws SQLException, IOException {

        String connectionString =
                PropertyUtil.getPropertyString("db.properties");

        return DriverManager.getConnection(connectionString);
    }
}
