
package com.hospital.views;

import com.hospital.dao.MedicineDAO;
import com.hospital.models.Medicine;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class MedicineView extends JFrame {

    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final String role;

    private JTextField txtMedicineName;
    private JTextField txtQuantity;
    private JTextField txtUnitPrice;
    private JTextField txtExpiryDate;
    private JTextField txtSearch;

    private JTable medicineTable;
    private DefaultTableModel tableModel;

    private int selectedMedicineId = -1;

    private final Color NAVY = new Color(25, 42, 86);
    private final Color GREEN = new Color(39, 174, 96);
    private final Color BLUE = new Color(41, 128, 185);
    private final Color RED = new Color(192, 57, 43);
    private final Color ORANGE = new Color(230, 126, 34);
    private final Color LIGHT = new Color(245, 247, 250);

    public MedicineView(String role) {

    this.role = role == null ? "" : role.trim();

    // Pass authenticated user's role to MedicineDAO
    medicineDAO.setRole(this.role);

    if (!hasMedicineAccess()) {
        JOptionPane.showMessageDialog(
                null,
                "Access denied. Only Admins and Pharmacists "
                + "can access Medicines Management.",
                "Access Denied",
                JOptionPane.ERROR_MESSAGE
        );

        dispose();
        return;
    }

    setTitle("Hospital Management System - Medicines Management");
    setSize(1050, 700);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setLocationRelativeTo(null);
    setLayout(new BorderLayout(10, 10));
    getContentPane().setBackground(LIGHT);

    add(createHeader(), BorderLayout.NORTH);
    add(createMainPanel(), BorderLayout.CENTER);

    loadMedicines();
}

    // Check access permissions
    private boolean hasMedicineAccess() {

        return role != null
                && (role.equalsIgnoreCase("Admin")
                || role.equalsIgnoreCase("Pharmacist"));
    }

    // Check permission before performing an operation
    private boolean checkManagementPermission() {

        if (!hasMedicineAccess()) {

            JOptionPane.showMessageDialog(
                    this,
                    "You do not have permission to manage medicines.",
                    "Permission Denied",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;
        }

        return true;
    }

    // Header
    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("MEDICINES MANAGEMENT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
                "Register, update, search and manage hospital medicines"
        );
        subtitle.setForeground(new Color(220, 225, 235));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);
        textPanel.add(title);
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);

        return header;
    }

    // Main panel
    private JPanel createMainPanel() {

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(LIGHT);
        main.setBorder(new EmptyBorder(10, 15, 15, 15));

        main.add(createFormPanel(), BorderLayout.NORTH);
        main.add(createTablePanel(), BorderLayout.CENTER);

        return main;
    }

    // Medicine registration form
    private JPanel createFormPanel() {

        JPanel outer = new JPanel(new BorderLayout(10, 10));
        outer.setBackground(Color.WHITE);

        outer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel heading = new JLabel("Medicine Details");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(NAVY);

        outer.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(2, 4, 12, 12));
        fields.setBackground(Color.WHITE);

        txtMedicineName = createTextField();
        txtQuantity = createTextField();
        txtUnitPrice = createTextField();
        txtExpiryDate = createTextField();

        addField(fields, "Medicine Name", txtMedicineName);
        addField(fields, "Quantity", txtQuantity);
        addField(fields, "Unit Price", txtUnitPrice);
        addField(fields, "Expiry Date (YYYY-MM-DD)", txtExpiryDate);

        outer.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );
        buttons.setBackground(Color.WHITE);

        JButton btnAdd = createButton("Add Medicine", GREEN);
        JButton btnUpdate = createButton("Update Medicine", BLUE);
        JButton btnDelete = createButton("Delete Medicine", RED);
        JButton btnClear = createButton("Clear Form", ORANGE);
        JButton btnRefresh = createButton("Refresh", NAVY);

        btnAdd.addActionListener(e -> addMedicine());
        btnUpdate.addActionListener(e -> updateMedicine());
        btnDelete.addActionListener(e -> deleteMedicine());
        btnClear.addActionListener(e -> clearForm());

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadMedicines();
        });

        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);
        buttons.add(btnRefresh);

        outer.add(buttons, BorderLayout.SOUTH);

        return outer;
    }

    // Medicines table
    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setBackground(Color.WHITE);

        JLabel heading = new JLabel("Registered Medicines");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(NAVY);

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );
        searchPanel.setBackground(Color.WHITE);

        JLabel searchLabel = new JLabel("Search:");

        txtSearch = createTextField();
        txtSearch.setPreferredSize(new Dimension(200, 32));

        JButton btnClearSearch = createButton("Clear Search", ORANGE);

        btnClearSearch.addActionListener(e -> {
            txtSearch.setText("");
            loadMedicines();
        });

        searchPanel.add(searchLabel);
        searchPanel.add(txtSearch);
        searchPanel.add(btnClearSearch);

        top.add(heading, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        String[] columns = {
            "Medicine ID",
            "Medicine Name",
            "Quantity",
            "Unit Price",
            "Expiry Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        medicineTable = new JTable(tableModel);

        medicineTable.setRowHeight(28);
        medicineTable.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        medicineTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        medicineTable.getTableHeader().setBackground(NAVY);
        medicineTable.getTableHeader().setForeground(Color.WHITE);

        medicineTable.setSelectionBackground(
                new Color(214, 234, 248)
        );

        medicineTable.setSelectionForeground(Color.BLACK);

        medicineTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        medicineTable.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {
                        populateFormFromTable();
                    }
                });

        JScrollPane scrollPane = new JScrollPane(medicineTable);

        panel.add(scrollPane, BorderLayout.CENTER);

        // Automatic search
        txtSearch.getDocument().addDocumentListener(
                new DocumentListener() {

            public void insertUpdate(DocumentEvent e) {
                searchMedicines();
            }

            public void removeUpdate(DocumentEvent e) {
                searchMedicines();
            }

            public void changedUpdate(DocumentEvent e) {
                searchMedicines();
            }
        });

        return panel;
    }

    // Create text field
    private JTextField createTextField() {

        JTextField field = new JTextField();

        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        field.setPreferredSize(
                new Dimension(150, 32)
        );

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(200, 205, 215)
                ),
                new EmptyBorder(5, 8, 5, 8)
        ));

        return field;
    }

    // Create labelled field
    private void addField(
            JPanel panel,
            String label,
            JComponent field) {

        JPanel fieldPanel = new JPanel(
                new BorderLayout(3, 5)
        );

        fieldPanel.setBackground(Color.WHITE);

        JLabel lbl = new JLabel(label);

        lbl.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        lbl.setForeground(
                new Color(65, 75, 90)
        );

        fieldPanel.add(lbl, BorderLayout.NORTH);
        fieldPanel.add(field, BorderLayout.CENTER);

        panel.add(fieldPanel);
    }

    // Create styled button
    private JButton createButton(
            String text,
            Color color) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.setPreferredSize(
                new Dimension(135, 35)
        );

        return button;
    }

    // Read and validate form data
    private Medicine getMedicineFromForm() {

        String name = txtMedicineName.getText().trim();
        String quantityText = txtQuantity.getText().trim();
        String priceText = txtUnitPrice.getText().trim();
        String expiryText = txtExpiryDate.getText().trim();

        if (name.isEmpty()
                || quantityText.isEmpty()
                || priceText.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter the medicine name, quantity and unit price.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return null;
        }

        int quantity;
        BigDecimal price;

        try {

            quantity = Integer.parseInt(quantityText);

            if (quantity < 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Quantity must be a whole number equal to or greater than zero.",
                    "Invalid Quantity",
                    JOptionPane.ERROR_MESSAGE
            );

            return null;
        }

        try {

            price = new BigDecimal(priceText);

            if (price.compareTo(BigDecimal.ZERO) < 0
                    || price.scale() > 2) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid unit price with no more than two decimal places.",
                    "Invalid Price",
                    JOptionPane.ERROR_MESSAGE
            );

            return null;
        }

        LocalDate expiryDate = null;

        if (!expiryText.isEmpty()) {

            try {

                expiryDate = LocalDate.parse(expiryText);

            } catch (DateTimeParseException e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Enter the expiry date in YYYY-MM-DD format.\n"
                        + "Example: 2027-05-18",
                        "Invalid Expiry Date",
                        JOptionPane.ERROR_MESSAGE
                );

                return null;
            }
        }

        return new Medicine(
                name,
                quantity,
                price,
                expiryDate
        );
    }

    // Add medicine
    private void addMedicine() {

        if (!checkManagementPermission()) {
            return;
        }

        Medicine medicine = getMedicineFromForm();

        if (medicine == null) {
            return;
        }

        if (medicineDAO.addMedicine(medicine)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Medicine added successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            txtSearch.setText("");
            loadMedicines();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Medicine registration failed. Check the NetBeans Output window.",
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Update medicine
    private void updateMedicine() {

        if (!checkManagementPermission()) {
            return;
        }

        if (selectedMedicineId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a medicine from the table first.",
                    "No Medicine Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Medicine medicine = getMedicineFromForm();

        if (medicine == null) {
            return;
        }

        medicine.setMedicineId(selectedMedicineId);

        if (medicineDAO.updateMedicine(medicine)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Medicine updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            txtSearch.setText("");
            loadMedicines();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Medicine update failed. Check the NetBeans Output window.",
                    "Update Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Delete medicine
    private void deleteMedicine() {

        if (!checkManagementPermission()) {
            return;
        }

        if (selectedMedicineId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a medicine from the table first.",
                    "No Medicine Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this medicine?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (medicineDAO.deleteMedicine(selectedMedicineId)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Medicine deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                clearForm();
                txtSearch.setText("");
                loadMedicines();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Medicine deletion failed. Check the NetBeans Output window.",
                        "Deletion Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // Load all medicines
    private void loadMedicines() {

        tableModel.setRowCount(0);

        for (Medicine medicine : medicineDAO.getAllMedicines()) {
            addMedicineToTable(medicine);
        }
    }

    // Search medicines
    private void searchMedicines() {

        String keyword = txtSearch.getText().trim();

        if (keyword.isEmpty()) {
            loadMedicines();
            return;
        }

        tableModel.setRowCount(0);

        for (Medicine medicine
                : medicineDAO.searchMedicines(keyword)) {

            addMedicineToTable(medicine);
        }
    }

    // Add medicine to table
    private void addMedicineToTable(Medicine medicine) {

        tableModel.addRow(new Object[]{
            medicine.getMedicineId(),
            medicine.getMedicineName(),
            medicine.getQuantity(),
            medicine.getUnitPrice(),
            medicine.getExpiryDate() == null
                    ? "Not specified"
                    : medicine.getExpiryDate()
        });
    }

    // Populate form when a table row is selected
    private void populateFormFromTable() {

        int row = medicineTable.getSelectedRow();

        if (row == -1) {
            return;
        }

        selectedMedicineId = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        txtMedicineName.setText(valueAt(row, 1));
        txtQuantity.setText(valueAt(row, 2));
        txtUnitPrice.setText(valueAt(row, 3));

        String expiry = valueAt(row, 4);

        txtExpiryDate.setText(
                expiry.equals("Not specified") ? "" : expiry
        );
    }

    // Safely read table values
    private String valueAt(int row, int column) {

        Object value = tableModel.getValueAt(row, column);

        return value == null ? "" : value.toString();
    }

    // Clear registration form
    private void clearForm() {

        selectedMedicineId = -1;

        txtMedicineName.setText("");
        txtQuantity.setText("");
        txtUnitPrice.setText("");
        txtExpiryDate.setText("");

        medicineTable.clearSelection();
    }

    // Main method for standalone testing
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new MedicineView("Admin").setVisible(true);
        });
    }
}