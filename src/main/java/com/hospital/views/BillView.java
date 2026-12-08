
package com.hospital.views;

import com.hospital.dao.BillDAO;
import com.hospital.dao.PatientDAO;
import com.hospital.models.Bill;
import com.hospital.models.Patient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class BillView extends JFrame {

    private final BillDAO billDAO = new BillDAO();
    private final PatientDAO patientDAO = new PatientDAO();

    private final String role;
    private final boolean canManageBills;
    private final boolean canDeleteBills;

    private JComboBox<PatientChoice> patientCombo;
    private JComboBox<String> statusCombo;

    private JTextField amountField;
    private JTextField searchField;

    private JTable billTable;
    private DefaultTableModel tableModel;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;

    private int selectedBillId = -1;

    private final Color NAVY = new Color(25, 42, 86);
    private final Color GREEN = new Color(39, 174, 96);
    private final Color BLUE = new Color(52, 152, 219);
    private final Color RED = new Color(231, 76, 60);
    private final Color ORANGE = new Color(230, 126, 34);
    private final Color GREY = new Color(236, 240, 241);

    public BillView(String role) {

        this.role = role == null ? "" : role.trim();
	billDAO.setRole(this.role);

        boolean authorized =
                this.role.equalsIgnoreCase("Admin")
                || this.role.equalsIgnoreCase("Receptionist")
                || this.role.equalsIgnoreCase("Accountant");

        this.canManageBills = authorized;
        this.canDeleteBills =
                this.role.equalsIgnoreCase("Admin");

        if (!authorized) {
            JOptionPane.showMessageDialog(
                    null,
                    "Access denied! You are not authorized to access Billing."
            );
            dispose();
            return;
        }

        setTitle("Billing Management");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        getContentPane().setBackground(GREY);

        initializeComponents();
        loadPatients();
        loadBills();
    }

    private void initializeComponents() {

        // HEADER
        JPanel header = new JPanel();
        header.setBackground(NAVY);
        header.setPreferredSize(new Dimension(1100, 65));

        JLabel title = new JLabel("BILLING MANAGEMENT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 23));

        header.add(title);
        add(header, BorderLayout.NORTH);

        // MAIN PANEL
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(GREY);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        // FORM
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(NAVY),
                "Bill Details"
        ));

        patientCombo = new JComboBox<>();
        amountField = new JTextField();

        statusCombo = new JComboBox<>(
                new String[]{"Unpaid", "Partially Paid", "Paid"}
        );

        formPanel.add(new JLabel("Patient:"));
        formPanel.add(patientCombo);

        formPanel.add(new JLabel("Total Amount:"));
        formPanel.add(amountField);

        formPanel.add(new JLabel("Payment Status:"));
        formPanel.add(statusCombo);

        // BUTTONS
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        buttonPanel.setBackground(GREY);

        addButton = createButton("Add", GREEN);
        updateButton = createButton("Update", BLUE);
        deleteButton = createButton("Delete", RED);
        clearButton = createButton("Clear", ORANGE);

        JButton refreshButton = createButton("Refresh", NAVY);
        JButton closeButton = createButton("Close", Color.GRAY);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        // APPLY ROLE PERMISSIONS
        applyRolePermissions();

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBackground(GREY);
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // SEARCH
        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        searchPanel.setBackground(GREY);

        searchField = new JTextField(25);
        JButton searchButton = createButton("Search", BLUE);

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        // TABLE
        String[] columns = {
            "Bill ID",
            "Patient ID",
            "Patient Name",
            "Total Amount",
            "Status",
            "Bill Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        billTable = new JTable(tableModel);
        billTable.setRowHeight(27);

        billTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        billTable.getTableHeader().setBackground(NAVY);
        billTable.getTableHeader().setForeground(Color.WHITE);
        billTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane scrollPane = new JScrollPane(billTable);

        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBackground(GREY);

        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(tablePanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addBill());
        updateButton.addActionListener(e -> updateBill());
        deleteButton.addActionListener(e -> deleteBill());
        clearButton.addActionListener(e -> clearForm());

        refreshButton.addActionListener(e -> {
            loadPatients();
            loadBills();
            clearForm();
        });

        closeButton.addActionListener(e -> dispose());
        searchButton.addActionListener(e -> searchBills());

        searchField.addActionListener(e -> searchBills());

        billTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectTableRow();
            }
        });
    }

    // ROLE PERMISSIONS
    private void applyRolePermissions() {

        addButton.setEnabled(canManageBills);
        updateButton.setEnabled(canManageBills);
        clearButton.setEnabled(canManageBills);

        deleteButton.setEnabled(canDeleteBills);

        patientCombo.setEnabled(canManageBills);
        amountField.setEnabled(canManageBills);
        statusCombo.setEnabled(canManageBills);
    }

    private boolean checkManagementPermission() {

        if (!canManageBills) {
            JOptionPane.showMessageDialog(
                    this,
                    "You do not have permission to manage bills."
            );
            return false;
        }

        return true;
    }

    private boolean checkDeletePermission() {

        if (!canDeleteBills) {
            JOptionPane.showMessageDialog(
                    this,
                    "Only administrators can delete bills."
            );
            return false;
        }

        return true;
    }

    // BUTTON DESIGN
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(100, 35));

        return button;
    }

    // PATIENT DROPDOWN
    private void loadPatients() {

        patientCombo.removeAllItems();

        List<Patient> patients = patientDAO.getAllPatients();

        for (Patient patient : patients) {

            patientCombo.addItem(new PatientChoice(
                    patient.getPatientId(),
                    patient.getFirstName() + " " + patient.getLastName()
            ));
        }
    }

    // LOAD BILLS
    private void loadBills() {

        tableModel.setRowCount(0);

        List<Bill> bills = billDAO.getAllBills();

        for (Bill bill : bills) {

            tableModel.addRow(new Object[]{
                bill.getBillId(),
                bill.getPatientId(),
                getPatientName(bill.getPatientId()),
                bill.getTotalAmount(),
                bill.getStatus(),
                bill.getBillDate()
            });
        }
    }

    // PATIENT NAME
    private String getPatientName(int patientId) {

        for (int i = 0; i < patientCombo.getItemCount(); i++) {

            PatientChoice patient = patientCombo.getItemAt(i);

            if (patient.getId() == patientId) {
                return patient.getName();
            }
        }

        return "Unknown Patient";
    }

    // VALIDATION
    private boolean validateForm() {

        if (patientCombo.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a patient."
            );

            return false;
        }

        String amount = amountField.getText().trim();

        if (amount.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter the total amount."
            );

            return false;
        }

        try {

            BigDecimal value = new BigDecimal(amount);

            if (value.compareTo(BigDecimal.ZERO) <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Amount must be greater than zero."
                );

                return false;
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid amount, for example 2500.00"
            );

            return false;
        }

        return true;
    }

    // FORM DATA
    private Bill getFormData() {

        PatientChoice patient =
                (PatientChoice) patientCombo.getSelectedItem();

        return new Bill(
                patient.getId(),
                new BigDecimal(amountField.getText().trim()),
                statusCombo.getSelectedItem().toString()
        );
    }

    // ADD BILL
    private void addBill() {

        if (!checkManagementPermission()) {
            return;
        }

        if (!validateForm()) {
            return;
        }

        if (billDAO.addBill(getFormData())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Bill added successfully!"
            );

            loadBills();
            clearForm();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Failed to add bill. Check the console."
            );
        }
    }

    // UPDATE BILL
    private void updateBill() {

        if (!checkManagementPermission()) {
            return;
        }

        if (selectedBillId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a bill from the table."
            );

            return;
        }

        if (!validateForm()) {
            return;
        }

        Bill bill = getFormData();
        bill.setBillId(selectedBillId);

        if (billDAO.updateBill(bill)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Bill updated successfully!"
            );

            loadBills();
            clearForm();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Failed to update bill."
            );
        }
    }

    // DELETE BILL
    private void deleteBill() {

        if (!checkDeletePermission()) {
            return;
        }

        if (selectedBillId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a bill to delete."
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this bill?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (billDAO.deleteBill(selectedBillId)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Bill deleted successfully!"
                );

                loadBills();
                clearForm();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Failed to delete bill."
                );
            }
        }
    }

    // SEARCH BILLS
    private void searchBills() {

        String keyword = searchField.getText().trim();

        tableModel.setRowCount(0);

        List<Bill> bills = billDAO.searchBills(keyword);

        for (Bill bill : bills) {

            tableModel.addRow(new Object[]{
                bill.getBillId(),
                bill.getPatientId(),
                getPatientName(bill.getPatientId()),
                bill.getTotalAmount(),
                bill.getStatus(),
                bill.getBillDate()
            });
        }
    }

    // TABLE SELECTION
    private void selectTableRow() {

        int row = billTable.getSelectedRow();

        if (row == -1) {
            return;
        }

        selectedBillId = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        int patientId = Integer.parseInt(
                tableModel.getValueAt(row, 1).toString()
        );

        if (!canManageBills) {
            return;
        }

        selectPatient(patientId);

        amountField.setText(
                tableModel.getValueAt(row, 3).toString()
        );

        statusCombo.setSelectedItem(
                tableModel.getValueAt(row, 4).toString()
        );
    }

    // SELECT PATIENT
    private void selectPatient(int patientId) {

        for (int i = 0; i < patientCombo.getItemCount(); i++) {

            if (patientCombo.getItemAt(i).getId() == patientId) {
                patientCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    // CLEAR FORM
    private void clearForm() {

        if (!checkManagementPermission()) {
            return;
        }

        selectedBillId = -1;

        if (patientCombo.getItemCount() > 0) {
            patientCombo.setSelectedIndex(0);
        }

        amountField.setText("");
        statusCombo.setSelectedItem("Unpaid");
        billTable.clearSelection();
    }

    // PATIENT DROPDOWN CLASS
    private static class PatientChoice {

        private final int id;
        private final String name;

        public PatientChoice(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            BillView view = new BillView("Admin");
            view.setVisible(true);
        });
    }
}