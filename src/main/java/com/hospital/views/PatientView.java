
package com.hospital.views;

import com.hospital.dao.PatientDAO;
import com.hospital.models.Patient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class PatientView extends JFrame {

    private final PatientDAO patientDAO = new PatientDAO();
    private final String role;
    private final boolean canManagePatients;

    private JTextField txtFirstName;
    private JTextField txtLastName;
    private JTextField txtDateOfBirth;
    private JComboBox<String> cmbGender;
    private JTextField txtPhone;
    private JTextField txtEmail;
    private JTextField txtAddress;
    private JTextField txtEmergencyContact;
    private JTextField txtSearch;

    private JTable patientTable;
    private DefaultTableModel tableModel;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;

    private int selectedPatientId = -1;

    private final Color NAVY = new Color(25, 42, 86);
    private final Color GREEN = new Color(39, 174, 96);
    private final Color BLUE = new Color(41, 128, 185);
    private final Color RED = new Color(192, 57, 43);
    private final Color ORANGE = new Color(230, 126, 34);
    private final Color LIGHT = new Color(245, 247, 250);

    public PatientView(String role) {

        this.role = role == null ? "" : role.trim();


        this.canManagePatients =
                this.role.equalsIgnoreCase("Admin")
                || this.role.equalsIgnoreCase("Receptionist");

        if (!canManagePatients
                && !this.role.equalsIgnoreCase("Doctor")) {

            JOptionPane.showMessageDialog(
                    null,
                    "You are not authorized to access Patient Management.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
            );

            dispose();
            return;
        }

        setTitle("Hospital Management System - Patient Management");
        setSize(1150, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(LIGHT);

        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        loadPatients();
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("PATIENT MANAGEMENT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
                "Register, update, search and manage patients | Role: " + role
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

    private JPanel createMainPanel() {

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(LIGHT);
        main.setBorder(new EmptyBorder(10, 15, 15, 15));

        main.add(createFormPanel(), BorderLayout.NORTH);
        main.add(createTablePanel(), BorderLayout.CENTER);

        return main;
    }

    private JPanel createFormPanel() {

        JPanel outer = new JPanel(new BorderLayout(10, 10));
        outer.setBackground(Color.WHITE);
        outer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel heading = new JLabel("Patient Registration Details");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(NAVY);

        outer.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(4, 4, 12, 12));
        fields.setBackground(Color.WHITE);

        txtFirstName = createTextField();
        txtLastName = createTextField();
        txtDateOfBirth = createTextField();

        cmbGender = new JComboBox<>(
                new String[]{"Select Gender", "Male", "Female", "Other"}
        );

        txtPhone = createTextField();
        txtEmail = createTextField();
        txtAddress = createTextField();
        txtEmergencyContact = createTextField();

        styleComboBox(cmbGender);

        addField(fields, "First Name", txtFirstName);
        addField(fields, "Last Name", txtLastName);
        addField(fields, "Date of Birth (YYYY-MM-DD)", txtDateOfBirth);
        addField(fields, "Gender", cmbGender);
        addField(fields, "Phone", txtPhone);
        addField(fields, "Email", txtEmail);
        addField(fields, "Address", txtAddress);
        addField(fields, "Emergency Contact", txtEmergencyContact);

        outer.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttons.setBackground(Color.WHITE);

        btnAdd = createButton("Add Patient", GREEN);
        btnUpdate = createButton("Update Patient", BLUE);
        btnDelete = createButton("Delete Patient", RED);

        JButton btnClear = createButton("Clear Form", ORANGE);
        JButton btnRefresh = createButton("Refresh", NAVY);

        btnAdd.addActionListener(e -> addPatient());
        btnUpdate.addActionListener(e -> updatePatient());
        btnDelete.addActionListener(e -> deletePatient());

        btnClear.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> loadPatients());

        if (!canManagePatients) {

            btnAdd.setEnabled(false);
            btnUpdate.setEnabled(false);
            btnDelete.setEnabled(false);

            setFormEditable(false);
        }

        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);
        buttons.add(btnRefresh);

        outer.add(buttons, BorderLayout.SOUTH);

        return outer;
    }

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setBackground(Color.WHITE);

        JLabel heading = new JLabel("Registered Patients");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(NAVY);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setBackground(Color.WHITE);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        txtSearch = createTextField();
        txtSearch.setPreferredSize(new Dimension(220, 32));

        JButton btnClearSearch = createButton("Clear Search", ORANGE);

        btnClearSearch.addActionListener(e -> {
            txtSearch.setText("");
            loadPatients();
        });

        searchPanel.add(searchLabel);
        searchPanel.add(txtSearch);
        searchPanel.add(btnClearSearch);

        top.add(heading, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        String[] columns = {
            "Patient ID", "First Name", "Last Name",
            "Date of Birth", "Gender", "Phone",
            "Email", "Address", "Emergency Contact"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        patientTable = new JTable(tableModel);
        patientTable.setRowHeight(28);
        patientTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        patientTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        patientTable.getTableHeader().setBackground(NAVY);
        patientTable.getTableHeader().setForeground(Color.WHITE);

        patientTable.setSelectionBackground(new Color(214, 234, 248));
        patientTable.setSelectionForeground(Color.BLACK);
        patientTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] widths = {75, 110, 110, 110, 80, 110, 160, 170, 150};

        for (int i = 0; i < widths.length; i++) {
            patientTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        patientTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromTable();
            }
        });

        JScrollPane scrollPane = new JScrollPane(patientTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {

            public void insertUpdate(DocumentEvent e) {
                searchPatients();
            }

            public void removeUpdate(DocumentEvent e) {
                searchPatients();
            }

            public void changedUpdate(DocumentEvent e) {
                searchPatients();
            }
        });

        return panel;
    }

    private JTextField createTextField() {

        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(150, 32));

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 205, 215)),
                new EmptyBorder(5, 8, 5, 8)
        ));

        return field;
    }

    private void styleComboBox(JComboBox<String> combo) {

        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(150, 32));
    }

    private void addField(
            JPanel panel,
            String label,
            JComponent field
    ) {

        JPanel fieldPanel = new JPanel(new BorderLayout(3, 5));
        fieldPanel.setBackground(Color.WHITE);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(65, 75, 90));

        fieldPanel.add(lbl, BorderLayout.NORTH);
        fieldPanel.add(field, BorderLayout.CENTER);

        panel.add(fieldPanel);
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(125, 35));

        return button;
    }

    private void setFormEditable(boolean editable) {

        txtFirstName.setEditable(editable);
        txtLastName.setEditable(editable);
        txtDateOfBirth.setEditable(editable);
        cmbGender.setEnabled(editable);
        txtPhone.setEditable(editable);
        txtEmail.setEditable(editable);
        txtAddress.setEditable(editable);
        txtEmergencyContact.setEditable(editable);
    }

    private boolean checkManagementPermission() {

        if (!canManagePatients) {
            JOptionPane.showMessageDialog(
                    this,
                    "Your role does not have permission to modify patient records.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;
        }

        return true;
    }

    private Patient getPatientFromForm() {

        String firstName = txtFirstName.getText().trim();
        String lastName = txtLastName.getText().trim();
        String dobText = txtDateOfBirth.getText().trim();
        String gender = (String) cmbGender.getSelectedItem();

        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String address = txtAddress.getText().trim();
        String emergency = txtEmergencyContact.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty()
                || dobText.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter the first name, last name and date of birth.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return null;
        }

        if (gender == null || gender.equals("Select Gender")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select the patient's gender.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return null;
        }

        LocalDate dob;

        try {
            dob = LocalDate.parse(dobText);

        } catch (DateTimeParseException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter the date of birth in YYYY-MM-DD format.\n"
                    + "Example: 2002-05-18",
                    "Invalid Date",
                    JOptionPane.ERROR_MESSAGE
            );

            return null;
        }

        return new Patient(
                firstName, lastName, dob, gender,
                phone, email, address, emergency
        );
    }

    private void addPatient() {

        if (!checkManagementPermission()) {
            return;
        }

        Patient patient = getPatientFromForm();

        if (patient == null) {
            return;
        }

        if (patientDAO.addPatient(patient)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Patient registered successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            loadPatients();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Patient registration failed. Check the NetBeans output "
                    + "for the database error.",
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void updatePatient() {

        if (!checkManagementPermission()) {
            return;
        }

        if (selectedPatientId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a patient from the table first.",
                    "No Patient Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Patient patient = getPatientFromForm();

        if (patient == null) {
            return;
        }

        patient.setPatientId(selectedPatientId);

        if (patientDAO.updatePatient(patient)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Patient updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            loadPatients();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Patient update failed. Check the NetBeans output.",
                    "Update Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void deletePatient() {

        if (!checkManagementPermission()) {
            return;
        }

        if (selectedPatientId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a patient from the table first.",
                    "No Patient Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this patient?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (patientDAO.deletePatient(selectedPatientId)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Patient deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                clearForm();
                loadPatients();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Patient deletion failed. The patient may have "
                        + "related records in other tables.",
                        "Deletion Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void loadPatients() {

        tableModel.setRowCount(0);

        for (Patient patient : patientDAO.getAllPatients()) {
            addPatientToTable(patient);
        }
    }

    private void searchPatients() {

        String keyword = txtSearch.getText().trim();

        if (keyword.isEmpty()) {
            loadPatients();
            return;
        }

        tableModel.setRowCount(0);

        for (Patient patient : patientDAO.searchPatients(keyword)) {
            addPatientToTable(patient);
        }
    }

    private void addPatientToTable(Patient patient) {

        tableModel.addRow(new Object[]{
            patient.getPatientId(),
            patient.getFirstName(),
            patient.getLastName(),
            patient.getDateOfBirth(),
            patient.getGender(),
            patient.getPhone(),
            patient.getEmail(),
            patient.getAddress(),
            patient.getEmergencyContact()
        });
    }

    private void populateFormFromTable() {

        int row = patientTable.getSelectedRow();

        if (row == -1) {
            return;
        }

        selectedPatientId = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        txtFirstName.setText(valueAt(row, 1));
        txtLastName.setText(valueAt(row, 2));
        txtDateOfBirth.setText(valueAt(row, 3));
        cmbGender.setSelectedItem(valueAt(row, 4));
        txtPhone.setText(valueAt(row, 5));
        txtEmail.setText(valueAt(row, 6));
        txtAddress.setText(valueAt(row, 7));
        txtEmergencyContact.setText(valueAt(row, 8));
    }

    private String valueAt(int row, int column) {

        Object value = tableModel.getValueAt(row, column);

        return value == null ? "" : value.toString();
    }

    private void clearForm() {

        selectedPatientId = -1;

        txtFirstName.setText("");
        txtLastName.setText("");
        txtDateOfBirth.setText("");
        cmbGender.setSelectedIndex(0);
        txtPhone.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        txtEmergencyContact.setText("");

        patientTable.clearSelection();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new PatientView("Admin").setVisible(true);
        });
    }
}