
package com.hospital.views;

import com.hospital.dao.PrescriptionItemDAO;
import com.hospital.dao.PrescriptionDAO;
import com.hospital.dao.MedicineDAO;

import com.hospital.models.PrescriptionItem;
import com.hospital.models.Prescription;
import com.hospital.models.Medicine;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PrescriptionItemView extends JFrame {

    private final PrescriptionItemDAO itemDAO =
            new PrescriptionItemDAO();

    private final PrescriptionDAO prescriptionDAO =
            new PrescriptionDAO();

    private final MedicineDAO medicineDAO =
            new MedicineDAO();

    private final String role;

    private final boolean canManageItems;
    private final boolean canDeleteItems;

    private JComboBox<IdNameChoice> prescriptionCombo;
    private JComboBox<IdNameChoice> medicineCombo;

    private JTextField dosageField;
    private JTextField frequencyField;
    private JTextField durationField;
    private JTextField searchField;

    private JTable itemTable;
    private DefaultTableModel tableModel;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;

    private int selectedItemId = -1;

    // Colours
    private final Color NAVY = new Color(25, 42, 86);
    private final Color GREEN = new Color(39, 174, 96);
    private final Color BLUE = new Color(52, 152, 219);
    private final Color RED = new Color(231, 76, 60);
    private final Color ORANGE = new Color(230, 126, 34);
    private final Color GREY = new Color(236, 240, 241);

    // ==========================================
// CONSTRUCTOR
// ==========================================

public PrescriptionItemView(String role) {

    this.role = role == null ? "" : role.trim();

    // Pass authenticated user's role to all DAOs
    itemDAO.setRole(this.role);
    prescriptionDAO.setRole(this.role);
    medicineDAO.setRole(this.role);

    boolean authorized =
            this.role.equalsIgnoreCase("Admin")
            || this.role.equalsIgnoreCase("Doctor")
            || this.role.equalsIgnoreCase("Pharmacist");

    this.canManageItems = authorized;

    this.canDeleteItems =
            authorized && this.role.equalsIgnoreCase("Admin");

    if (!authorized) {

        JOptionPane.showMessageDialog(
                null,
                "You do not have permission to access Prescription Items.",
                "Access Denied",
                JOptionPane.ERROR_MESSAGE
        );

        dispose();
        return;
    }

    setTitle("Prescription Items Management");
    setSize(1100, 700);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

    setLayout(new BorderLayout(10, 10));
    getContentPane().setBackground(GREY);

    initializeComponents();

    loadDropdowns();
    loadItems();

    applyRolePermissions();
}

    // ==========================================
    // INITIALIZE COMPONENTS
    // ==========================================

    private void initializeComponents() {

        // HEADER
        JPanel header = new JPanel();
        header.setBackground(NAVY);
        header.setPreferredSize(new Dimension(1100, 65));

        JLabel title = new JLabel("PRESCRIPTION ITEMS MANAGEMENT");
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

        // FORM PANEL
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBackground(Color.WHITE);

        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(NAVY),
                "Prescription Item Details"
        ));

        prescriptionCombo = new JComboBox<>();
        medicineCombo = new JComboBox<>();

        dosageField = new JTextField();
        frequencyField = new JTextField();
        durationField = new JTextField();

        formPanel.add(new JLabel("Prescription:"));
        formPanel.add(prescriptionCombo);

        formPanel.add(new JLabel("Medicine:"));
        formPanel.add(medicineCombo);

        formPanel.add(new JLabel("Dosage:"));
        formPanel.add(dosageField);

        formPanel.add(new JLabel("Frequency:"));
        formPanel.add(frequencyField);

        formPanel.add(new JLabel("Duration:"));
        formPanel.add(durationField);

        // BUTTON PANEL
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 10)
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

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBackground(GREY);

        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // SEARCH PANEL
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
            "Item ID",
            "Prescription ID",
            "Medicine ID",
            "Medicine Name",
            "Dosage",
            "Frequency",
            "Duration"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        itemTable = new JTable(tableModel);

        itemTable.setRowHeight(27);

        itemTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        itemTable.getTableHeader().setBackground(NAVY);
        itemTable.getTableHeader().setForeground(Color.WHITE);

        itemTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane scrollPane = new JScrollPane(itemTable);

        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBackground(GREY);

        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(tablePanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addItem());

        updateButton.addActionListener(e -> updateItem());

        deleteButton.addActionListener(e -> deleteItem());

        clearButton.addActionListener(e -> clearForm());

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadDropdowns();
            loadItems();
            clearForm();
        });

        closeButton.addActionListener(e -> dispose());

        searchButton.addActionListener(e -> searchItems());

        searchField.addActionListener(e -> searchItems());

        itemTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                selectTableRow();
            }
        });
    }

    // ==========================================
    // ROLE PERMISSIONS
    // ==========================================

    private void applyRolePermissions() {

        addButton.setEnabled(canManageItems);
        updateButton.setEnabled(canManageItems);
        deleteButton.setEnabled(canDeleteItems);
        clearButton.setEnabled(canManageItems);

        prescriptionCombo.setEnabled(canManageItems);
        medicineCombo.setEnabled(canManageItems);

        dosageField.setEnabled(canManageItems);
        frequencyField.setEnabled(canManageItems);
        durationField.setEnabled(canManageItems);
    }

    private boolean checkManagementPermission() {

        if (!canManageItems) {

            JOptionPane.showMessageDialog(
                    this,
                    "You do not have permission to manage prescription items.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;
        }

        return true;
    }

    private boolean checkDeletePermission() {

        if (!canDeleteItems) {

            JOptionPane.showMessageDialog(
                    this,
                    "Only administrators can delete prescription items.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;
        }

        return true;
    }

    // ==========================================
    // CREATE COLOURED BUTTONS
    // ==========================================

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(100, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // ==========================================
    // LOAD PRESCRIPTION AND MEDICINE DROPDOWNS
    // ==========================================

    private void loadDropdowns() {

        prescriptionCombo.removeAllItems();
        medicineCombo.removeAllItems();

        List<Prescription> prescriptions =
                prescriptionDAO.getAllPrescriptions();

        for (Prescription prescription : prescriptions) {

            prescriptionCombo.addItem(new IdNameChoice(
                    prescription.getPrescriptionId(),
                    "Prescription #" + prescription.getPrescriptionId()
            ));
        }

        List<Medicine> medicines =
                medicineDAO.getAllMedicines();

        for (Medicine medicine : medicines) {

            medicineCombo.addItem(new IdNameChoice(
                    medicine.getMedicineId(),
                    medicine.getMedicineName()
            ));
        }
    }

    // ==========================================
    // LOAD ALL PRESCRIPTION ITEMS
    // ==========================================

    private void loadItems() {

        tableModel.setRowCount(0);

        List<PrescriptionItem> items =
                itemDAO.getAllPrescriptionItems();

        for (PrescriptionItem item : items) {

            String medicineName =
                    getMedicineName(item.getMedicineId());

            tableModel.addRow(new Object[]{
                item.getItemId(),
                item.getPrescriptionId(),
                item.getMedicineId(),
                medicineName,
                item.getDosage(),
                item.getFrequency(),
                item.getDuration()
            });
        }
    }

    // ==========================================
    // GET MEDICINE NAME
    // ==========================================

    private String getMedicineName(int medicineId) {

        List<Medicine> medicines =
                medicineDAO.getAllMedicines();

        for (Medicine medicine : medicines) {

            if (medicine.getMedicineId() == medicineId) {
                return medicine.getMedicineName();
            }
        }

        return "Unknown Medicine";
    }

    // ==========================================
    // VALIDATE FORM
    // ==========================================

    private boolean validateForm() {

        if (prescriptionCombo.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a prescription."
            );

            return false;
        }

        if (medicineCombo.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a medicine."
            );

            return false;
        }

        if (dosageField.getText().trim().isEmpty()
                || frequencyField.getText().trim().isEmpty()
                || durationField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields."
            );

            return false;
        }

        return true;
    }

    // ==========================================
    // CREATE PRESCRIPTION ITEM OBJECT
    // ==========================================

    private PrescriptionItem getFormData() {

        IdNameChoice prescription =
                (IdNameChoice) prescriptionCombo.getSelectedItem();

        IdNameChoice medicine =
                (IdNameChoice) medicineCombo.getSelectedItem();

        return new PrescriptionItem(
                prescription.getId(),
                medicine.getId(),
                dosageField.getText().trim(),
                frequencyField.getText().trim(),
                durationField.getText().trim()
        );
    }

    // ==========================================
    // ADD ITEM
    // ==========================================

    private void addItem() {

        if (!checkManagementPermission()) {
            return;
        }

        if (!validateForm()) {
            return;
        }

        PrescriptionItem item = getFormData();

        if (itemDAO.addPrescriptionItem(item)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Prescription item added successfully!"
            );

            loadItems();
            clearForm();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Failed to add prescription item. Check the database and console."
            );
        }
    }

    // ==========================================
    // UPDATE ITEM
    // ==========================================

    private void updateItem() {

        if (!checkManagementPermission()) {
            return;
        }

        if (selectedItemId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item from the table."
            );

            return;
        }

        if (!validateForm()) {
            return;
        }

        PrescriptionItem item = getFormData();

        item.setItemId(selectedItemId);

        if (itemDAO.updatePrescriptionItem(item)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Prescription item updated successfully!"
            );

            loadItems();
            clearForm();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Failed to update prescription item."
            );
        }
    }

    // ==========================================
    // DELETE ITEM
    // ==========================================

    private void deleteItem() {

        if (!checkDeletePermission()) {
            return;
        }

        if (selectedItemId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item from the table."
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this prescription item?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (itemDAO.deletePrescriptionItem(selectedItemId)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Prescription item deleted successfully!"
                );

                loadItems();
                clearForm();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Failed to delete prescription item."
                );
            }
        }
    }

    // ==========================================
    // SEARCH ITEMS
    // ==========================================

    private void searchItems() {

        String keyword = searchField.getText().trim();

        tableModel.setRowCount(0);

        List<PrescriptionItem> items =
                itemDAO.searchPrescriptionItems(keyword);

        for (PrescriptionItem item : items) {

            tableModel.addRow(new Object[]{
                item.getItemId(),
                item.getPrescriptionId(),
                item.getMedicineId(),
                getMedicineName(item.getMedicineId()),
                item.getDosage(),
                item.getFrequency(),
                item.getDuration()
            });
        }
    }

    // ==========================================
    // SELECT TABLE ROW
    // ==========================================

    private void selectTableRow() {

        int row = itemTable.getSelectedRow();

        if (row == -1) {
            return;
        }

        selectedItemId = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        int prescriptionId = Integer.parseInt(
                tableModel.getValueAt(row, 1).toString()
        );

        int medicineId = Integer.parseInt(
                tableModel.getValueAt(row, 2).toString()
        );

        selectDropdownItem(prescriptionCombo, prescriptionId);
        selectDropdownItem(medicineCombo, medicineId);

        dosageField.setText(
                tableModel.getValueAt(row, 4).toString()
        );

        frequencyField.setText(
                tableModel.getValueAt(row, 5).toString()
        );

        durationField.setText(
                tableModel.getValueAt(row, 6).toString()
        );
    }

    // ==========================================
    // SELECT DROPDOWN ITEM BY ID
    // ==========================================

    private void selectDropdownItem(
            JComboBox<IdNameChoice> combo,
            int id) {

        for (int i = 0; i < combo.getItemCount(); i++) {

            if (combo.getItemAt(i).getId() == id) {

                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    // ==========================================
    // CLEAR FORM
    // ==========================================

    private void clearForm() {

        selectedItemId = -1;

        if (prescriptionCombo.getItemCount() > 0) {
            prescriptionCombo.setSelectedIndex(0);
        }

        if (medicineCombo.getItemCount() > 0) {
            medicineCombo.setSelectedIndex(0);
        }

        dosageField.setText("");
        frequencyField.setText("");
        durationField.setText("");

        itemTable.clearSelection();
    }

    // ==========================================
    // DROPDOWN ITEM CLASS
    // ==========================================

    private static class IdNameChoice {

        private final int id;
        private final String name;

        public IdNameChoice(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    // ==========================================
    // MAIN METHOD
    // ==========================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            PrescriptionItemView view =
                    new PrescriptionItemView("Admin");

            view.setVisible(true);
        });
    }
}
