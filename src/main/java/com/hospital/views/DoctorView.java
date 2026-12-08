
package com.hospital.views;

import com.hospital.dao.DoctorDAO;
import com.hospital.models.Doctor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class DoctorView extends JFrame {

    private final DoctorDAO doctorDAO = new DoctorDAO();

    private final String role;
    private final boolean canManageDoctors;

    private JTable doctorTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;

    private final Color NAVY = new Color(25, 42, 86);
    private final Color DARK_NAVY = new Color(17, 29, 61);
    private final Color LIGHT_BACKGROUND = new Color(242, 245, 250);
    private final Color GREEN = new Color(39, 150, 91);
    private final Color BLUE = new Color(40, 116, 190);
    private final Color RED = new Color(190, 55, 55);
    private final Color ORANGE = new Color(224, 125, 45);
    private final Color WHITE = Color.WHITE;

    public DoctorView(String role) {

    this.role = role == null ? "" : role.trim();

    // Pass authenticated user's role to DoctorDAO
    doctorDAO.setRole(this.role);

    this.canManageDoctors =
            this.role.equalsIgnoreCase("Admin");

        boolean canViewDoctors =
                canManageDoctors
                || this.role.equalsIgnoreCase("Receptionist")
                || this.role.equalsIgnoreCase("Doctor");

        if (!canViewDoctors) {

            JOptionPane.showMessageDialog(
                    null,
                    "You are not authorized to access Doctor Management.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
            );

            dispose();
            return;
        }

        setTitle("Hospital Management System - Doctors");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createInterface();
        loadDoctors();
    }

    private void createInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(LIGHT_BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(0, 15, 15, 15));

        // HEADER

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DARK_NAVY);
        headerPanel.setBorder(new EmptyBorder(22, 25, 22, 25));

        JLabel heading = new JLabel("DOCTORS MANAGEMENT");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(WHITE);

        JLabel subtitle = new JLabel(
                "Register, search and manage hospital doctors | Role: " + role
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(190, 205, 235));

        JPanel headingContent = new JPanel();
        headingContent.setLayout(
                new BoxLayout(headingContent, BoxLayout.Y_AXIS)
        );
        headingContent.setBackground(DARK_NAVY);

        headingContent.add(heading);
        headingContent.add(Box.createVerticalStrut(7));
        headingContent.add(subtitle);

        headerPanel.add(headingContent, BorderLayout.WEST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // CENTER PANEL

        JPanel centerPanel = new JPanel(new BorderLayout(10, 12));
        centerPanel.setBackground(LIGHT_BACKGROUND);

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 12)
        );

        searchPanel.setBackground(WHITE);
        searchPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(220, 225, 235)
                        ),
                        new EmptyBorder(5, 10, 5, 10)
                )
        );

        JLabel searchLabel = new JLabel("Search Doctor:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 13));
        searchLabel.setForeground(NAVY);

        searchField = new JTextField(22);
        searchField.setFont(new Font("Arial", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(230, 32));

        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear Search");

        styleButton(searchButton, BLUE);
        styleButton(clearButton, ORANGE);

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);

        centerPanel.add(searchPanel, BorderLayout.NORTH);

        // DOCTORS TABLE

        String[] columns = {
            "Doctor ID",
            "First Name",
            "Last Name",
            "Specialization",
            "Phone",
            "Email",
            "Department ID"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        doctorTable = new JTable(tableModel);

        doctorTable.setRowHeight(32);
        doctorTable.setFont(new Font("Arial", Font.PLAIN, 13));
        doctorTable.setForeground(new Color(45, 55, 75));
        doctorTable.setBackground(WHITE);
        doctorTable.setSelectionBackground(
                new Color(205, 225, 250)
        );
        doctorTable.setSelectionForeground(DARK_NAVY);
        doctorTable.setGridColor(new Color(220, 225, 235));
        doctorTable.setShowGrid(true);

        doctorTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        doctorTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        JTableHeader tableHeader = doctorTable.getTableHeader();

        tableHeader.setBackground(NAVY);
        tableHeader.setForeground(WHITE);
        tableHeader.setFont(
                new Font("Arial", Font.BOLD, 13)
        );
        tableHeader.setPreferredSize(new Dimension(0, 38));
        tableHeader.setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(doctorTable);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(210, 218, 230)
                )
        );

        scrollPane.getViewport().setBackground(WHITE);

        centerPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // BUTTON PANEL

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 12)
        );

        buttonPanel.setBackground(WHITE);
        buttonPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(220, 225, 235)
                        ),
                        new EmptyBorder(5, 5, 5, 5)
                )
        );

        addButton = new JButton("Add Doctor");
        editButton = new JButton("Edit Selected");
        deleteButton = new JButton("Delete Selected");

        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        styleButton(addButton, GREEN);
        styleButton(editButton, BLUE);
        styleButton(deleteButton, RED);
        styleButton(refreshButton, NAVY);
        styleButton(closeButton, new Color(100, 110, 125));

        // Only Admin can modify doctors.

        addButton.setEnabled(canManageDoctors);
        editButton.setEnabled(canManageDoctors);
        deleteButton.setEnabled(canManageDoctors);

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // BUTTON ACTIONS

        addButton.addActionListener(e -> showDoctorDialog(null));

        editButton.addActionListener(e -> editSelectedDoctor());

        deleteButton.addActionListener(e -> deleteSelectedDoctor());

        refreshButton.addActionListener(e -> loadDoctors());

        searchButton.addActionListener(e -> searchDoctors());

        searchField.addActionListener(e -> searchDoctors());

        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadDoctors();
        });

        closeButton.addActionListener(e -> dispose());

        setContentPane(mainPanel);
    }

    // BUTTON STYLING

    private void styleButton(JButton button, Color backgroundColor) {

        button.setBackground(backgroundColor);
        button.setForeground(WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(135, 38));
    }

    // PERMISSION CHECK

    private boolean checkManagementPermission() {

        if (!canManageDoctors) {

            JOptionPane.showMessageDialog(
                    this,
                    "Only administrators can modify doctor records.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;
        }

        return true;
    }

    // LOAD DOCTORS

    private void loadDoctors() {

        List<Doctor> doctors = doctorDAO.getAllDoctors();

        displayDoctors(doctors);
    }

    // DISPLAY DOCTORS

    private void displayDoctors(List<Doctor> doctors) {

        tableModel.setRowCount(0);

        for (Doctor doctor : doctors) {

            Object[] row = {
                doctor.getDoctorsId(),
                doctor.getFirstName(),
                doctor.getLastName(),
                doctor.getSpecialization(),
                doctor.getPhone(),
                doctor.getEmail(),
                doctor.getDepertmentId() == null
                        ? ""
                        : doctor.getDepertmentId()
            };

            tableModel.addRow(row);
        }
    }

    // SEARCH DOCTORS

    private void searchDoctors() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadDoctors();
            return;
        }

        List<Doctor> doctors = doctorDAO.searchDoctors(keyword);

        displayDoctors(doctors);
    }

    // ADD OR EDIT DOCTOR

    private void showDoctorDialog(Doctor existingDoctor) {

        if (!checkManagementPermission()) {
            return;
        }

        boolean editing = existingDoctor != null;

        JTextField firstNameField = new JTextField(20);
        JTextField lastNameField = new JTextField(20);
        JTextField specializationField = new JTextField(20);
        JTextField phoneField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JTextField departmentField = new JTextField(20);

        if (editing) {

            firstNameField.setText(existingDoctor.getFirstName());
            lastNameField.setText(existingDoctor.getLastName());

            specializationField.setText(
                    existingDoctor.getSpecialization() == null
                            ? ""
                            : existingDoctor.getSpecialization()
            );

            phoneField.setText(
                    existingDoctor.getPhone() == null
                            ? ""
                            : existingDoctor.getPhone()
            );

            emailField.setText(
                    existingDoctor.getEmail() == null
                            ? ""
                            : existingDoctor.getEmail()
            );

            if (existingDoctor.getDepertmentId() != null) {

                departmentField.setText(
                        String.valueOf(existingDoctor.getDepertmentId())
                );
            }
        }

        JPanel formPanel = new JPanel(
                new GridLayout(6, 2, 8, 8)
        );

        formPanel.setBackground(LIGHT_BACKGROUND);
        formPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        formPanel.add(new JLabel("First Name:"));
        formPanel.add(firstNameField);

        formPanel.add(new JLabel("Last Name:"));
        formPanel.add(lastNameField);

        formPanel.add(new JLabel("Specialization:"));
        formPanel.add(specializationField);

        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);

        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        formPanel.add(new JLabel("Department ID (optional):"));
        formPanel.add(departmentField);

        int result = JOptionPane.showConfirmDialog(
                this,
                formPanel,
                editing ? "Edit Doctor" : "Register Doctor",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String specialization = specializationField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String departmentText = departmentField.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "First name and last name are required."
            );

            return;
        }

        Integer departmentId = null;

        if (!departmentText.isEmpty()) {

            try {

                departmentId = Integer.parseInt(departmentText);

                if (departmentId <= 0) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Department ID must be a positive whole number."
                );

                return;
            }
        }

        Doctor doctor = new Doctor(
                firstName,
                lastName,
                specialization.isEmpty() ? null : specialization,
                phone.isEmpty() ? null : phone,
                email.isEmpty() ? null : email,
                departmentId
        );

        boolean success;

        if (editing) {

            doctor.setDoctorsId(existingDoctor.getDoctorsId());

            success = doctorDAO.updateDoctor(doctor);

        } else {

            success = doctorDAO.addDoctor(doctor);
        }

        if (success) {

            JOptionPane.showMessageDialog(
                    this,
                    editing
                            ? "Doctor updated successfully!"
                            : "Doctor registered successfully!"
            );

            searchField.setText("");
            loadDoctors();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Operation failed. Check the database error in NetBeans Output."
            );
        }
    }

    // EDIT SELECTED DOCTOR

    private void editSelectedDoctor() {

        if (!checkManagementPermission()) {
            return;
        }

        int selectedRow = doctorTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a doctor to edit."
            );

            return;
        }

        int doctorId = Integer.parseInt(
                tableModel.getValueAt(selectedRow, 0).toString()
        );

        Doctor selectedDoctor = null;

        for (Doctor doctor : doctorDAO.getAllDoctors()) {

            if (doctor.getDoctorsId() == doctorId) {

                selectedDoctor = doctor;
                break;
            }
        }

        if (selectedDoctor != null) {
            showDoctorDialog(selectedDoctor);
        }
    }

    // DELETE SELECTED DOCTOR

    private void deleteSelectedDoctor() {

        if (!checkManagementPermission()) {
            return;
        }

        int selectedRow = doctorTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a doctor to delete."
            );

            return;
        }

        int doctorId = Integer.parseInt(
                tableModel.getValueAt(selectedRow, 0).toString()
        );

        String doctorName =
                tableModel.getValueAt(selectedRow, 1) + " "
                + tableModel.getValueAt(selectedRow, 2);

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete " + doctorName + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {

            boolean success = doctorDAO.deleteDoctor(doctorId);

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Doctor deleted successfully!"
                );

                loadDoctors();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to delete doctor. Check whether another record depends on this doctor."
                );
            }
        }
    }

    // RUN DOCTOR MANAGEMENT

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new DoctorView("Admin").setVisible(true);
        });
    }
}