
package com.hospital.views;

import com.hospital.dao.MedicalRecordDAO;
import com.hospital.models.MedicalRecord;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import java.awt.*;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MedicalRecordView extends JFrame {

    private final Color DARK_BLUE = new Color(23, 54, 93);
    private final Color LIGHT_BACKGROUND = new Color(241, 245, 249);
    private final Color WHITE = Color.WHITE;
    private final Color GREEN = new Color(22, 163, 74);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color RED = new Color(220, 53, 69);
    private final Color ORANGE = new Color(234, 142, 36);
    private final Color TEXT_COLOR = new Color(51, 65, 85);

    private final MedicalRecordDAO medicalRecordDAO;
    private final String role;
    private final boolean canManageRecords;
    private final boolean canDeleteRecords;

    private JTextField patientIdField;
    private JTextField doctorsIdField;
    private JTextField appointmentIdField;

    private JTextArea diagnosisArea;
    private JTextArea treatmentArea;
    private JTextArea notesArea;

    private JTextField searchField;

    private JTable recordTable;
    private DefaultTableModel tableModel;

    private JLabel totalLabel;
    private JLabel patientsLabel;
    private JLabel appointmentsLabel;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;

    private int selectedRecordId = -1;

    // ==========================================
// CONSTRUCTOR
// ==========================================

public MedicalRecordView(String role) {

    this.role = role == null ? "" : role.trim();

    // Initialize DAO before checking permissions.
    this.medicalRecordDAO = new MedicalRecordDAO();

    // Pass authenticated user's role to MedicalRecordDAO
    medicalRecordDAO.setRole(this.role);

    boolean isAdmin =
            this.role.equalsIgnoreCase("Admin");

    boolean isDoctor =
            this.role.equalsIgnoreCase("Doctor");

    this.canManageRecords = isAdmin || isDoctor;
    this.canDeleteRecords = isAdmin;

    if (!canManageRecords) {

        JOptionPane.showMessageDialog(
                null,
                "You do not have permission to access Medical Records.",
                "Access Denied",
                JOptionPane.WARNING_MESSAGE
        );

        dispose();
        return;
    }

    setTitle("Hospital Management System - Medical Records");
    setSize(1350, 850);
    setMinimumSize(new Dimension(1000, 700));
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

    getContentPane().setBackground(LIGHT_BACKGROUND);
    setLayout(new BorderLayout());

    add(createHeader(), BorderLayout.NORTH);
    add(createMainContent(), BorderLayout.CENTER);

    loadMedicalRecords();
}

    // ==========================================
    // HEADER
    // ==========================================

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(DARK_BLUE);
        header.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("Medical Records Management");

        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(WHITE);

        JLabel subtitle = new JLabel(
                "Manage patient medical histories, diagnoses and treatments"
        );

        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(210, 220, 235));

        JPanel textPanel = new JPanel();

        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(
                textPanel, BoxLayout.Y_AXIS));

        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);

        return header;
    }

    // ==========================================
    // MAIN CONTENT
    // ==========================================

    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout(15, 15));

        main.setBackground(LIGHT_BACKGROUND);
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        main.add(createStatisticsPanel(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(15, 15));

        content.setBackground(LIGHT_BACKGROUND);

        content.add(createFormPanel(), BorderLayout.WEST);
        content.add(createTablePanel(), BorderLayout.CENTER);

        main.add(content, BorderLayout.CENTER);

        return main;
    }

    // ==========================================
    // STATISTICS
    // ==========================================

    private JPanel createStatisticsPanel() {

        JPanel panel = new JPanel(new GridLayout(1, 3, 15, 0));

        panel.setBackground(LIGHT_BACKGROUND);

        totalLabel = new JLabel("0");
        patientsLabel = new JLabel("0");
        appointmentsLabel = new JLabel("0");

        panel.add(createStatCard(
                "Total Medical Records",
                totalLabel,
                DARK_BLUE
        ));

        panel.add(createStatCard(
                "Unique Patients",
                patientsLabel,
                GREEN
        ));

        panel.add(createStatCard(
                "Linked Appointments",
                appointmentsLabel,
                BLUE
        ));

        return panel;
    }

    private JPanel createStatCard(
            String heading,
            JLabel value,
            Color color) {

        JPanel card = new JPanel(new BorderLayout(5, 8));

        card.setBackground(WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        0, 4, 0, 0, color),
                new EmptyBorder(12, 15, 12, 15)
        ));

        JLabel title = new JLabel(heading);

        title.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        title.setForeground(TEXT_COLOR);

        value.setFont(new Font("Segoe UI", Font.BOLD, 25));
        value.setForeground(color);

        card.add(title, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // ==========================================
    // FORM
    // ==========================================

    private JPanel createFormPanel() {

        JPanel panel = new JPanel();

        panel.setPreferredSize(new Dimension(330, 0));
        panel.setBackground(WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        panel.setLayout(new BoxLayout(
                panel, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Medical Record Details");

        heading.setFont(new Font("Segoe UI", Font.BOLD, 19));
        heading.setForeground(DARK_BLUE);

        patientIdField = new JTextField();
        doctorsIdField = new JTextField();
        appointmentIdField = new JTextField();

        diagnosisArea = createTextArea();
        treatmentArea = createTextArea();
        notesArea = createTextArea();

        panel.add(heading);
        panel.add(Box.createVerticalStrut(20));

        addFormField(panel, "Patient ID", patientIdField);
        addFormField(panel, "Doctor ID", doctorsIdField);

        addFormField(
                panel,
                "Appointment ID (Optional)",
                appointmentIdField
        );

        addTextAreaField(panel, "Diagnosis", diagnosisArea, 3);
        addTextAreaField(panel, "Treatment", treatmentArea, 3);
        addTextAreaField(panel, "Additional Notes", notesArea, 3);

        return panel;
    }

    private JTextArea createTextArea() {

        JTextArea area = new JTextArea();

        area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(6, 8, 6, 8));

        return area;
    }

    private void addFormField(
            JPanel panel,
            String label,
            JComponent field) {

        JLabel heading = new JLabel(label);

        heading.setFont(new Font("Segoe UI", Font.BOLD, 12));
        heading.setForeground(TEXT_COLOR);

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36));

        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(203, 213, 225)),
                new EmptyBorder(5, 8, 5, 8)
        ));

        panel.add(heading);
        panel.add(Box.createVerticalStrut(6));
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
    }

    private void addTextAreaField(
            JPanel panel,
            String label,
            JTextArea area,
            int rows) {

        JLabel heading = new JLabel(label);

        heading.setFont(new Font("Segoe UI", Font.BOLD, 12));
        heading.setForeground(TEXT_COLOR);

        JScrollPane scrollPane = new JScrollPane(area);

        scrollPane.setPreferredSize(
                new Dimension(250, rows * 27));

        scrollPane.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, rows * 27));

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(203, 213, 225)));

        panel.add(heading);
        panel.add(Box.createVerticalStrut(5));
        panel.add(scrollPane);
        panel.add(Box.createVerticalStrut(10));
    }

    // ==========================================
    // BUTTON STYLING
    // ==========================================

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(WHITE);
        button.setBackground(color);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // ==========================================
    // TABLE
    // ==========================================

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));

        panel.setBackground(WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel top = new JPanel(new BorderLayout(10, 10));

        top.setBackground(WHITE);

        JLabel heading = new JLabel("Medical Records");

        heading.setFont(new Font("Segoe UI", Font.BOLD, 19));
        heading.setForeground(DARK_BLUE);

        searchField = new JTextField();

        searchField.setPreferredSize(
                new Dimension(190, 35));

        searchField.setFont(
                new Font("Segoe UI", Font.PLAIN, 13));

        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(203, 213, 225)),
                new EmptyBorder(5, 8, 5, 8)
        ));

        JLabel searchLabel = new JLabel("Search:");

        JPanel searchPanel = new JPanel(
                new BorderLayout(5, 0));

        searchPanel.setBackground(WHITE);

        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        top.add(heading, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        String[] columns = {
            "Record ID",
            "Patient ID",
            "Doctor ID",
            "Appointment ID",
            "Diagnosis",
            "Treatment",
            "Notes",
            "Record Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        recordTable = new JTable(tableModel);

        recordTable.setRowHeight(34);
        recordTable.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));

        recordTable.setSelectionBackground(
                new Color(219, 234, 254));

        recordTable.setSelectionForeground(DARK_BLUE);
        recordTable.setGridColor(
                new Color(226, 232, 240));

        recordTable.setShowVerticalLines(false);
        recordTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JTableHeader tableHeader =
                recordTable.getTableHeader();

        tableHeader.setBackground(DARK_BLUE);
        tableHeader.setForeground(WHITE);

        tableHeader.setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        tableHeader.setPreferredSize(
                new Dimension(0, 38));

        int[] widths = {
            75, 80, 80, 105, 180, 180, 180, 155
        };

        for (int i = 0; i < widths.length; i++) {

            recordTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                Component component =
                        super.getTableCellRendererComponent(
                                table,
                                value,
                                isSelected,
                                hasFocus,
                                row,
                                column
                        );

                if (!isSelected) {

                    if (row % 2 == 0) {
                        component.setBackground(WHITE);
                    } else {
                        component.setBackground(
                                new Color(241, 245, 249));
                    }

                    component.setForeground(TEXT_COLOR);
                }

                setBorder(new EmptyBorder(0, 8, 0, 8));

                return component;
            }
        };

        for (int i = 0; i < recordTable.getColumnCount(); i++) {

            recordTable.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(renderer);
        }

        recordTable.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {
                        selectMedicalRecord();
                    }
                });

        JScrollPane scrollPane =
                new JScrollPane(recordTable);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)));

        addButton = createButton("Add Record", GREEN);
        updateButton = createButton("Update", BLUE);
        deleteButton = createButton("Delete", RED);

        JButton clearButton = createButton("Clear Form", ORANGE);
        JButton refreshButton = createButton("Refresh", DARK_BLUE);

        // Doctors can add and update, but cannot delete.
        addButton.setEnabled(canManageRecords);
        updateButton.setEnabled(canManageRecords);
        deleteButton.setEnabled(canDeleteRecords);

        addButton.addActionListener(e -> addMedicalRecord());
        updateButton.addActionListener(e -> updateMedicalRecord());
        deleteButton.addActionListener(e -> deleteMedicalRecord());

        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> loadMedicalRecords());

        JPanel buttonPanel = new JPanel(
                new GridLayout(1, 5, 8, 0));

        buttonPanel.setBackground(WHITE);
        buttonPanel.setBorder(
                new EmptyBorder(8, 0, 0, 0));

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                searchMedicalRecords();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                searchMedicalRecords();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                searchMedicalRecords();
            }
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ==========================================
    // PERMISSION CHECKS
    // ==========================================

    private boolean checkManagementPermission() {

        if (!canManageRecords) {

            showError(
                    "You do not have permission to manage medical records.");

            return false;
        }

        return true;
    }

    private boolean checkDeletePermission() {

        if (!canDeleteRecords) {

            showError(
                    "Only Admin users can delete medical records.");

            return false;
        }

        return true;
    }

    // ==========================================
    // GET FORM DATA
    // ==========================================

    private MedicalRecord getFormRecord() {

        int patientId;
        int doctorsId;

        try {

            patientId = Integer.parseInt(
                    patientIdField.getText().trim());

            doctorsId = Integer.parseInt(
                    doctorsIdField.getText().trim());

        } catch (NumberFormatException ex) {

            throw new IllegalArgumentException(
                    "Please enter valid Patient ID and Doctor ID.");
        }

        if (patientId <= 0 || doctorsId <= 0) {

            throw new IllegalArgumentException(
                    "Patient ID and Doctor ID must be positive numbers.");
        }

        Integer appointmentId = null;

        String appointmentText =
                appointmentIdField.getText().trim();

        if (!appointmentText.isEmpty()) {

            try {

                appointmentId = Integer.parseInt(
                        appointmentText);

                if (appointmentId <= 0) {
                    throw new IllegalArgumentException(
                            "Appointment ID must be positive.");
                }

            } catch (NumberFormatException ex) {

                throw new IllegalArgumentException(
                        "Please enter a valid Appointment ID.");
            }
        }

        String diagnosis = diagnosisArea.getText().trim();
        String treatment = treatmentArea.getText().trim();
        String notes = notesArea.getText().trim();

        return new MedicalRecord(
                patientId,
                doctorsId,
                appointmentId,
                diagnosis,
                treatment,
                notes
        );
    }

    // ==========================================
    // ADD MEDICAL RECORD
    // ==========================================

    private void addMedicalRecord() {

        if (!checkManagementPermission()) {
            return;
        }

        try {

            MedicalRecord record = getFormRecord();

            boolean saved =
                    medicalRecordDAO.addMedicalRecord(record);

            if (saved) {

                JOptionPane.showMessageDialog(
                        this,
                        "Medical record saved successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                clearForm();
                loadMedicalRecords();

            } else {

                showError(
                        "The database did not save the medical record.");
            }

        } catch (Exception ex) {

            ex.printStackTrace();

            showError(
                    "Medical record registration failed:\n"
                    + ex.getMessage());
        }
    }

    // ==========================================
    // UPDATE MEDICAL RECORD
    // ==========================================

    private void updateMedicalRecord() {

        if (!checkManagementPermission()) {
            return;
        }

        if (selectedRecordId == -1) {

            showError(
                    "Please select a medical record from the table.");

            return;
        }

        try {

            MedicalRecord record = getFormRecord();

            record.setRecordId(selectedRecordId);

            if (medicalRecordDAO.updateMedicalRecord(record)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Medical record updated successfully!"
                );

                clearForm();
                loadMedicalRecords();

            } else {

                showError("Medical record was not updated.");
            }

        } catch (IllegalArgumentException ex) {

            showError(ex.getMessage());

        } catch (SQLException ex) {

            showError(
                    "Medical record update failed:\n"
                    + ex.getMessage());
        }
    }

    // ==========================================
    // DELETE MEDICAL RECORD
    // ==========================================

    private void deleteMedicalRecord() {

        if (!checkDeletePermission()) {
            return;
        }

        if (selectedRecordId == -1) {

            showError(
                    "Please select a medical record to delete.");

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this medical record?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            try {

                if (medicalRecordDAO.deleteMedicalRecord(
                        selectedRecordId)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Medical record deleted successfully!"
                    );

                    clearForm();
                    loadMedicalRecords();

                } else {

                    showError("Medical record was not deleted.");
                }

            } catch (SQLException ex) {

                showError(
                        "Medical record deletion failed:\n"
                        + ex.getMessage());
            }
        }
    }

    // ==========================================
    // LOAD MEDICAL RECORDS
    // ==========================================

    private void loadMedicalRecords() {

        try {

            List<MedicalRecord> records =
                    medicalRecordDAO.getAllMedicalRecords();

            displayMedicalRecords(records);

        } catch (SQLException ex) {

            showError(
                    "Error retrieving medical records:\n"
                    + ex.getMessage());
        }
    }

    // ==========================================
    // SEARCH MEDICAL RECORDS
    // ==========================================

    private void searchMedicalRecords() {

        try {

            String keyword = searchField.getText().trim();

            List<MedicalRecord> records =
                    medicalRecordDAO.searchMedicalRecords(keyword);

            displayMedicalRecords(records);

        } catch (SQLException ex) {

            System.err.println(
                    "Medical record search failed: " + ex.getMessage());
        }
    }

    // ==========================================
    // DISPLAY MEDICAL RECORDS
    // ==========================================

    private void displayMedicalRecords(
            List<MedicalRecord> records) {

        tableModel.setRowCount(0);

        Set<Integer> uniquePatients = new HashSet<>();

        int linkedAppointments = 0;

        for (MedicalRecord record : records) {

            uniquePatients.add(record.getPatientId());

            if (record.getAppointmentId() != null) {
                linkedAppointments++;
            }

            tableModel.addRow(new Object[]{

                record.getRecordId(),
                record.getPatientId(),
                record.getDoctorsId(),

                record.getAppointmentId() == null
                        ? "N/A"
                        : record.getAppointmentId(),

                record.getDiagnosis(),
                record.getTreatment(),
                record.getNotes(),
                record.getRecordDate()

            });
        }

        totalLabel.setText(
                String.valueOf(records.size()));

        patientsLabel.setText(
                String.valueOf(uniquePatients.size()));

        appointmentsLabel.setText(
                String.valueOf(linkedAppointments));
    }

    // ==========================================
    // SELECT MEDICAL RECORD
    // ==========================================

    private void selectMedicalRecord() {

        int row = recordTable.getSelectedRow();

        if (row >= 0) {

            selectedRecordId = Integer.parseInt(
                    tableModel.getValueAt(row, 0).toString());

            patientIdField.setText(
                    tableModel.getValueAt(row, 1).toString());

            doctorsIdField.setText(
                    tableModel.getValueAt(row, 2).toString());

            Object appointmentId =
                    tableModel.getValueAt(row, 3);

            appointmentIdField.setText(
                    appointmentId == null
                            || appointmentId.toString().equals("N/A")
                            ? ""
                            : appointmentId.toString());

            Object diagnosis =
                    tableModel.getValueAt(row, 4);

            diagnosisArea.setText(
                    diagnosis == null ? "" : diagnosis.toString());

            Object treatment =
                    tableModel.getValueAt(row, 5);

            treatmentArea.setText(
                    treatment == null ? "" : treatment.toString());

            Object notes =
                    tableModel.getValueAt(row, 6);

            notesArea.setText(
                    notes == null ? "" : notes.toString());
        }
    }

    // ==========================================
    // CLEAR FORM
    // ==========================================

    private void clearForm() {

        patientIdField.setText("");
        doctorsIdField.setText("");
        appointmentIdField.setText("");

        diagnosisArea.setText("");
        treatmentArea.setText("");
        notesArea.setText("");

        selectedRecordId = -1;

        recordTable.clearSelection();
    }

    // ==========================================
    // ERROR MESSAGE
    // ==========================================

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Medical Records Management Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // ==========================================
    // MAIN METHOD
    // ==========================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName());

            } catch (Exception ex) {
                System.err.println(ex.getMessage());
            }

            new MedicalRecordView("Admin").setVisible(true);
        });
    }
}