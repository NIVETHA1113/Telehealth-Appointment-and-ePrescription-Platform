package com.telehealth.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class PropertyUtil {

    // Reads database configuration and generates connection URL
    public static String getPropertyString(String fileName)
            throws IOException {

        Properties properties = new Properties();

        // Try-with-resources automatically closes InputStream
        try (InputStream input = PropertyUtil.class
                .getClassLoader()
                .getResourceAsStream(fileName)) {

            if (input == null) {
                throw new IOException(
                    "Properties file not found: " + fileName);
            }

            properties.load(input);
        }

        String hostname = properties.getProperty("hostname");
        String port = properties.getProperty("port");
        String dbname = properties.getProperty("dbname");
        String username = properties.getProperty("username");
        String password = properties.getProperty("password");

        // Construct JDBC connection string
        return "jdbc:mysql://" + hostname + ":" + port
                + "/" + dbname
                + "?user=" + username
                + "&password=" + password;
    }
}