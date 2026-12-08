
package com.hospital.dao;

import com.hospital.database.DBConnection;
import com.hospital.models.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.security.MessageDigest;
import java.security.SecureRandom;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class UserDAO {

    private static final int SALT_LENGTH = 16;
    private static final int ITERATIONS = 210000;
    private static final int KEY_LENGTH = 256;

    private final SecureRandom random = new SecureRandom();

    private String role = "";

    // SET CURRENT USER ROLE
    public void setRole(String role) {
        this.role = role == null ? "" : role.trim();
    }

    // ONLY ADMIN CAN MANAGE USERS
    private boolean canManageUsers() {
        return role.equalsIgnoreCase("Admin");
    }

    // VALIDATE USER ROLES
    private boolean isValidRole(String role) {

        if (role == null) {
            return false;
        }

        return role.equalsIgnoreCase("Admin")
                || role.equalsIgnoreCase("Receptionist")
                || role.equalsIgnoreCase("Doctor")
                || role.equalsIgnoreCase("Pharmacist")
                || role.equalsIgnoreCase("Accountant");
    }

    // GENERATE SECURE PASSWORD HASH
    private String hashPassword(char[] password) throws Exception {

        if (password == null || password.length == 0) {
            throw new IllegalArgumentException(
                    "Password cannot be empty."
            );
        }

        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password, salt, ITERATIONS, KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] hash =
                    factory.generateSecret(spec).getEncoded();

            return ITERATIONS + ":"
                    + Base64.getEncoder().encodeToString(salt) + ":"
                    + Base64.getEncoder().encodeToString(hash);

        } finally {
            spec.clearPassword();
        }
    }

    // VERIFY PASSWORD
    private boolean verifyPassword(
            char[] password, String storedHash) throws Exception {

        if (password == null || storedHash == null) {
            return false;
        }

        String[] parts = storedHash.split(":");

        if (parts.length != 3) {
            return false;
        }

        int iterations;

        try {
            iterations = Integer.parseInt(parts[0]);
        } catch (NumberFormatException e) {
            return false;
        }

        if (iterations < 100000 || iterations > 1000000) {
            return false;
        }

        byte[] salt;
        byte[] expectedHash;

        try {
            salt = Base64.getDecoder().decode(parts[1]);
            expectedHash = Base64.getDecoder().decode(parts[2]);
        } catch (IllegalArgumentException e) {
            return false;
        }

        if (salt.length != SALT_LENGTH
                || expectedHash.length != 32) {
            return false;
        }

        PBEKeySpec spec = new PBEKeySpec(
                password, salt, iterations, KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] actualHash =
                    factory.generateSecret(spec).getEncoded();

            return MessageDigest.isEqual(
                    actualHash, expectedHash
            );

        } finally {
            spec.clearPassword();
        }
    }

    // ADD NEW USER - ADMIN ONLY
    public boolean addUser(User user, char[] password) {

        try {

            if (!canManageUsers()) {
                System.out.println(
                        "Access denied: Only Admin can add users."
                );
                return false;
            }

            if (user == null
                    || user.getUsername() == null
                    || user.getUsername().trim().isEmpty()
                    || !isValidRole(user.getRole())) {

                System.out.println("Invalid user details.");
                return false;
            }

            String passwordHash = hashPassword(password);

            String sql = "INSERT INTO users "
                    + "(username, password_hash, role) "
                    + "VALUES (?, ?, ?)";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(sql)) {

                pst.setString(1, user.getUsername().trim());
                pst.setString(2, passwordHash);
                pst.setString(3, user.getRole());

                return pst.executeUpdate() > 0;
            }

        } catch (Exception e) {
            System.out.println(
                    "Add user error: " + e.getMessage()
            );
            return false;

        } finally {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
        }
    }

    // LOGIN - AVAILABLE TO ALL USERS
    public User login(String username, char[] password) {

        if (username == null || username.trim().isEmpty()
                || password == null) {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
            return null;
        }

        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, username.trim());

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    String storedHash =
                            rs.getString("password_hash");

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
            System.out.println(
                    "Login error: " + e.getMessage()
            );

        } finally {
            Arrays.fill(password, '\0');
        }

        return null;
    }

    // UPDATE USER DETAILS - ADMIN ONLY
    public boolean updateUser(User user) {

        if (!canManageUsers()) {
            System.out.println(
                    "Access denied: Only Admin can update users."
            );
            return false;
        }

        if (user == null
                || user.getUsername() == null
                || user.getUsername().trim().isEmpty()
                || !isValidRole(user.getRole())) {

            System.out.println("Invalid user details.");
            return false;
        }

        String sql = "UPDATE users SET username = ?, role = ? "
                + "WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, user.getUsername().trim());
            pst.setString(2, user.getRole());
            pst.setInt(3, user.getUserId());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println(
                    "Update user error: " + e.getMessage()
            );
            return false;
        }
    }

    // UPDATE PASSWORD - ADMIN ONLY
    public boolean updatePassword(int userId, char[] newPassword) {

        try {

            if (!canManageUsers()) {
                System.out.println(
                        "Access denied: Only Admin can update passwords."
                );
                return false;
            }

            String passwordHash = hashPassword(newPassword);

            String sql = "UPDATE users SET password_hash = ? "
                    + "WHERE user_id = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(sql)) {

                pst.setString(1, passwordHash);
                pst.setInt(2, userId);

                return pst.executeUpdate() > 0;
            }

        } catch (Exception e) {
            System.out.println(
                    "Password update error: " + e.getMessage()
            );
            return false;

        } finally {
            if (newPassword != null) {
                Arrays.fill(newPassword, '\0');
            }
        }
    }

    // DELETE USER - ADMIN ONLY
    public boolean deleteUser(int userId) {

        if (!canManageUsers()) {
            System.out.println(
                    "Access denied: Only Admin can delete users."
            );
            return false;
        }

        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println(
                    "Delete user error: " + e.getMessage()
            );
            return false;
        }
    }

    // GET ALL USERS - ADMIN ONLY
    public List<User> getAllUsers() {

        List<User> users = new ArrayList<>();

        if (!canManageUsers()) {
            System.out.println(
                    "Access denied: Only Admin can view users."
            );
            return users;
        }

        // Do not retrieve password_hash when displaying users.
        String sql = "SELECT user_id, username, role, created_at "
                + "FROM users ORDER BY user_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                users.add(new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        "",
                        rs.getString("role"),
                        rs.getTimestamp("created_at")
                ));
            }

        } catch (SQLException e) {
            System.out.println(
                    "Get users error: " + e.getMessage()
            );
        }

        return users;
    }

    // SEARCH USERS - ADMIN ONLY
    public List<User> searchUsers(String keyword) {

        List<User> users = new ArrayList<>();

        if (!canManageUsers()) {
            System.out.println(
                    "Access denied: Only Admin can search users."
            );
            return users;
        }

        String sql = "SELECT user_id, username, role, created_at "
                + "FROM users "
                + "WHERE username LIKE ? OR role LIKE ? "
                + "ORDER BY user_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            String search = "%"
                    + (keyword == null ? "" : keyword) + "%";

            pst.setString(1, search);
            pst.setString(2, search);

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    users.add(new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            "",
                            rs.getString("role"),
                            rs.getTimestamp("created_at")
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Search users error: " + e.getMessage()
            );
        }

        return users;
    }
}