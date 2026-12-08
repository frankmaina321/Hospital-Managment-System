
package com.hospital.views;

import com.hospital.dao.PaymentDAO;
import com.hospital.dao.BillDAO;
import com.hospital.models.Payment;
import com.hospital.models.Bill;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class PaymentView extends JFrame {

    private JComboBox<BillOption> billCombo;
    private JTextField amountField;
    private JComboBox<String> methodCombo;
    private JTextField searchField;

    private JTable paymentTable;
    private DefaultTableModel tableModel;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JButton refreshButton;
    private JButton closeButton;

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final BillDAO billDAO = new BillDAO();

    private final String role;
    private final boolean canManagePayments;
    private final boolean canDeletePayments;

    private int selectedPaymentId = -1;

    public PaymentView(String role) {

        this.role = role == null ? "" : role.trim();
	paymentDAO.setRole(this.role);

        boolean authorized =
                this.role.equalsIgnoreCase("Admin")
                || this.role.equalsIgnoreCase("Receptionist")
                || this.role.equalsIgnoreCase("Accountant");

        this.canManagePayments = authorized;
        this.canDeletePayments =
                this.role.equalsIgnoreCase("Admin");

        if (!authorized) {
            JOptionPane.showMessageDialog(
                    null,
                    "Access denied! You are not authorized to access Payments."
            );
            dispose();
            return;
        }

        setTitle("Hospital Management System - Payments");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        getContentPane().setBackground(new Color(245, 247, 250));

        initializeComponents();

        loadBills();
        loadPayments();
    }

    private void initializeComponents() {

        // HEADER
        JPanel header = new JPanel();
        header.setBackground(new Color(25, 42, 86));
        header.setPreferredSize(new Dimension(100, 70));

        JLabel title = new JLabel("PAYMENT MANAGEMENT");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(Color.WHITE);

        header.add(title);
        add(header, BorderLayout.NORTH);

        // FORM
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 225)),
                "Payment Details"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        billCombo = new JComboBox<>();
        amountField = new JTextField(15);

        methodCombo = new JComboBox<>(new String[]{
            "Cash",
            "M-Pesa",
            "Card",
            "Bank Transfer"
        });

        addField(formPanel, gbc, "Select Bill:", billCombo, 0);
        addField(formPanel, gbc, "Amount Paid:", amountField, 1);
        addField(formPanel, gbc, "Payment Method:", methodCombo, 2);

        // BUTTONS
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);

        addButton = createButton(
                "Add Payment", new Color(40, 167, 69));
        updateButton = createButton(
                "Update", new Color(0, 123, 255));
        deleteButton = createButton(
                "Delete", new Color(220, 53, 69));
        clearButton = createButton(
                "Clear", new Color(255, 152, 0));
        refreshButton = createButton(
                "Refresh", new Color(25, 42, 86));
        closeButton = createButton(
                "Close", new Color(108, 117, 125));

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        applyRolePermissions();

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 247, 250));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.CENTER);

        // SEARCH
        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(Color.WHITE);

        JLabel searchLabel = new JLabel("Search Payments:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 13));

        searchField = new JTextField(25);
        JButton searchButton = createButton(
                "Search", new Color(23, 162, 184));

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        // TABLE
        tableModel = new DefaultTableModel(
                new String[]{
                    "Payment ID",
                    "Bill ID",
                    "Amount Paid",
                    "Payment Method",
                    "Payment Date"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        paymentTable = new JTable(tableModel);
        paymentTable.setRowHeight(25);
        paymentTable.setFont(new Font("Arial", Font.PLAIN, 13));
        paymentTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));
        paymentTable.getTableHeader().setBackground(
                new Color(25, 42, 86));
        paymentTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(paymentTable);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(searchPanel, BorderLayout.NORTH);
        bottomPanel.add(scrollPane, BorderLayout.CENTER);

        add(bottomPanel, BorderLayout.SOUTH);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addPayment());
        updateButton.addActionListener(e -> updatePayment());
        deleteButton.addActionListener(e -> deletePayment());
        clearButton.addActionListener(e -> clearFields());

        refreshButton.addActionListener(e -> {
            loadBills();
            loadPayments();
            clearFields();
        });

        closeButton.addActionListener(e -> dispose());

        searchButton.addActionListener(e -> searchPayments());
        searchField.addActionListener(e -> searchPayments());

        paymentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectPayment();
            }
        });
    }

    // ROLE PERMISSIONS
    private void applyRolePermissions() {

        addButton.setEnabled(canManagePayments);
        updateButton.setEnabled(canManagePayments);
        clearButton.setEnabled(canManagePayments);

        deleteButton.setEnabled(canDeletePayments);

        billCombo.setEnabled(canManagePayments);
        amountField.setEnabled(canManagePayments);
        methodCombo.setEnabled(canManagePayments);
    }

    private boolean checkManagementPermission() {

        if (!canManagePayments) {
            JOptionPane.showMessageDialog(
                    this,
                    "You do not have permission to manage payments."
            );
            return false;
        }

        return true;
    }

    private boolean checkDeletePermission() {

        if (!canDeletePayments) {
            JOptionPane.showMessageDialog(
                    this,
                    "Only administrators can delete payments."
            );
            return false;
        }

        return true;
    }

    // FORM FIELD DESIGN
    private void addField(
            JPanel panel,
            GridBagConstraints gbc,
            String label,
            JComponent field,
            int row) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;

        JLabel jLabel = new JLabel(label);
        jLabel.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(jLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        panel.add(field, gbc);
    }

    // BUTTON DESIGN
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // BILL DROPDOWN OPTION
    private static class BillOption {

        int billId;
        String description;

        BillOption(int billId, String description) {
            this.billId = billId;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    // LOAD BILLS
    private void loadBills() {

        billCombo.removeAllItems();

        List<Bill> bills = billDAO.getAllBills();

        for (Bill bill : bills) {

            billCombo.addItem(new BillOption(
                    bill.getBillId(),
                    "Bill #" + bill.getBillId()
                    + " - KSh " + bill.getTotalAmount()
            ));
        }
    }

    // LOAD PAYMENTS
    private void loadPayments() {

        tableModel.setRowCount(0);

        List<Payment> payments = paymentDAO.getAllPayments();

        for (Payment payment : payments) {

            tableModel.addRow(new Object[]{
                payment.getPaymentId(),
                payment.getBillId(),
                payment.getAmountPaid(),
                payment.getPaymentMethod(),
                payment.getPaymentDate()
            });
        }
    }

    // ADD PAYMENT
    private void addPayment() {

        if (!checkManagementPermission()) {
            return;
        }

        try {

            BillOption selectedBill =
                    (BillOption) billCombo.getSelectedItem();

            if (selectedBill == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select a bill."
                );
                return;
            }

            if (amountField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter the amount paid."
                );
                return;
            }

            BigDecimal amount =
                    new BigDecimal(amountField.getText().trim());

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Amount must be greater than zero."
                );
                return;
            }

            Payment payment = new Payment(
                    selectedBill.billId,
                    amount,
                    (String) methodCombo.getSelectedItem()
            );

            if (paymentDAO.addPayment(payment)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Payment added successfully!"
                );

                loadPayments();
                clearFields();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Failed to add payment. Check the console for errors."
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid amount."
            );
        }
    }

    // UPDATE PAYMENT
    private void updatePayment() {

        if (!checkManagementPermission()) {
            return;
        }

        if (selectedPaymentId == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a payment to update."
            );
            return;
        }

        try {

            BillOption selectedBill =
                    (BillOption) billCombo.getSelectedItem();

            if (selectedBill == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select a bill."
                );
                return;
            }

            if (amountField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter the amount paid."
                );
                return;
            }

            BigDecimal amount =
                    new BigDecimal(amountField.getText().trim());

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Amount must be greater than zero."
                );
                return;
            }

            Payment payment = new Payment(
                    selectedPaymentId,
                    selectedBill.billId,
                    amount,
                    (String) methodCombo.getSelectedItem(),
                    null
            );

            if (paymentDAO.updatePayment(payment)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Payment updated successfully!"
                );

                loadPayments();
                clearFields();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Failed to update payment."
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid amount."
            );
        }
    }

    // DELETE PAYMENT
    private void deletePayment() {

        if (!checkDeletePermission()) {
            return;
        }

        if (selectedPaymentId == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a payment to delete."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this payment?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (paymentDAO.deletePayment(selectedPaymentId)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Payment deleted successfully!"
                );

                loadPayments();
                clearFields();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Failed to delete payment."
                );
            }
        }
    }

    // SELECT PAYMENT
    private void selectPayment() {

        int row = paymentTable.getSelectedRow();

        if (row >= 0) {

            selectedPaymentId = Integer.parseInt(
                    tableModel.getValueAt(row, 0).toString()
            );

            if (!canManagePayments) {
                return;
            }

            int billId = Integer.parseInt(
                    tableModel.getValueAt(row, 1).toString()
            );

            amountField.setText(
                    tableModel.getValueAt(row, 2).toString()
            );

            methodCombo.setSelectedItem(
                    tableModel.getValueAt(row, 3).toString()
            );

            for (int i = 0; i < billCombo.getItemCount(); i++) {

                BillOption option = billCombo.getItemAt(i);

                if (option.billId == billId) {
                    billCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    // SEARCH PAYMENTS
    private void searchPayments() {

        String keyword = searchField.getText().trim();

        tableModel.setRowCount(0);

        List<Payment> payments =
                paymentDAO.searchPayments(keyword);

        for (Payment payment : payments) {

            tableModel.addRow(new Object[]{
                payment.getPaymentId(),
                payment.getBillId(),
                payment.getAmountPaid(),
                payment.getPaymentMethod(),
                payment.getPaymentDate()
            });
        }
    }

    // CLEAR FIELDS
    private void clearFields() {

        if (!checkManagementPermission()) {
            return;
        }

        selectedPaymentId = -1;

        billCombo.setSelectedIndex(-1);
        amountField.setText("");
        methodCombo.setSelectedIndex(0);

        paymentTable.clearSelection();
    }

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            PaymentView view = new PaymentView("Admin");
            view.setVisible(true);
        });
    }
}