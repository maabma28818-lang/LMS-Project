package com.shelfwise.dao;

import com.shelfwise.model.User;
import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UserDAO {

    // Validate login credentials (uses password_hash column)
    public boolean validateUser(String username, String password) {
        String sql = "SELECT id FROM users WHERE username=? AND password_hash=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, hashPassword(password));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            System.out.println("Error validating user: " + e.getMessage());
            return false;
        }
    }

    // Return role for a username (admin or user)
    public String getUserRole(String username) {
        String sql = "SELECT role FROM users WHERE username=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("role");
            }
        } catch (Exception e) {
            System.out.println("Error fetching role: " + e.getMessage());
        }
        return "user";
    }

    // Register a new user (stores hashed password in password_hash)
    public boolean registerUser(String username, String password) {
        if (isUsernameTaken(username)) {
            System.out.println("Username already taken: " + username);
            return false;
        }
        String sql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, 'user')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hashPassword(password));
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (Exception e) {
            System.out.println("Error registering user: " + e.getMessage());
            return false;
        }
    }

    // Check if username exists
    public boolean isUsernameTaken(String username) {
        String sql = "SELECT id FROM users WHERE username=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            System.out.println("Error checking username: " + e.getMessage());
            return true; // safe default: treat as taken if error
        }
    }

    // Optional: list users (admin debug)
    public void displayAllUsers() {
        String sql = "SELECT id, username, role FROM users";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("---- USERS ----");
            while (rs.next()) {
                System.out.printf("id=%d username=%s role=%s%n",
                        rs.getInt("id"), rs.getString("username"), rs.getString("role"));
            }
            System.out.println("---------------");
        } catch (Exception e) {
            System.out.println("Error listing users: " + e.getMessage());
        }
    }

    // SHA-256 hashing (matches your existing password_hash length 64)
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            System.out.println("Hash error: " + e.getMessage());
            return password; // fallback (not ideal)
        }
    }
}
