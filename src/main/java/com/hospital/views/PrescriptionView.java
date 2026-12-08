
package com.hospital.views;

import com.hospital.dao.PrescriptionDAO;
import com.hospital.dao.PatientDAO;
import com.hospital.dao.DoctorDAO;

import com.hospital.models.Prescription;
import com.hospital.models.Patient;
import com.hospital.models.Doctor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

public class PrescriptionView extends JFrame {

    private final PrescriptionDAO prescriptionDAO =
            new PrescriptionDAO();

    private final PatientDAO patientDAO =
            new PatientDAO();

    private final DoctorDAO doctorDAO =
            new DoctorDAO();

    private final String role;

    private final boolean canManagePrescriptions;
    private final boolean canDeletePrescriptions;

    private JComboBox<IdNameChoice> cmbPatient;
    private JComboBox<IdNameChoice> cmbDoctor;

    private JTextField txtPrescriptionDate;
    private JTextField txtSearch;

    private JTable prescriptionTable;
    private DefaultTableModel tableModel;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;

    private int selectedPrescriptionId = -1;

    private final Map<Integer, String> patientNames =
            new HashMap<>();

    private final Map<Integer, String> doctorNames =
            new HashMap<>();

    private final Color NAVY = new Color(25, 42, 86);
    private final Color GREEN = new Color(39, 174, 96);
    private final Color BLUE = new Color(41, 128, 185);
    private final Color RED = new Color(192, 57, 43);
    private final Color ORANGE = new Color(230, 126, 34);
    private final Color LIGHT = new Color(245, 247, 250);

    public PrescriptionView(String role) {

    this.role = role == null ? "" : role.trim();

    // Pass authenticated user's role to all DAOs
    prescriptionDAO.setRole(this.role);
    patientDAO.setRole(this.role);
    doctorDAO.setRole(this.role);

    boolean authorized =
            this.role.equalsIgnoreCase("Admin")
            || this.role.equalsIgnoreCase("Doctor")
            || this.role.equalsIgnoreCase("Pharmacist");

    // Initialize permissions before any possible return.
    this.canManagePrescriptions = authorized;

    this.canDeletePrescriptions =
            authorized && this.role.equalsIgnoreCase("Admin");

    if (!authorized) {

        JOptionPane.showMessageDialog(
                null,
                "You do not have permission to access Prescriptions.",
                "Access Denied",
                JOptionPane.ERROR_MESSAGE
        );

        dispose();
        return;
    }

    setTitle("Hospital Management System - Prescriptions");
    setSize(1100, 700);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setLocationRelativeTo(null);
    setLayout(new BorderLayout(10, 10));

    getContentPane().setBackground(LIGHT);

    add(createHeader(), BorderLayout.NORTH);
    add(createMainPanel(), BorderLayout.CENTER);

    loadDropdowns();
    loadPrescriptions();

    applyRolePermissions();
}

    // ==========================================
    // HEADER
    // ==========================================

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("PRESCRIPTIONS MANAGEMENT");

        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
                "Create, update, search and manage patient prescriptions"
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

    // ==========================================
    // MAIN PANEL
    // ==========================================

    private JPanel createMainPanel() {

        JPanel main = new JPanel(new BorderLayout(10, 10));

        main.setBackground(LIGHT);
        main.setBorder(new EmptyBorder(10, 15, 15, 15));

        main.add(createFormPanel(), BorderLayout.NORTH);
        main.add(createTablePanel(), BorderLayout.CENTER);

        return main;
    }

    // ==========================================
    // PRESCRIPTION FORM
    // ==========================================

    private JPanel createFormPanel() {

        JPanel outer = new JPanel(new BorderLayout(10, 10));

        outer.setBackground(Color.WHITE);

        outer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 225, 230)
                ),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel heading = new JLabel("Prescription Details");

        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(NAVY);

        outer.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(1, 3, 15, 10));

        fields.setBackground(Color.WHITE);

        cmbPatient = new JComboBox<>();
        cmbDoctor = new JComboBox<>();

        txtPrescriptionDate = createTextField();
        txtPrescriptionDate.setText(LocalDate.now().toString());

        addField(fields, "Select Patient", cmbPatient);
        addField(fields, "Select Doctor", cmbDoctor);

        addField(
                fields,
                "Prescription Date (YYYY-MM-DD)",
                txtPrescriptionDate
        );

        outer.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        buttons.setBackground(Color.WHITE);

        btnAdd = createButton("Add Prescription", GREEN);
        btnUpdate = createButton("Update Prescription", BLUE);
        btnDelete = createButton("Delete Prescription", RED);
        btnClear = createButton("Clear Form", ORANGE);

        JButton btnRefresh = createButton("Refresh", NAVY);

        btnAdd.addActionListener(e -> addPrescription());
        btnUpdate.addActionListener(e -> updatePrescription());
        btnDelete.addActionListener(e -> deletePrescription());
        btnClear.addActionListener(e -> clearForm());

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadDropdowns();
            loadPrescriptions();
        });

        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);
        buttons.add(btnRefresh);

        outer.add(buttons, BorderLayout.SOUTH);

        return outer;
    }

    // ==========================================
    // PRESCRIPTIONS TABLE
    // ==========================================

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 225, 230)
                ),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel top = new JPanel(new BorderLayout(10, 10));

        top.setBackground(Color.WHITE);

        JLabel heading = new JLabel("Registered Prescriptions");

        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(NAVY);

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        searchPanel.setBackground(Color.WHITE);

        txtSearch = createTextField();
        txtSearch.setPreferredSize(new Dimension(200, 32));

        JButton btnClearSearch = createButton("Clear Search", ORANGE);

        btnClearSearch.addActionListener(e -> {
            txtSearch.setText("");
            loadPrescriptions();
        });

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnClearSearch);

        top.add(heading, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        String[] columns = {
            "Prescription ID",
            "Patient ID",
            "Patient Name",
            "Doctor ID",
            "Doctor Name",
            "Prescription Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        prescriptionTable = new JTable(tableModel);

        prescriptionTable.setRowHeight(28);

        prescriptionTable.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        prescriptionTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        prescriptionTable.getTableHeader().setBackground(NAVY);
        prescriptionTable.getTableHeader().setForeground(Color.WHITE);

        prescriptionTable.setSelectionBackground(
                new Color(214, 234, 248)
        );

        prescriptionTable.setSelectionForeground(Color.BLACK);

        prescriptionTable.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {
                        populateFormFromTable();
                    }
                });

        JScrollPane scrollPane = new JScrollPane(prescriptionTable);

        panel.add(scrollPane, BorderLayout.CENTER);

        txtSearch.getDocument().addDocumentListener(
                new DocumentListener() {

            public void insertUpdate(DocumentEvent e) {
                searchPrescriptions();
            }

            public void removeUpdate(DocumentEvent e) {
                searchPrescriptions();
            }

            public void changedUpdate(DocumentEvent e) {
                searchPrescriptions();
            }
        });

        return panel;
    }

    // ==========================================
    // ROLE PERMISSIONS
    // ==========================================

    private void applyRolePermissions() {

        btnAdd.setEnabled(canManagePrescriptions);
        btnUpdate.setEnabled(canManagePrescriptions);
        btnDelete.setEnabled(canDeletePrescriptions);
        btnClear.setEnabled(canManagePrescriptions);

        cmbPatient.setEnabled(canManagePrescriptions);
        cmbDoctor.setEnabled(canManagePrescriptions);
        txtPrescriptionDate.setEnabled(canManagePrescriptions);
    }

    private boolean checkManagementPermission() {

        if (!canManagePrescriptions) {

            JOptionPane.showMessageDialog(
                    this,
                    "You do not have permission to manage prescriptions.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;
        }

        return true;
    }

    private boolean checkDeletePermission() {

        if (!canDeletePrescriptions) {

            JOptionPane.showMessageDialog(
                    this,
                    "Only administrators can delete prescriptions.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;
        }

        return true;
    }

    // ==========================================
    // LOAD PATIENT AND DOCTOR DROPDOWNS
    // ==========================================

    private void loadDropdowns() {

        cmbPatient.removeAllItems();
        cmbDoctor.removeAllItems();

        patientNames.clear();
        doctorNames.clear();

        for (Patient patient : patientDAO.getAllPatients()) {

            int id = patient.getPatientId();

            String name = patient.getFirstName()
                    + " " + patient.getLastName();

            patientNames.put(id, name);

            cmbPatient.addItem(
                    new IdNameChoice(id, name)
            );
        }

        for (Doctor doctor : doctorDAO.getAllDoctors()) {

            int id = doctor.getDoctorsId();

            String name = doctor.getFirstName()
                    + " " + doctor.getLastName();

            doctorNames.put(id, name);

            cmbDoctor.addItem(
                    new IdNameChoice(id, name)
            );
        }
    }

    // ==========================================
    // VALIDATE FORM DATA
    // ==========================================

    private Prescription getPrescriptionFromForm() {

        IdNameChoice patientChoice =
                (IdNameChoice) cmbPatient.getSelectedItem();

        IdNameChoice doctorChoice =
                (IdNameChoice) cmbDoctor.getSelectedItem();

        if (patientChoice == null || doctorChoice == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please register at least one patient and one doctor first.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return null;
        }

        LocalDate prescriptionDate;

        try {

            prescriptionDate = LocalDate.parse(
                    txtPrescriptionDate.getText().trim()
            );

        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter the prescription date in YYYY-MM-DD format.",
                    "Invalid Date",
                    JOptionPane.ERROR_MESSAGE
            );

            return null;
        }

        return new Prescription(
                patientChoice.getId(),
                doctorChoice.getId(),
                prescriptionDate
        );
    }

    // ==========================================
    // ADD PRESCRIPTION
    // ==========================================

    private void addPrescription() {

        if (!checkManagementPermission()) {
            return;
        }

        Prescription prescription = getPrescriptionFromForm();

        if (prescription == null) {
            return;
        }

        if (prescriptionDAO.addPrescription(prescription)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Prescription registered successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            txtSearch.setText("");
            loadPrescriptions();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Prescription registration failed. Check NetBeans Output.",
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ==========================================
    // UPDATE PRESCRIPTION
    // ==========================================

    private void updatePrescription() {

        if (!checkManagementPermission()) {
            return;
        }

        if (selectedPrescriptionId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a prescription from the table first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Prescription prescription = getPrescriptionFromForm();

        if (prescription == null) {
            return;
        }

        prescription.setPrescriptionId(selectedPrescriptionId);

        if (prescriptionDAO.updatePrescription(prescription)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Prescription updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            txtSearch.setText("");
            loadPrescriptions();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Prescription update failed. Check NetBeans Output.",
                    "Update Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ==========================================
    // DELETE PRESCRIPTION
    // ==========================================

    private void deletePrescription() {

        if (!checkDeletePermission()) {
            return;
        }

        if (selectedPrescriptionId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a prescription first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this prescription?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (prescriptionDAO.deletePrescription(
                    selectedPrescriptionId)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Prescription deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                clearForm();
                txtSearch.setText("");
                loadPrescriptions();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Prescription deletion failed. Check NetBeans Output.",
                        "Deletion Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // ==========================================
    // LOAD PRESCRIPTIONS
    // ==========================================

    private void loadPrescriptions() {

        tableModel.setRowCount(0);

        for (Prescription prescription
                : prescriptionDAO.getAllPrescriptions()) {

            addPrescriptionToTable(prescription);
        }
    }

    // ==========================================
    // SEARCH PRESCRIPTIONS
    // ==========================================

    private void searchPrescriptions() {

        String keyword = txtSearch.getText().trim();

        if (keyword.isEmpty()) {
            loadPrescriptions();
            return;
        }

        tableModel.setRowCount(0);

        for (Prescription prescription
                : prescriptionDAO.searchPrescriptions(keyword)) {

            addPrescriptionToTable(prescription);
        }
    }

    // ==========================================
    // ADD PRESCRIPTION TO TABLE
    // ==========================================

    private void addPrescriptionToTable(
            Prescription prescription) {

        int patientId = prescription.getPatientId();
        int doctorId = prescription.getDoctorsId();

        tableModel.addRow(new Object[]{

            prescription.getPrescriptionId(),

            patientId,

            patientNames.getOrDefault(
                    patientId, "Unknown Patient"
            ),

            doctorId,

            doctorNames.getOrDefault(
                    doctorId, "Unknown Doctor"
            ),

            prescription.getPrescriptionDate()
        });
    }

    // ==========================================
    // SELECT TABLE ROW
    // ==========================================

    private void populateFormFromTable() {

        int row = prescriptionTable.getSelectedRow();

        if (row == -1) {
            return;
        }

        selectedPrescriptionId = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        int patientId = Integer.parseInt(
                tableModel.getValueAt(row, 1).toString()
        );

        int doctorId = Integer.parseInt(
                tableModel.getValueAt(row, 3).toString()
        );

        selectDropdownItem(cmbPatient, patientId);
        selectDropdownItem(cmbDoctor, doctorId);

        txtPrescriptionDate.setText(
                tableModel.getValueAt(row, 5).toString()
        );
    }

    private void selectDropdownItem(
            JComboBox<IdNameChoice> comboBox,
            int id) {

        for (int i = 0; i < comboBox.getItemCount(); i++) {

            IdNameChoice item = comboBox.getItemAt(i);

            if (item.getId() == id) {
                comboBox.setSelectedIndex(i);
                return;
            }
        }

        comboBox.setSelectedIndex(-1);
    }

    // ==========================================
    // CLEAR FORM
    // ==========================================

    private void clearForm() {

        selectedPrescriptionId = -1;

        prescriptionTable.clearSelection();

        if (cmbPatient.getItemCount() > 0) {
            cmbPatient.setSelectedIndex(0);
        }

        if (cmbDoctor.getItemCount() > 0) {
            cmbDoctor.setSelectedIndex(0);
        }

        txtPrescriptionDate.setText(
                LocalDate.now().toString()
        );
    }

    // ==========================================
    // HELPER COMPONENTS
    // ==========================================

    private JTextField createTextField() {

        JTextField field = new JTextField();

        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        field.setPreferredSize(
                new Dimension(160, 32)
        );

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(200, 205, 215)
                ),
                new EmptyBorder(5, 8, 5, 8)
        ));

        return field;
    }

    private void addField(
            JPanel panel,
            String label,
            JComponent component) {

        JPanel fieldPanel = new JPanel(
                new BorderLayout(3, 5)
        );

        fieldPanel.setBackground(Color.WHITE);

        JLabel lbl = new JLabel(label);

        lbl.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        fieldPanel.add(lbl, BorderLayout.NORTH);
        fieldPanel.add(component, BorderLayout.CENTER);

        panel.add(fieldPanel);
    }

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
                new Dimension(150, 35)
        );

        return button;
    }

    // ==========================================
    // DROPDOWN ITEM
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
            return name + " (ID: " + id + ")";
        }
    }

    // ==========================================
    // MAIN METHOD
    // ==========================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new PrescriptionView("Admin").setVisible(true);
        });
    }
}