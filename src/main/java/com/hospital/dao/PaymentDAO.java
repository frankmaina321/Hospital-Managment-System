
package com.hospital.dao;

import com.hospital.database.DBConnection;
import com.hospital.models.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    private String role = "";

    // Set the role of the currently logged-in user
    public void setRole(String role) {
        this.role = role == null ? "" : role.trim();
    }

    // Check whether the user can access payments
    private boolean canAccessPayments() {

        return role.equalsIgnoreCase("Admin")
                || role.equalsIgnoreCase("Receptionist")
                || role.equalsIgnoreCase("Accountant");
    }

    // Check whether the user can manage payments
    private boolean canManagePayments() {
        return canAccessPayments();
    }

    // Only Admin can delete payments
    private boolean canDeletePayments() {
        return role.equalsIgnoreCase("Admin");
    }

    // Add a new payment
    public boolean addPayment(Payment payment) {

        if (!canManagePayments()) {
            System.out.println("Access denied: Cannot add payments.");
            return false;
        }

        String sql = "INSERT INTO payments "
                + "(bill_id, amount_paid, payment_method) "
                + "VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, payment.getBillId());
            pst.setBigDecimal(2, payment.getAmountPaid());
            pst.setString(3, payment.getPaymentMethod());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding payment: " + e.getMessage());
            return false;
        }
    }

    // Update an existing payment
    public boolean updatePayment(Payment payment) {

        if (!canManagePayments()) {
            System.out.println("Access denied: Cannot update payments.");
            return false;
        }

        String sql = "UPDATE payments SET bill_id = ?, "
                + "amount_paid = ?, payment_method = ? "
                + "WHERE payment_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, payment.getBillId());
            pst.setBigDecimal(2, payment.getAmountPaid());
            pst.setString(3, payment.getPaymentMethod());
            pst.setInt(4, payment.getPaymentId());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating payment: " + e.getMessage());
            return false;
        }
    }

    // Delete a payment
    public boolean deletePayment(int paymentId) {

        if (!canDeletePayments()) {
            System.out.println("Access denied: Only Admin can delete payments.");
            return false;
        }

        String sql = "DELETE FROM payments WHERE payment_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, paymentId);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting payment: " + e.getMessage());
            return false;
        }
    }

    // Retrieve all payments
    public List<Payment> getAllPayments() {

        List<Payment> payments = new ArrayList<>();

        if (!canAccessPayments()) {
            System.out.println("Access denied: Cannot view payments.");
            return payments;
        }

        String sql = "SELECT * FROM payments ORDER BY payment_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Payment payment = new Payment(
                        rs.getInt("payment_id"),
                        rs.getInt("bill_id"),
                        rs.getBigDecimal("amount_paid"),
                        rs.getString("payment_method"),
                        rs.getTimestamp("payment_date")
                );

                payments.add(payment);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving payments: " + e.getMessage());
        }

        return payments;
    }

    // Search payments
    public List<Payment> searchPayments(String keyword) {

        List<Payment> payments = new ArrayList<>();

        if (!canAccessPayments()) {
            System.out.println("Access denied: Cannot search payments.");
            return payments;
        }

        String sql = "SELECT * FROM payments "
                + "WHERE CAST(payment_id AS CHAR) LIKE ? "
                + "OR CAST(bill_id AS CHAR) LIKE ? "
                + "OR payment_method LIKE ? "
                + "ORDER BY payment_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            String searchValue = "%" + keyword + "%";

            pst.setString(1, searchValue);
            pst.setString(2, searchValue);
            pst.setString(3, searchValue);

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Payment payment = new Payment(
                            rs.getInt("payment_id"),
                            rs.getInt("bill_id"),
                            rs.getBigDecimal("amount_paid"),
                            rs.getString("payment_method"),
                            rs.getTimestamp("payment_date")
                    );

                    payments.add(payment);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching payments: " + e.getMessage());
        }

        return payments;
    }
}