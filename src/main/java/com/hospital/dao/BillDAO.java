
package com.hospital.dao;

import com.hospital.database.DBConnection;
import com.hospital.models.Bill;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BillDAO {

    // ADD BILL
    public boolean addBill(Bill bill) {

        String sql = "INSERT INTO bills "
                + "(patient_id, total_amount, status) "
                + "VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, bill.getPatientId());
            pst.setBigDecimal(2, bill.getTotalAmount());
            pst.setString(3, bill.getStatus());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding bill:");
            e.printStackTrace();
            return false;
        }
    }

    // UPDATE BILL
    public boolean updateBill(Bill bill) {

        String sql = "UPDATE bills SET "
                + "patient_id = ?, total_amount = ?, status = ? "
                + "WHERE bill_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, bill.getPatientId());
            pst.setBigDecimal(2, bill.getTotalAmount());
            pst.setString(3, bill.getStatus());
            pst.setInt(4, bill.getBillId());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating bill:");
            e.printStackTrace();
            return false;
        }
    }

    // DELETE BILL
    public boolean deleteBill(int billId) {

        String sql = "DELETE FROM bills WHERE bill_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, billId);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting bill:");
            e.printStackTrace();
            return false;
        }
    }

    // GET ALL BILLS
    public List<Bill> getAllBills() {

        List<Bill> bills = new ArrayList<>();

        String sql = "SELECT * FROM bills ORDER BY bill_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Bill bill = new Bill(
                        rs.getInt("patient_id"),
                        rs.getBigDecimal("total_amount"),
                        rs.getString("status")
                );

                bill.setBillId(rs.getInt("bill_id"));
                bill.setBillDate(rs.getTimestamp("bill_date"));

                bills.add(bill);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving bills:");
            e.printStackTrace();
        }

        return bills;
    }

    // SEARCH BILLS
    public List<Bill> searchBills(String keyword) {

        List<Bill> bills = new ArrayList<>();

        String sql = "SELECT * FROM bills WHERE "
                + "CAST(bill_id AS CHAR) LIKE ? "
                + "OR CAST(patient_id AS CHAR) LIKE ? "
                + "OR CAST(total_amount AS CHAR) LIKE ? "
                + "OR status LIKE ? "
                + "ORDER BY bill_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            for (int i = 1; i <= 4; i++) {
                pst.setString(i, search);
            }

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Bill bill = new Bill(
                            rs.getInt("patient_id"),
                            rs.getBigDecimal("total_amount"),
                            rs.getString("status")
                    );

                    bill.setBillId(rs.getInt("bill_id"));
                    bill.setBillDate(rs.getTimestamp("bill_date"));

                    bills.add(bill);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching bills:");
            e.printStackTrace();
        }

        return bills;
    }
}
