
package com.hospital.dao;

import com.hospital.database.DBConnection;
import com.hospital.models.Prescription;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PrescriptionDAO {

    private String role = "";

    // SET USER ROLE
    public void setRole(String role) {
        this.role = role == null ? "" : role.trim();
    }

    // CHECK PRESCRIPTION ACCESS
    private boolean canAccessPrescriptions() {
        return role.equalsIgnoreCase("Admin")
                || role.equalsIgnoreCase("Doctor")
                || role.equalsIgnoreCase("Pharmacist");
    }

    // CHECK PRESCRIPTION MANAGEMENT PERMISSION
    private boolean canManagePrescriptions() {
        return canAccessPrescriptions();
    }

    // CHECK PRESCRIPTION DELETION PERMISSION
    private boolean canDeletePrescriptions() {
        return role.equalsIgnoreCase("Admin");
    }

    // ==========================================
    // ADD PRESCRIPTION
    // ==========================================

    public boolean addPrescription(Prescription prescription) {

        if (!canManagePrescriptions()) {
            System.err.println("ACCESS DENIED: You cannot add prescriptions.");
            return false;
        }

        String sql = "INSERT INTO prescriptions "
                + "(patient_id, doctors_id, prescription_date) "
                + "VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, prescription.getPatientId());
            stmt.setInt(2, prescription.getDoctorsId());
            stmt.setDate(3,
                    java.sql.Date.valueOf(
                            prescription.getPrescriptionDate()
                    ));

            int rowsInserted = stmt.executeUpdate();

            System.out.println(
                    "Prescriptions inserted: " + rowsInserted
            );

            return rowsInserted > 0;

        } catch (SQLException e) {

            System.err.println("PRESCRIPTION REGISTRATION FAILED!");
            e.printStackTrace();

            return false;
        }
    }

    // ==========================================
    // UPDATE PRESCRIPTION
    // ==========================================

    public boolean updatePrescription(Prescription prescription) {

        if (!canManagePrescriptions()) {
            System.err.println("ACCESS DENIED: You cannot update prescriptions.");
            return false;
        }

        String sql = "UPDATE prescriptions SET "
                + "patient_id=?, doctors_id=?, prescription_date=? "
                + "WHERE prescription_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, prescription.getPatientId());
            stmt.setInt(2, prescription.getDoctorsId());
            stmt.setDate(3,
                    java.sql.Date.valueOf(
                            prescription.getPrescriptionDate()
                    ));

            stmt.setInt(4, prescription.getPrescriptionId());

            System.out.println(
                    "Updating prescription ID: "
                    + prescription.getPrescriptionId()
            );

            int rowsUpdated = stmt.executeUpdate();

            System.out.println(
                    "Prescriptions updated: " + rowsUpdated
            );

            return rowsUpdated > 0;

        } catch (SQLException e) {

            System.err.println("PRESCRIPTION UPDATE FAILED!");
            e.printStackTrace();

            return false;
        }
    }

    // ==========================================
    // DELETE PRESCRIPTION
    // ==========================================

    public boolean deletePrescription(int prescriptionId) {

        if (!canDeletePrescriptions()) {
            System.err.println("ACCESS DENIED: Only Admin can delete prescriptions.");
            return false;
        }

        String sql = "DELETE FROM prescriptions "
                + "WHERE prescription_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, prescriptionId);

            int rowsDeleted = stmt.executeUpdate();

            System.out.println(
                    "Prescriptions deleted: " + rowsDeleted
            );

            return rowsDeleted > 0;

        } catch (SQLException e) {

            System.err.println("PRESCRIPTION DELETION FAILED!");
            e.printStackTrace();

            return false;
        }
    }

    // ==========================================
    // GET ALL PRESCRIPTIONS
    // ==========================================

    public List<Prescription> getAllPrescriptions() {

        List<Prescription> prescriptions = new ArrayList<>();

        if (!canAccessPrescriptions()) {
            System.err.println("ACCESS DENIED: You cannot view prescriptions.");
            return prescriptions;
        }

        String sql = "SELECT prescription_id, patient_id, "
                + "doctors_id, prescription_date "
                + "FROM prescriptions "
                + "ORDER BY prescription_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                prescriptions.add(readPrescription(rs));
            }

            System.out.println(
                    "Total prescriptions retrieved: "
                    + prescriptions.size()
            );

        } catch (SQLException e) {

            System.err.println(
                    "ERROR RETRIEVING PRESCRIPTIONS!"
            );

            e.printStackTrace();
        }

        return prescriptions;
    }

    // ==========================================
    // SEARCH PRESCRIPTIONS
    // ==========================================

    public List<Prescription> searchPrescriptions(String keyword) {

        List<Prescription> prescriptions = new ArrayList<>();

        if (!canAccessPrescriptions()) {
            System.err.println("ACCESS DENIED: You cannot search prescriptions.");
            return prescriptions;
        }

        String sql = "SELECT prescription_id, patient_id, "
                + "doctors_id, prescription_date "
                + "FROM prescriptions "
                + "WHERE CAST(prescription_id AS CHAR) LIKE ? "
                + "OR CAST(patient_id AS CHAR) LIKE ? "
                + "OR CAST(doctors_id AS CHAR) LIKE ? "
                + "ORDER BY prescription_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String searchValue = "%"
                    + (keyword == null ? "" : keyword.trim())
                    + "%";

            stmt.setString(1, searchValue);
            stmt.setString(2, searchValue);
            stmt.setString(3, searchValue);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    prescriptions.add(readPrescription(rs));
                }
            }

        } catch (SQLException e) {

            System.err.println("PRESCRIPTION SEARCH FAILED!");
            e.printStackTrace();
        }

        return prescriptions;
    }

    // ==========================================
    // READ PRESCRIPTION FROM DATABASE
    // ==========================================

    private Prescription readPrescription(ResultSet rs)
            throws SQLException {

        int prescriptionId =
                rs.getInt("prescription_id");

        int patientId =
                rs.getInt("patient_id");

        int doctorsId =
                rs.getInt("doctors_id");

        java.sql.Date prescriptionDate =
                rs.getDate("prescription_date");

        Prescription prescription = new Prescription(
                patientId,
                doctorsId,
                prescriptionDate.toLocalDate()
        );

        prescription.setPrescriptionId(prescriptionId);

        return prescription;
    }
}