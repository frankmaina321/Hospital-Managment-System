
package com.hospital.dao;

import com.hospital.database.DBConnection;
import com.hospital.models.Patient;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    private String role = "";

    // Set the authenticated user's role
    public void setRole(String role) {
        this.role = role == null ? "" : role.trim();
    }

    // Check whether the role can access patient records
    private boolean canAccessPatients() {

        return role.equalsIgnoreCase("Admin")
                || role.equalsIgnoreCase("Receptionist")
                || role.equalsIgnoreCase("Doctor")
                || role.equalsIgnoreCase("Pharmacist");
    }

    // Check whether the role can manage patient records
    private boolean canManagePatients() {

        return role.equalsIgnoreCase("Admin")
                || role.equalsIgnoreCase("Receptionist");
    }

    // Add a new patient
    public boolean addPatient(Patient patient) {

        if (!canManagePatients()) {
            System.err.println("Access denied: Cannot add patients.");
            return false;
        }

        if (patient == null || patient.getDateOfBirth() == null) {
            return false;
        }

        String sql = "INSERT INTO patients "
                + "(first_name, last_name, date_of_birth, gender, "
                + "phone, email, address, emergency_contact) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, patient.getFirstName());
            stmt.setString(2, patient.getLastName());
            stmt.setDate(3, Date.valueOf(patient.getDateOfBirth()));
            stmt.setString(4, patient.getGender());
            stmt.setString(5, patient.getPhone());
            stmt.setString(6, patient.getEmail());
            stmt.setString(7, patient.getAddress());
            stmt.setString(8, patient.getEmergencyContact());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Patient registration failed: "
                    + e.getMessage());
            return false;
        }
    }

    // Update an existing patient
    public boolean updatePatient(Patient patient) {

        if (!canManagePatients()) {
            System.err.println("Access denied: Cannot update patients.");
            return false;
        }

        if (patient == null || patient.getDateOfBirth() == null) {
            return false;
        }

        String sql = "UPDATE patients SET first_name=?, last_name=?, "
                + "date_of_birth=?, gender=?, phone=?, email=?, "
                + "address=?, emergency_contact=? WHERE patient_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, patient.getFirstName());
            stmt.setString(2, patient.getLastName());
            stmt.setDate(3, Date.valueOf(patient.getDateOfBirth()));
            stmt.setString(4, patient.getGender());
            stmt.setString(5, patient.getPhone());
            stmt.setString(6, patient.getEmail());
            stmt.setString(7, patient.getAddress());
            stmt.setString(8, patient.getEmergencyContact());
            stmt.setInt(9, patient.getPatientId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Patient update failed: "
                    + e.getMessage());
            return false;
        }
    }

    // Delete a patient
    public boolean deletePatient(int patientId) {

        if (!canManagePatients()) {
            System.err.println("Access denied: Cannot delete patients.");
            return false;
        }

        String sql = "DELETE FROM patients WHERE patient_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, patientId);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Patient deletion failed: "
                    + e.getMessage());
            return false;
        }
    }

    // Retrieve all patients
    public List<Patient> getAllPatients() {

        List<Patient> patients = new ArrayList<>();

        if (!canAccessPatients()) {
            System.err.println("Access denied: Cannot view patients.");
            return patients;
        }

        String sql = "SELECT * FROM patients ORDER BY patient_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                patients.add(readPatient(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving patients: "
                    + e.getMessage());
        }

        return patients;
    }

    // Search patients by ID, first name, last name or phone
    public List<Patient> searchPatients(String keyword) {

        List<Patient> patients = new ArrayList<>();

        if (!canAccessPatients()) {
            System.err.println("Access denied: Cannot search patients.");
            return patients;
        }

        String sql = "SELECT * FROM patients WHERE "
                + "CAST(patient_id AS CHAR) LIKE ? "
                + "OR first_name LIKE ? "
                + "OR last_name LIKE ? "
                + "OR phone LIKE ? "
                + "ORDER BY patient_id DESC";

        String value = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, value);
            stmt.setString(2, value);
            stmt.setString(3, value);
            stmt.setString(4, value);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    patients.add(readPatient(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Patient search failed: "
                    + e.getMessage());
        }

        return patients;
    }

    // Convert a database record into a Patient object
    private Patient readPatient(ResultSet rs) throws SQLException {

        Date dob = rs.getDate("date_of_birth");

        Patient patient = new Patient(
                rs.getString("first_name"),
                rs.getString("last_name"),
                dob == null ? null : dob.toLocalDate(),
                rs.getString("gender"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getString("address"),
                rs.getString("emergency_contact")
        );

        patient.setPatientId(rs.getInt("patient_id"));

        return patient;
    }
}