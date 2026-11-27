package com.university;

import java.sql.Connection; // Imports the Connection interface
import java.sql.DriverManager; // Imports the DriverManager class to establish connections
import java.sql.SQLException; // Imports SQLException to handle database errors

// This class handles the connection to the database
public class DatabaseUtil {

    // The URL of the database. "university_db" is the name we created in Phase 1.
    // allowPublicKeyRetrieval is needed by MySQL 8's default login plugin on a local (non-SSL) server.
    private static final String URL =
            "jdbc:mysql://localhost:3306/university_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    // The default username for MySQL
    private static final String USER = "root";
    // CHANGE "your_password" TO YOUR ACTUAL MYSQL PASSWORD
    // (or set the environment variable UNIVERSITY_DB_PASSWORD so the password
    //  is not stored in the source code)
    private static final String PASSWORD =
            System.getenv().getOrDefault("UNIVERSITY_DB_PASSWORD", "your_password");

    // This method returns a Connection object. It throws SQLException if it fails.
    public static Connection getConnection() throws SQLException {
        // DriverManager attempts to connect to the database using the URL, USER, and PASSWORD
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
