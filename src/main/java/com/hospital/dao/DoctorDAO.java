
package com.hospital.dao;

import com.hospital.database.DBConnection;
import com.hospital.models.Doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {

    private String role = "";

    // Set the role of the currently logged-in user
    public void setRole(String role) {
        this.role = role == null ? "" : role.trim();
    }

    // Check whether the role can access doctors
    private boolean canAccessDoctors() {
        return role.equalsIgnoreCase("Admin")
                || role.equalsIgnoreCase("Receptionist")
                || role.equalsIgnoreCase("Doctor")
                || role.equalsIgnoreCase("Pharmacist");
    }

    // Only Admin can manage doctor records
    private boolean canManageDoctors() {
        return role.equalsIgnoreCase("Admin");
    }

    // Register a doctor
    public boolean addDoctor(Doctor doctor) {

        if (!canManageDoctors()) {
            System.out.println("Access denied: Only Admin can add doctors.");
            return false;
        }

        if (doctor == null) {
            return false;
        }

        String sql = "INSERT INTO doctors "
                + "(first_name, last_name, specialization, phone, email, depertment_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, doctor.getFirstName());
            pst.setString(2, doctor.getLastName());
            pst.setString(3, doctor.getSpecialization());
            pst.setString(4, doctor.getPhone());
            pst.setString(5, doctor.getEmail());

            if (doctor.getDepertmentId() == null) {
                pst.setNull(6, Types.INTEGER);
            } else {
                pst.setInt(6, doctor.getDepertmentId());
            }

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error registering doctor: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve all doctors
    public List<Doctor> getAllDoctors() {

        List<Doctor> doctors = new ArrayList<>();

        if (!canAccessDoctors()) {
            System.out.println("Access denied: Cannot view doctors.");
            return doctors;
        }

        String sql = "SELECT * FROM doctors ORDER BY doctors_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                doctors.add(mapDoctor(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving doctors: " + e.getMessage());
            e.printStackTrace();
        }

        return doctors;
    }

    // Search doctors
    public List<Doctor> searchDoctors(String keyword) {

        List<Doctor> doctors = new ArrayList<>();

        if (!canAccessDoctors()) {
            System.out.println("Access denied: Cannot search doctors.");
            return doctors;
        }

        String sql = "SELECT * FROM doctors "
                + "WHERE first_name LIKE ? "
                + "OR last_name LIKE ? "
                + "OR specialization LIKE ? "
                + "OR phone LIKE ? "
                + "OR email LIKE ? "
                + "ORDER BY doctors_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            String searchValue = "%" + (keyword == null ? "" : keyword.trim()) + "%";

            for (int i = 1; i <= 5; i++) {
                pst.setString(i, searchValue);
            }

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    doctors.add(mapDoctor(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching doctors: " + e.getMessage());
            e.printStackTrace();
        }

        return doctors;
    }

    // Update doctor
    public boolean updateDoctor(Doctor doctor) {

        if (!canManageDoctors()) {
            System.out.println("Access denied: Only Admin can update doctors.");
            return false;
        }

        if (doctor == null) {
            return false;
        }

        String sql = "UPDATE doctors SET "
                + "first_name = ?, last_name = ?, specialization = ?, "
                + "phone = ?, email = ?, depertment_id = ? "
                + "WHERE doctors_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, doctor.getFirstName());
            pst.setString(2, doctor.getLastName());
            pst.setString(3, doctor.getSpecialization());
            pst.setString(4, doctor.getPhone());
            pst.setString(5, doctor.getEmail());

            if (doctor.getDepertmentId() == null) {
                pst.setNull(6, Types.INTEGER);
            } else {
                pst.setInt(6, doctor.getDepertmentId());
            }

            pst.setInt(7, doctor.getDoctorsId());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating doctor: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Delete doctor
    public boolean deleteDoctor(int doctorsId) {

        if (!canManageDoctors()) {
            System.out.println("Access denied: Only Admin can delete doctors.");
            return false;
        }

        String sql = "DELETE FROM doctors WHERE doctors_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, doctorsId);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting doctor: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Convert a database row into a Doctor object
    private Doctor mapDoctor(ResultSet rs) throws SQLException {

        Doctor doctor = new Doctor();

        doctor.setDoctorsId(rs.getInt("doctors_id"));
        doctor.setFirstName(rs.getString("first_name"));
        doctor.setLastName(rs.getString("last_name"));
        doctor.setSpecialization(rs.getString("specialization"));
        doctor.setPhone(rs.getString("phone"));
        doctor.setEmail(rs.getString("email"));

        int departmentId = rs.getInt("depertment_id");

        if (rs.wasNull()) {
            doctor.setDepertmentId(null);
        } else {
            doctor.setDepertmentId(departmentId);
        }

        return doctor;
    }
}
