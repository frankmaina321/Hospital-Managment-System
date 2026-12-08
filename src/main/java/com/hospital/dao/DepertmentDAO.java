
package com.hospital.dao;

import com.hospital.database.DBConnection;
import com.hospital.models.Depertment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DepertmentDAO {

    private String role = "";

    // Set the currently logged-in user's role
    public void setRole(String role) {
        this.role = role == null ? "" : role.trim();
    }

    // Admin and Receptionist can view departments
    private boolean canAccessDepartments() {
        return role.equalsIgnoreCase("Admin")
                || role.equalsIgnoreCase("Receptionist");
    }

    // Only Admin can manage departments
    private boolean canManageDepartments() {
        return role.equalsIgnoreCase("Admin");
    }

    // Add department
    public boolean addDepertment(Depertment department) {

        if (!canManageDepartments()) {
            System.out.println("Access denied: Only Admin can add departments.");
            return false;
        }

        String sql = "INSERT INTO departments "
                + "(depertment_name, description) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, department.getDepertmentName());
            ps.setString(2, department.getDescription());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding department: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve all departments
    public List<Depertment> getAllDepertments() {

        List<Depertment> departments = new ArrayList<>();

        if (!canAccessDepartments()) {
            System.out.println("Access denied: Cannot view departments.");
            return departments;
        }

        String sql = "SELECT * FROM departments ORDER BY depertment_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                departments.add(new Depertment(
                        rs.getInt("depertment_id"),
                        rs.getString("depertment_name"),
                        rs.getString("description")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving departments: "
                    + e.getMessage());
            e.printStackTrace();
        }

        return departments;
    }

    // Search departments
    public List<Depertment> searchDepertments(String keyword) {

        List<Depertment> departments = new ArrayList<>();

        if (!canAccessDepartments()) {
            System.out.println("Access denied: Cannot search departments.");
            return departments;
        }

        String sql = "SELECT * FROM departments "
                + "WHERE depertment_name LIKE ? "
                + "OR description LIKE ? "
                + "ORDER BY depertment_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String searchValue = "%"
                    + (keyword == null ? "" : keyword.trim()) + "%";

            ps.setString(1, searchValue);
            ps.setString(2, searchValue);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    departments.add(new Depertment(
                            rs.getInt("depertment_id"),
                            rs.getString("depertment_name"),
                            rs.getString("description")
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching departments: "
                    + e.getMessage());
            e.printStackTrace();
        }

        return departments;
    }

    // Update department
    public boolean updateDepartment(Depertment department) {

        if (!canManageDepartments()) {
            System.out.println("Access denied: Only Admin can update departments.");
            return false;
        }

        String sql = "UPDATE departments SET "
                + "depertment_name = ?, description = ? "
                + "WHERE depertment_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, department.getDepertmentName());
            ps.setString(2, department.getDescription());
            ps.setInt(3, department.getDepertmentId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating department: "
                    + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Compatibility method for code using the alternate method name
    public boolean updateDepertment(Depertment department) {
        return updateDepartment(department);
    }

    // Delete department
    public boolean deleteDepertment(int departmentId) {

        if (!canManageDepartments()) {
            System.out.println("Access denied: Only Admin can delete departments.");
            return false;
        }

        String sql = "DELETE FROM departments WHERE depertment_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, departmentId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting department: "
                    + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}