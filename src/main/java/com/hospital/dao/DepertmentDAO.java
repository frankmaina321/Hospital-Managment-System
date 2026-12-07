
package com.hospital.dao;

import com.hospital.database.DBConnection;
import com.hospital.models.Depertment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepertmentDAO {

    // Add department
    public boolean addDepertment(Depertment department) {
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

        String sql = "SELECT * FROM departments ORDER BY depertment_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Depertment department = new Depertment(
                        rs.getInt("depertment_id"),
                        rs.getString("depertment_name"),
                        rs.getString("description")
                );

                departments.add(department);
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

        String sql = "SELECT * FROM departments "
                + "WHERE depertment_name LIKE ? "
                + "OR description LIKE ? "
                + "ORDER BY depertment_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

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

    // Delete department
    public boolean deleteDepertment(int departmentId) {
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

    public boolean updateDepertment(Depertment depertment) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}

