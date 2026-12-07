

package com.hospital.dao;

import com.hospital.database.DBConnection;
import com.hospital.models.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class UserDAO {

    private static final int ITERATIONS = 210000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private final SecureRandom random = new SecureRandom();

    // Generate a secure password hash
    private String hashPassword(char[] password) throws Exception {

        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);

        KeySpec spec = new PBEKeySpec(
                password, salt, ITERATIONS, KEY_LENGTH
        );

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        return ITERATIONS + ":"
                + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    // Verify a password against its stored hash
    private boolean verifyPassword(char[] password,
                                   String storedHash) throws Exception {

        String[] parts = storedHash.split(":");

        if (parts.length != 3) {
            return false;
        }

        int iterations = Integer.parseInt(parts[0]);

        if (iterations < 100000 || iterations > 1000000) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(parts[1]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[2]);

        if (salt.length != SALT_LENGTH || expectedHash.length != 32) {
            return false;
        }

        KeySpec spec = new PBEKeySpec(
                password, salt, iterations, KEY_LENGTH
        );

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] actualHash = factory.generateSecret(spec).getEncoded();

        if (actualHash.length != expectedHash.length) {
            return false;
        }

        int difference = 0;

        for (int i = 0; i < actualHash.length; i++) {
            difference |= actualHash[i] ^ expectedHash[i];
        }

        return difference == 0;
    }

    // Register a new user
    public boolean addUser(User user, char[] password) {

        String sql = "INSERT INTO users "
                + "(username, password_hash, role) "
                + "VALUES (?, ?, ?)";

        try {

            String passwordHash = hashPassword(password);

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(sql)) {

                pst.setString(1, user.getUsername());
                pst.setString(2, passwordHash);
                pst.setString(3, user.getRole());

                return pst.executeUpdate() > 0;
            }

        } catch (Exception e) {

            System.out.println("Error adding user: " + e.getMessage());
            return false;

        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }

    // Authenticate a user
    public User login(String username, char[] password) {

        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, username);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    String storedHash = rs.getString("password_hash");

                    if (verifyPassword(password, storedHash)) {

                        return new User(
                                rs.getInt("user_id"),
                                rs.getString("username"),
                                storedHash,
                                rs.getString("role"),
                                rs.getTimestamp("created_at")
                        );
                    }
                }
            }

        } catch (Exception e) {

            System.out.println("Login error: " + e.getMessage());

        } finally {
            java.util.Arrays.fill(password, '\0');
        }

        return null;
    }

    // Update username and role
    public boolean updateUser(User user) {

        String sql = "UPDATE users SET username = ?, role = ? "
                + "WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, user.getUsername());
            pst.setString(2, user.getRole());
            pst.setInt(3, user.getUserId());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {

            System.out.println("Error updating user: " + e.getMessage());
            return false;
        }
    }

    // Update a user's password
    public boolean updatePassword(int userId, char[] newPassword) {

        String sql = "UPDATE users SET password_hash = ? "
                + "WHERE user_id = ?";

        try {

            String passwordHash = hashPassword(newPassword);

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(sql)) {

                pst.setString(1, passwordHash);
                pst.setInt(2, userId);

                return pst.executeUpdate() > 0;
            }

        } catch (Exception e) {

            System.out.println("Error updating password: " + e.getMessage());
            return false;

        } finally {
            java.util.Arrays.fill(newPassword, '\0');
        }
    }

    // Delete a user
    public boolean deleteUser(int userId) {

        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {

            System.out.println("Error deleting user: " + e.getMessage());
            return false;
        }
    }

    // Retrieve all users
    public List<User> getAllUsers() {

        List<User> users = new ArrayList<>();

        String sql = "SELECT user_id, username, password_hash, "
                + "role, created_at FROM users ORDER BY user_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("role"),
                        rs.getTimestamp("created_at")
                );

                users.add(user);
            }

        } catch (SQLException e) {

            System.out.println("Error retrieving users: " + e.getMessage());
        }

        return users;
    }

    // Search users
    public List<User> searchUsers(String keyword) {

        List<User> users = new ArrayList<>();

        String sql = "SELECT user_id, username, password_hash, "
                + "role, created_at FROM users "
                + "WHERE CAST(user_id AS CHAR) LIKE ? "
                + "OR username LIKE ? OR role LIKE ? "
                + "ORDER BY user_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            String value = "%" + keyword + "%";

            pst.setString(1, value);
            pst.setString(2, value);
            pst.setString(3, value);

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    users.add(new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getString("role"),
                            rs.getTimestamp("created_at")
                    ));
                }
            }

        } catch (SQLException e) {

            System.out.println("Error searching users: " + e.getMessage());
        }

        return users;
    }
}