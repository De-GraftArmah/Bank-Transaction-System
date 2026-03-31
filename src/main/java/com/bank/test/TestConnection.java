package com.bank.test;

import com.bank.utils.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class TestConnection {
    public static void main(String[] args) {
        System.out.println("Testing database connection...");

        try {
            Connection conn = DatabaseConnection.getConnection();

            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ SUCCESS! Connected to MySQL database");
                conn.close(); // Close the connection when done
                System.out.println("Connection closed");
            } else {
                System.out.println("❌ FAILED to connect to database");
            }

        } catch (SQLException e) {
            System.out.println("❌ Connection failed: " + e.getMessage());
        }
    }
}