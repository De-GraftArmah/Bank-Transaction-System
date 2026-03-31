package com.bank.dao;

import com.bank.models.Account;
import com.bank.utils.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Random;

public class AccountDAO {

    public boolean createAccount(int userId, String accountType) {
        String accountNumber = generateAccountNumber();
        String query = "INSERT INTO accounts (account_number, user_id, account_type, balance) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, accountNumber);
            pstmt.setInt(2, userId);
            pstmt.setString(3, accountType);
            pstmt.setBigDecimal(4, new BigDecimal("1000.00"));

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error creating account: " + e.getMessage());
            return false;
        }
    }

    public Account getAccountByUserId(int userId) {
        String query = "SELECT * FROM accounts WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Account account = new Account();
                account.setAccountNumber(rs.getString("account_number"));
                account.setUserId(rs.getInt("user_id"));
                account.setAccountType(rs.getString("account_type"));
                account.setBalance(rs.getBigDecimal("balance"));
                return account;
            }

        } catch (SQLException e) {
            System.err.println("Error getting account: " + e.getMessage());
        }

        return null;
    }

    public boolean updateBalance(String accountNumber, BigDecimal newBalance) {
        String query = "UPDATE accounts SET balance = ? WHERE account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setBigDecimal(1, newBalance);
            pstmt.setString(2, accountNumber);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error updating balance: " + e.getMessage());
            return false;
        }
    }

    public boolean deposit(String accountNumber, BigDecimal amount) {
        String query = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setBigDecimal(1, amount);
            pstmt.setString(2, accountNumber);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error depositing: " + e.getMessage());
            return false;
        }
    }

    public boolean withdraw(String accountNumber, BigDecimal amount) {
        String query = "UPDATE accounts SET balance = balance - ? WHERE account_number = ? AND balance >= ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setBigDecimal(1, amount);
            pstmt.setString(2, accountNumber);
            pstmt.setBigDecimal(3, amount);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error withdrawing: " + e.getMessage());
            return false;
        }
    }

    private String generateAccountNumber() {
        Random random = new Random();
        return "ACC" + (10000000 + random.nextInt(90000000));
    }
}