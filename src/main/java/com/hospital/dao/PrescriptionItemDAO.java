
package com.hospital.dao;

import com.hospital.database.DBConnection;
import com.hospital.models.PrescriptionItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PrescriptionItemDAO {

    private String role = "";

    // Set user role
    public void setRole(String role) {
        this.role = role == null ? "" : role.trim();
    }

    // Check prescription item access
    private boolean canAccessPrescriptionItems() {
        return role.equalsIgnoreCase("Admin")
                || role.equalsIgnoreCase("Doctor")
                || role.equalsIgnoreCase("Pharmacist");
    }

    // Check prescription item management permission
    private boolean canManagePrescriptionItems() {
        return canAccessPrescriptionItems();
    }

    // Check prescription item deletion permission
    private boolean canDeletePrescriptionItems() {
        return role.equalsIgnoreCase("Admin");
    }

    // Add a new prescription item
    public boolean addPrescriptionItem(PrescriptionItem item) {

        if (!canManagePrescriptionItems()) {
            System.out.println("ACCESS DENIED: You cannot add prescription items.");
            return false;
        }

        String sql = "INSERT INTO prescriptions_items "
                + "(prescription_id, medicine_id, dosage, frequency, duration) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, item.getPrescriptionId());
            pst.setInt(2, item.getMedicineId());
            pst.setString(3, item.getDosage());
            pst.setString(4, item.getFrequency());
            pst.setString(5, item.getDuration());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding prescription item: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Update an existing prescription item
    public boolean updatePrescriptionItem(PrescriptionItem item) {

        if (!canManagePrescriptionItems()) {
            System.out.println("ACCESS DENIED: You cannot update prescription items.");
            return false;
        }

        String sql = "UPDATE prescriptions_items SET "
                + "prescription_id = ?, medicine_id = ?, "
                + "dosage = ?, frequency = ?, duration = ? "
                + "WHERE item_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, item.getPrescriptionId());
            pst.setInt(2, item.getMedicineId());
            pst.setString(3, item.getDosage());
            pst.setString(4, item.getFrequency());
            pst.setString(5, item.getDuration());
            pst.setInt(6, item.getItemId());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating prescription item: " + e.getMessage());
            return false;
        }
    }

    // Delete a prescription item
    public boolean deletePrescriptionItem(int itemId) {

        if (!canDeletePrescriptionItems()) {
            System.out.println("ACCESS DENIED: Only Admin can delete prescription items.");
            return false;
        }

        String sql = "DELETE FROM prescriptions_items WHERE item_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, itemId);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting prescription item: " + e.getMessage());
            return false;
        }
    }

    // Retrieve all prescription items
    public List<PrescriptionItem> getAllPrescriptionItems() {

        List<PrescriptionItem> items = new ArrayList<>();

        if (!canAccessPrescriptionItems()) {
            System.out.println("ACCESS DENIED: You cannot view prescription items.");
            return items;
        }

        String sql = "SELECT * FROM prescriptions_items ORDER BY item_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                PrescriptionItem item = new PrescriptionItem(
                        rs.getInt("prescription_id"),
                        rs.getInt("medicine_id"),
                        rs.getString("dosage"),
                        rs.getString("frequency"),
                        rs.getString("duration")
                );

                item.setItemId(rs.getInt("item_id"));

                items.add(item);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving prescription items: " + e.getMessage());
        }

        return items;
    }

    // Search prescription items
    public List<PrescriptionItem> searchPrescriptionItems(String keyword) {

        List<PrescriptionItem> items = new ArrayList<>();

        if (!canAccessPrescriptionItems()) {
            System.out.println("ACCESS DENIED: You cannot search prescription items.");
            return items;
        }

        String sql = "SELECT * FROM prescriptions_items "
                + "WHERE CAST(item_id AS CHAR) LIKE ? "
                + "OR CAST(prescription_id AS CHAR) LIKE ? "
                + "OR CAST(medicine_id AS CHAR) LIKE ? "
                + "OR dosage LIKE ? "
                + "OR frequency LIKE ? "
                + "OR duration LIKE ? "
                + "ORDER BY item_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            String search = "%"
                    + (keyword == null ? "" : keyword.trim())
                    + "%";

            for (int i = 1; i <= 6; i++) {
                pst.setString(i, search);
            }

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    PrescriptionItem item = new PrescriptionItem(
                            rs.getInt("prescription_id"),
                            rs.getInt("medicine_id"),
                            rs.getString("dosage"),
                            rs.getString("frequency"),
                            rs.getString("duration")
                    );

                    item.setItemId(rs.getInt("item_id"));

                    items.add(item);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching prescription items: " + e.getMessage());
        }

        return items;
    }
}
