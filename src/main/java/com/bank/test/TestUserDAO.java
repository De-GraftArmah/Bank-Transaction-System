package com.bank.test;

import com.bank.dao.UserDAO;
import com.bank.models.User;
import com.bank.utils.DatabaseConnection;

import java.sql.Connection;

public class TestUserDAO {
    public static void main(String[] args) {
        System.out.println("=== Testing User Registration ===\n");

        UserDAO userDAO = new UserDAO();

        // Create a test user
        User testUser = new User("jane_smith", "password456", "Jane Smith", "jane@email.com");

        // Register
        boolean registered = userDAO.registerUser(testUser);

        if (registered) {
            System.out.println("✅ User registered successfully!");

            // Login
            User loggedIn = userDAO.loginUser("jane_smith", "password456");

            if (loggedIn != null) {
                System.out.println("✅ Login successful!");
                System.out.println("Welcome " + loggedIn.getFullName());
            } else {
                System.out.println("❌ Login failed");
            }
        } else {
            System.out.println("❌ Registration failed - user might already exist");
        }
    }
}