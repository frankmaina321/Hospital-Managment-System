
package com.hospital.dao;

import com.hospital.database.DBConnection;
import com.hospital.models.Medicine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MedicineDAO {

    private String role = "";

    // Set the currently logged-in user's role
    public void setRole(String role) {
        this.role = role == null ? "" : role.trim();
    }

    // Check whether the user can access medicines
    private boolean canAccessMedicines() {
        return role.equalsIgnoreCase("Admin")
                || role.equalsIgnoreCase("Pharmacist")
                || role.equalsIgnoreCase("Doctor");
    }

    // Check whether the user can manage medicines
    private boolean canManageMedicines() {
        return role.equalsIgnoreCase("Admin")
                || role.equalsIgnoreCase("Pharmacist");
    }

    // ==========================================
    // ADD MEDICINE
    // ==========================================

    public boolean addMedicine(Medicine medicine) {

        if (!canManageMedicines()) {
            System.out.println(
                    "Access denied: You cannot add medicines.");
            return false;
        }

        if (medicine == null) {
            return false;
        }

        String sql = "INSERT INTO medicines "
                + "(medicine_name, quantity, unit_price, expiry_date) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, medicine.getMedicineName());
            stmt.setInt(2, medicine.getQuantity());
            stmt.setBigDecimal(3, medicine.getUnitPrice());

            if (medicine.getExpiryDate() != null) {
                stmt.setDate(4,
                        java.sql.Date.valueOf(medicine.getExpiryDate()));
            } else {
                stmt.setNull(4, Types.DATE);
            }

            int rowsInserted = stmt.executeUpdate();

            System.out.println("Medicines inserted: " + rowsInserted);

            return rowsInserted > 0;

        } catch (SQLException e) {

            System.err.println("MEDICINE REGISTRATION FAILED!");
            e.printStackTrace();

            return false;
        }
    }

    // ==========================================
    // UPDATE MEDICINE
    // ==========================================

    public boolean updateMedicine(Medicine medicine) {

        if (!canManageMedicines()) {
            System.out.println(
                    "Access denied: You cannot update medicines.");
            return false;
        }

        if (medicine == null) {
            return false;
        }

        String sql = "UPDATE medicines SET "
                + "medicine_name=?, "
                + "quantity=?, "
                + "unit_price=?, "
                + "expiry_date=? "
                + "WHERE medicine_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, medicine.getMedicineName());
            stmt.setInt(2, medicine.getQuantity());
            stmt.setBigDecimal(3, medicine.getUnitPrice());

            if (medicine.getExpiryDate() != null) {
                stmt.setDate(4,
                        java.sql.Date.valueOf(medicine.getExpiryDate()));
            } else {
                stmt.setNull(4, Types.DATE);
            }

            stmt.setInt(5, medicine.getMedicineId());

            System.out.println(
                    "Updating medicine ID: " + medicine.getMedicineId()
            );

            int rowsUpdated = stmt.executeUpdate();

            System.out.println("Medicines updated: " + rowsUpdated);

            return rowsUpdated > 0;

        } catch (SQLException e) {

            System.err.println("MEDICINE UPDATE FAILED!");
            e.printStackTrace();

            return false;
        }
    }

    // ==========================================
    // DELETE MEDICINE
    // ==========================================

    public boolean deleteMedicine(int medicineId) {

        if (!canManageMedicines()) {
            System.out.println(
                    "Access denied: You cannot delete medicines.");
            return false;
        }

        String sql = "DELETE FROM medicines WHERE medicine_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, medicineId);

            System.out.println(
                    "Deleting medicine ID: " + medicineId
            );

            int rowsDeleted = stmt.executeUpdate();

            System.out.println("Medicines deleted: " + rowsDeleted);

            return rowsDeleted > 0;

        } catch (SQLException e) {

            System.err.println("MEDICINE DELETION FAILED!");
            e.printStackTrace();

            return false;
        }
    }

    // ==========================================
    // GET ALL MEDICINES
    // ==========================================

    public List<Medicine> getAllMedicines() {

        List<Medicine> medicines = new ArrayList<>();

        if (!canAccessMedicines()) {
            System.out.println(
                    "Access denied: You cannot view medicines.");
            return medicines;
        }

        String sql = "SELECT medicine_id, medicine_name, "
                + "quantity, unit_price, expiry_date "
                + "FROM medicines "
                + "ORDER BY medicine_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Medicine medicine = readMedicine(rs);

                medicines.add(medicine);
            }

            System.out.println(
                    "Total medicines retrieved: " + medicines.size()
            );

        } catch (SQLException e) {

            System.err.println("ERROR RETRIEVING MEDICINES!");
            e.printStackTrace();
        }

        return medicines;
    }

    // ==========================================
    // SEARCH MEDICINES
    // ==========================================

    public List<Medicine> searchMedicines(String keyword) {

        List<Medicine> medicines = new ArrayList<>();

        if (!canAccessMedicines()) {
            System.out.println(
                    "Access denied: You cannot search medicines.");
            return medicines;
        }

        String sql = "SELECT medicine_id, medicine_name, "
                + "quantity, unit_price, expiry_date "
                + "FROM medicines "
                + "WHERE CAST(medicine_id AS CHAR) LIKE ? "
                + "OR medicine_name LIKE ? "
                + "ORDER BY medicine_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String searchValue = "%"
                    + (keyword == null ? "" : keyword.trim()) + "%";

            stmt.setString(1, searchValue);
            stmt.setString(2, searchValue);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    Medicine medicine = readMedicine(rs);

                    medicines.add(medicine);
                }
            }

        } catch (SQLException e) {

            System.err.println("MEDICINE SEARCH FAILED!");
            e.printStackTrace();
        }

        return medicines;
    }

    // ==========================================
    // READ MEDICINE FROM DATABASE
    // ==========================================

    private Medicine readMedicine(ResultSet rs)
            throws SQLException {

        int medicineId = rs.getInt("medicine_id");

        String medicineName = rs.getString("medicine_name");

        int quantity = rs.getInt("quantity");

        java.math.BigDecimal unitPrice =
                rs.getBigDecimal("unit_price");

        java.sql.Date expiry =
                rs.getDate("expiry_date");

        Medicine medicine = new Medicine(
                medicineName,
                quantity,
                unitPrice,
                expiry != null ? expiry.toLocalDate() : null
        );

        // IMPORTANT: Store the actual database ID.
        medicine.setMedicineId(medicineId);

        System.out.println(
                "Retrieved Medicine ID: " + medicine.getMedicineId()
        );

        return medicine;
    }
}
