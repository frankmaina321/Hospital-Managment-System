
package com.hospital.dao;

import com.hospital.database.DBConnection;
import com.hospital.models.Appointment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    private String role = "";

    // Set the currently logged-in user's role
    public void setRole(String role) {
        this.role = role == null ? "" : role.trim();
    }

    // Admin, Receptionist and Doctor can view appointments
    private boolean canAccessAppointments() {
        return role.equalsIgnoreCase("Admin")
                || role.equalsIgnoreCase("Receptionist")
                || role.equalsIgnoreCase("Doctor");
    }

    // Admin and Receptionist can manage appointments
    private boolean canManageAppointments() {
        return role.equalsIgnoreCase("Admin")
                || role.equalsIgnoreCase("Receptionist");
    }

    // ADD APPOINTMENT
    public boolean addAppointment(Appointment appointment)
            throws SQLException {

        if (!canManageAppointments()) {
            throw new SQLException(
                    "Access denied: You cannot add appointments.");
        }

        String sql = "INSERT INTO appointments "
                + "(patient_id, doctors_id, appointment_date, reason, status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Database connection is NULL.");
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {

                pst.setInt(1, appointment.getPatientId());
                pst.setInt(2, appointment.getDoctorsId());
                pst.setTimestamp(3, appointment.getAppointmentDate());
                pst.setString(4, appointment.getReason());
                pst.setString(5, appointment.getStatus());

                int rowsInserted = pst.executeUpdate();

                System.out.println(
                        "Appointment rows inserted: " + rowsInserted);

                return rowsInserted > 0;
            }
        }
    }

    // GET ALL APPOINTMENTS
    public List<Appointment> getAllAppointments()
            throws SQLException {

        if (!canAccessAppointments()) {
            throw new SQLException(
                    "Access denied: You cannot view appointments.");
        }

        List<Appointment> appointments = new ArrayList<>();

        String sql = "SELECT * FROM appointments "
                + "ORDER BY appointment_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                appointments.add(mapAppointment(rs));
            }
        }

        return appointments;
    }

    // SEARCH APPOINTMENTS
    public List<Appointment> searchAppointments(String keyword)
            throws SQLException {

        if (!canAccessAppointments()) {
            throw new SQLException(
                    "Access denied: You cannot search appointments.");
        }

        List<Appointment> appointments = new ArrayList<>();

        String sql = "SELECT * FROM appointments "
                + "WHERE CAST(appointment_id AS CHAR) LIKE ? "
                + "OR CAST(patient_id AS CHAR) LIKE ? "
                + "OR CAST(doctors_id AS CHAR) LIKE ? "
                + "OR CAST(appointment_date AS CHAR) LIKE ? "
                + "OR reason LIKE ? "
                + "OR status LIKE ? "
                + "ORDER BY appointment_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            String search = "%"
                    + (keyword == null ? "" : keyword.trim()) + "%";

            for (int i = 1; i <= 6; i++) {
                pst.setString(i, search);
            }

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    appointments.add(mapAppointment(rs));
                }
            }
        }

        return appointments;
    }

    // UPDATE APPOINTMENT
    public boolean updateAppointment(Appointment appointment)
            throws SQLException {

        if (!canManageAppointments()) {
            throw new SQLException(
                    "Access denied: You cannot update appointments.");
        }

        String sql = "UPDATE appointments SET "
                + "patient_id = ?, "
                + "doctors_id = ?, "
                + "appointment_date = ?, "
                + "reason = ?, "
                + "status = ? "
                + "WHERE appointment_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, appointment.getPatientId());
            pst.setInt(2, appointment.getDoctorsId());
            pst.setTimestamp(3, appointment.getAppointmentDate());
            pst.setString(4, appointment.getReason());
            pst.setString(5, appointment.getStatus());
            pst.setInt(6, appointment.getAppointmentId());

            return pst.executeUpdate() > 0;
        }
    }

    // DELETE APPOINTMENT
    public boolean deleteAppointment(int appointmentId)
            throws SQLException {

        if (!role.equalsIgnoreCase("Admin")) {
            throw new SQLException(
                    "Access denied: Only Admin can delete appointments.");
        }

        String sql = "DELETE FROM appointments "
                + "WHERE appointment_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, appointmentId);

            return pst.executeUpdate() > 0;
        }
    }

    // Convert a database row into an Appointment object
    private Appointment mapAppointment(ResultSet rs)
            throws SQLException {

        Appointment appointment = new Appointment();

        appointment.setAppointmentId(
                rs.getInt("appointment_id"));

        appointment.setPatientId(
                rs.getInt("patient_id"));

        appointment.setDoctorsId(
                rs.getInt("doctors_id"));

        appointment.setAppointmentDate(
                rs.getTimestamp("appointment_date"));

        appointment.setReason(
                rs.getString("reason"));

        appointment.setStatus(
                rs.getString("status"));

        return appointment;
    }
}