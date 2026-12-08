
package com.hospital.dao;

import com.hospital.database.DBConnection;
import com.hospital.models.MedicalRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecordDAO {

    private String role = "";

    // Set the currently logged-in user's role
    public void setRole(String role) {
        this.role = role == null ? "" : role.trim();
    }

    // Admin and Doctor can access medical records
    private boolean canAccessMedicalRecords() {
        return role.equalsIgnoreCase("Admin")
                || role.equalsIgnoreCase("Doctor");
    }

    // Admin and Doctor can add and update records
    private boolean canManageMedicalRecords() {
        return role.equalsIgnoreCase("Admin")
                || role.equalsIgnoreCase("Doctor");
    }

    // ADD MEDICAL RECORD
    public boolean addMedicalRecord(MedicalRecord record)
            throws SQLException {

        if (!canManageMedicalRecords()) {
            throw new SQLException(
                    "Access denied: You cannot add medical records.");
        }

        String sql = "INSERT INTO medical_records "
                + "(patient_id, doctors_id, appointment_id, "
                + "diagnosis, treatment, notes) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, record.getPatientId());
            stmt.setInt(2, record.getDoctorsId());

            if (record.getAppointmentId() == null) {
                stmt.setNull(3, Types.INTEGER);
            } else {
                stmt.setInt(3, record.getAppointmentId());
            }

            stmt.setString(4, record.getDiagnosis());
            stmt.setString(5, record.getTreatment());
            stmt.setString(6, record.getNotes());

            return stmt.executeUpdate() > 0;
        }
    }

    // UPDATE MEDICAL RECORD
    public boolean updateMedicalRecord(MedicalRecord record)
            throws SQLException {

        if (!canManageMedicalRecords()) {
            throw new SQLException(
                    "Access denied: You cannot update medical records.");
        }

        String sql = "UPDATE medical_records SET "
                + "patient_id = ?, doctors_id = ?, "
                + "appointment_id = ?, diagnosis = ?, "
                + "treatment = ?, notes = ? "
                + "WHERE record_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, record.getPatientId());
            stmt.setInt(2, record.getDoctorsId());

            if (record.getAppointmentId() == null) {
                stmt.setNull(3, Types.INTEGER);
            } else {
                stmt.setInt(3, record.getAppointmentId());
            }

            stmt.setString(4, record.getDiagnosis());
            stmt.setString(5, record.getTreatment());
            stmt.setString(6, record.getNotes());
            stmt.setInt(7, record.getRecordId());

            return stmt.executeUpdate() > 0;
        }
    }

    // DELETE MEDICAL RECORD - ADMIN ONLY
    public boolean deleteMedicalRecord(int recordId)
            throws SQLException {

        if (!role.equalsIgnoreCase("Admin")) {
            throw new SQLException(
                    "Access denied: Only Admin can delete medical records.");
        }

        String sql = "DELETE FROM medical_records WHERE record_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, recordId);

            return stmt.executeUpdate() > 0;
        }
    }

    // GET ALL MEDICAL RECORDS
    public List<MedicalRecord> getAllMedicalRecords()
            throws SQLException {

        if (!canAccessMedicalRecords()) {
            throw new SQLException(
                    "Access denied: You cannot view medical records.");
        }

        List<MedicalRecord> records = new ArrayList<>();

        String sql = "SELECT * FROM medical_records "
                + "ORDER BY record_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                records.add(mapMedicalRecord(rs));
            }
        }

        return records;
    }

    // SEARCH MEDICAL RECORDS
    public List<MedicalRecord> searchMedicalRecords(String keyword)
            throws SQLException {

        if (!canAccessMedicalRecords()) {
            throw new SQLException(
                    "Access denied: You cannot search medical records.");
        }

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllMedicalRecords();
        }

        List<MedicalRecord> records = new ArrayList<>();

        String sql = "SELECT * FROM medical_records WHERE "
                + "CAST(record_id AS CHAR) LIKE ? OR "
                + "CAST(patient_id AS CHAR) LIKE ? OR "
                + "CAST(doctors_id AS CHAR) LIKE ? OR "
                + "CAST(appointment_id AS CHAR) LIKE ? OR "
                + "diagnosis LIKE ? OR treatment LIKE ? OR notes LIKE ? "
                + "ORDER BY record_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String search = "%" + keyword.trim() + "%";

            for (int i = 1; i <= 7; i++) {
                stmt.setString(i, search);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapMedicalRecord(rs));
                }
            }
        }

        return records;
    }

    // MAP DATABASE RECORD
    private MedicalRecord mapMedicalRecord(ResultSet rs)
            throws SQLException {

        int appointmentId = rs.getInt("appointment_id");

        Integer nullableAppointmentId =
                rs.wasNull() ? null : appointmentId;

        MedicalRecord record = new MedicalRecord();

        record.setRecordId(rs.getInt("record_id"));
        record.setPatientId(rs.getInt("patient_id"));
        record.setDoctorsId(rs.getInt("doctors_id"));
        record.setAppointmentId(nullableAppointmentId);
        record.setDiagnosis(rs.getString("diagnosis"));
        record.setTreatment(rs.getString("treatment"));
        record.setNotes(rs.getString("notes"));
        record.setRecordDate(rs.getTimestamp("record_date"));

        return record;
    }
}