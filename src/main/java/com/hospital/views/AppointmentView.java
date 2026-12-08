
package com.hospital.views;

import com.hospital.dao.AppointmentDAO;
import com.hospital.models.Appointment;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import java.awt.*;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

public class AppointmentView extends JFrame {

    private final Color DARK_BLUE = new Color(23, 54, 93);
    private final Color LIGHT_BACKGROUND = new Color(241, 245, 249);
    private final Color WHITE = Color.WHITE;
    private final Color GREEN = new Color(22, 163, 74);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color RED = new Color(220, 53, 69);
    private final Color ORANGE = new Color(234, 142, 36);
    private final Color TEXT_COLOR = new Color(51, 65, 85);

    private final AppointmentDAO appointmentDAO;
    private final String role;
    private final boolean canManageAppointments;
    private final boolean canDeleteAppointments;

    private JTextField patientIdField;
    private JTextField doctorsIdField;
    private JTextField dateField;
    private JTextField reasonField;
    private JTextField searchField;

    private JComboBox<String> statusCombo;

    private JTable appointmentTable;
    private DefaultTableModel tableModel;

    private JLabel totalLabel;
    private JLabel scheduledLabel;
    private JLabel completedLabel;
    private JLabel cancelledLabel;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;

    private int selectedAppointmentId = -1;

    public AppointmentView(String role) {

    this.role = role == null ? "" : role.trim();

    // FIX: Initialize the DAO before any possible early return.
    this.appointmentDAO = new AppointmentDAO();

    // Pass authenticated user's role to AppointmentDAO
    appointmentDAO.setRole(this.role);

    this.canManageAppointments =
            this.role.equalsIgnoreCase("Admin")
            || this.role.equalsIgnoreCase("Receptionist");

    this.canDeleteAppointments =
            this.role.equalsIgnoreCase("Admin");

    if (!this.role.equalsIgnoreCase("Admin")
            && !this.role.equalsIgnoreCase("Receptionist")
            && !this.role.equalsIgnoreCase("Doctor")) {

        JOptionPane.showMessageDialog(
                null,
                "You do not have permission to access Appointments.",
                "Access Denied",
                JOptionPane.WARNING_MESSAGE
        );

        dispose();
        return;
    }

    setTitle("Hospital Management System - Appointments");
    setSize(1250, 780);
    setMinimumSize(new Dimension(950, 650));
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

    getContentPane().setBackground(LIGHT_BACKGROUND);
    setLayout(new BorderLayout());

    add(createHeader(), BorderLayout.NORTH);
    add(createMainContent(), BorderLayout.CENTER);

    loadAppointments();
}

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(DARK_BLUE);
        header.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("Appointment Management");

        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(WHITE);

        JLabel subtitle = new JLabel(
                "Manage patient appointments and schedules"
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

    private JPanel createStatisticsPanel() {

        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 0));

        panel.setBackground(LIGHT_BACKGROUND);

        totalLabel = new JLabel("0");
        scheduledLabel = new JLabel("0");
        completedLabel = new JLabel("0");
        cancelledLabel = new JLabel("0");

        panel.add(createStatCard(
                "Total Appointments", totalLabel, DARK_BLUE));

        panel.add(createStatCard(
                "Scheduled", scheduledLabel, GREEN));

        panel.add(createStatCard(
                "Completed", completedLabel, BLUE));

        panel.add(createStatCard(
                "Cancelled", cancelledLabel, RED));

        return panel;
    }

    private JPanel createStatCard(
            String heading, JLabel value, Color color) {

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

    private JPanel createFormPanel() {

        JPanel panel = new JPanel();

        panel.setPreferredSize(new Dimension(300, 0));
        panel.setBackground(WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        panel.setLayout(new BoxLayout(
                panel, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Appointment Details");

        heading.setFont(new Font("Segoe UI", Font.BOLD, 19));
        heading.setForeground(DARK_BLUE);

        patientIdField = new JTextField();
        doctorsIdField = new JTextField();
        dateField = new JTextField();
        reasonField = new JTextField();

        statusCombo = new JComboBox<>(new String[]{
            "Scheduled",
            "Completed",
            "Cancelled"
        });

        styleCombo(statusCombo);

        panel.add(heading);
        panel.add(Box.createVerticalStrut(20));

        addFormField(panel, "Patient ID", patientIdField);
        addFormField(panel, "Doctor ID", doctorsIdField);

        addFormField(
                panel,
                "Appointment Date & Time",
                dateField
        );

        JLabel dateHint = new JLabel(
                "Format: yyyy-MM-dd HH:mm:ss"
        );

        dateHint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        dateHint.setForeground(Color.GRAY);

        panel.add(dateHint);
        panel.add(Box.createVerticalStrut(12));

        addFormField(panel, "Reason", reasonField);
        addFormField(panel, "Appointment Status", statusCombo);

        if (!canManageAppointments) {
            setFormReadOnly();
        }

        return panel;
    }

    private void setFormReadOnly() {

        patientIdField.setEditable(false);
        doctorsIdField.setEditable(false);
        dateField.setEditable(false);
        reasonField.setEditable(false);

        statusCombo.setEnabled(false);
    }

    private void addFormField(
            JPanel panel, String label, JComponent field) {

        JLabel heading = new JLabel(label);

        heading.setFont(new Font("Segoe UI", Font.BOLD, 12));
        heading.setForeground(TEXT_COLOR);

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36));

        if (field instanceof JTextField) {

            field.setFont(
                    new Font("Segoe UI", Font.PLAIN, 13));

            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                            new Color(203, 213, 225)),
                    new EmptyBorder(5, 8, 5, 8)
            ));
        }

        panel.add(heading);
        panel.add(Box.createVerticalStrut(6));
        panel.add(field);
        panel.add(Box.createVerticalStrut(14));
    }

    private void styleCombo(JComboBox<String> combo) {

        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setBackground(WHITE);
        combo.setForeground(TEXT_COLOR);
    }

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

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));

        panel.setBackground(WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel top = new JPanel(new BorderLayout(10, 10));

        top.setBackground(WHITE);

        JLabel heading = new JLabel("Appointment Records");

        heading.setFont(new Font("Segoe UI", Font.BOLD, 19));
        heading.setForeground(DARK_BLUE);

        searchField = new JTextField();

        searchField.setPreferredSize(
                new Dimension(200, 35));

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
            "Appointment ID",
            "Patient ID",
            "Doctor ID",
            "Date & Time",
            "Reason",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        appointmentTable = new JTable(tableModel);

        appointmentTable.setRowHeight(32);
        appointmentTable.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));

        appointmentTable.setSelectionBackground(
                new Color(219, 234, 254));

        appointmentTable.setSelectionForeground(DARK_BLUE);
        appointmentTable.setGridColor(
                new Color(226, 232, 240));

        appointmentTable.setShowVerticalLines(false);

        JTableHeader tableHeader =
                appointmentTable.getTableHeader();

        tableHeader.setBackground(DARK_BLUE);
        tableHeader.setForeground(WHITE);

        tableHeader.setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        tableHeader.setPreferredSize(
                new Dimension(0, 38));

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
                                table, value, isSelected,
                                hasFocus, row, column);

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

        for (int i = 0;
                i < appointmentTable.getColumnCount(); i++) {

            appointmentTable.getColumnModel()
                    .getColumn(i).setCellRenderer(renderer);
        }

        appointmentTable.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {
                        selectAppointment();
                    }
                });

        JScrollPane scrollPane =
                new JScrollPane(appointmentTable);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)));

        addButton = createButton("Add Appointment", GREEN);
        updateButton = createButton("Update", BLUE);
        deleteButton = createButton("Delete", RED);

        JButton clearButton = createButton("Clear Form", ORANGE);
        JButton refreshButton = createButton("Refresh", DARK_BLUE);

        addButton.setPreferredSize(new Dimension(135, 40));
        updateButton.setPreferredSize(new Dimension(100, 40));
        deleteButton.setPreferredSize(new Dimension(100, 40));
        clearButton.setPreferredSize(new Dimension(110, 40));
        refreshButton.setPreferredSize(new Dimension(100, 40));

        addButton.setEnabled(canManageAppointments);
        updateButton.setEnabled(canManageAppointments);
        deleteButton.setEnabled(canDeleteAppointments);

        addButton.addActionListener(e -> addAppointment());

        updateButton.addActionListener(e -> updateAppointment());

        deleteButton.addActionListener(e -> deleteAppointment());

        clearButton.addActionListener(e -> clearForm());

        refreshButton.addActionListener(e -> loadAppointments());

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
                searchAppointments();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                searchAppointments();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                searchAppointments();
            }
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private boolean checkManagementPermission() {

        if (!canManageAppointments) {

            showError(
                    "Only Admin and Receptionist users can manage appointments."
            );

            return false;
        }

        return true;
    }

    private void addAppointment() {

        if (!checkManagementPermission()) {
            return;
        }

        try {

            Appointment appointment = getFormAppointment();

            boolean success =
                    appointmentDAO.addAppointment(appointment);

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Appointment added successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                clearForm();
                loadAppointments();

            } else {

                showError(
                        "No appointment was saved. Please try again.");
            }

        } catch (Exception ex) {

            ex.printStackTrace();

            showError(
                    "Appointment registration failed:\n"
                    + ex.getClass().getSimpleName()
                    + ": " + ex.getMessage()
            );
        }
    }

    private void updateAppointment() {

        if (!checkManagementPermission()) {
            return;
        }

        if (selectedAppointmentId == -1) {

            showError(
                    "Please select an appointment from the table.");

            return;
        }

        try {

            Appointment appointment = getFormAppointment();

            appointment.setAppointmentId(
                    selectedAppointmentId);

            if (appointmentDAO.updateAppointment(appointment)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Appointment updated successfully!"
                );

                clearForm();
                loadAppointments();

            } else {

                showError("Appointment was not updated.");
            }

        } catch (Exception ex) {

            ex.printStackTrace();

            showError(
                    "Could not update appointment:\n"
                    + ex.getMessage());
        }
    }

    private void deleteAppointment() {

        if (!canDeleteAppointments) {
    showError("Only Admin users can delete appointments.");
    return;
}

        if (selectedAppointmentId == -1) {

            showError(
                    "Please select an appointment to delete.");

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this appointment?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            try {

                if (appointmentDAO.deleteAppointment(
                        selectedAppointmentId)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Appointment deleted successfully!"
                    );

                    clearForm();
                    loadAppointments();

                } else {

                    showError("Appointment was not deleted.");
                }

            } catch (SQLException ex) {

                ex.printStackTrace();

                showError(
                        "Could not delete appointment:\n"
                        + ex.getMessage());
            }
        }
    }

    private Appointment getFormAppointment() {

        int patientId;
        int doctorsId;

        try {

            patientId = Integer.parseInt(
                    patientIdField.getText().trim());

            doctorsId = Integer.parseInt(
                    doctorsIdField.getText().trim());

        } catch (NumberFormatException ex) {

            throw new IllegalArgumentException(
                    "Please enter valid numeric Patient and Doctor IDs.");
        }

        if (patientId <= 0 || doctorsId <= 0) {

            throw new IllegalArgumentException(
                    "Patient ID and Doctor ID must be positive numbers.");
        }

        Timestamp appointmentDate;

        try {

            appointmentDate = Timestamp.valueOf(
                    dateField.getText().trim());

        } catch (IllegalArgumentException ex) {

            throw new IllegalArgumentException(
                    "Invalid date or time. Use yyyy-MM-dd HH:mm:ss");
        }

        String reason = reasonField.getText().trim();

        if (reason.isEmpty()) {
            throw new IllegalArgumentException(
                    "Appointment reason is required.");
        }

        String status =
                statusCombo.getSelectedItem().toString();

        return new Appointment(
                patientId,
                doctorsId,
                appointmentDate,
                reason,
                status
        );
    }

    private void loadAppointments() {

        try {

            List<Appointment> appointments =
                    appointmentDAO.getAllAppointments();

            displayAppointments(appointments);

        } catch (SQLException ex) {

            ex.printStackTrace();

            showError(
                    "Error retrieving appointments:\n"
                    + ex.getMessage());
        }
    }

    private void searchAppointments() {

        try {

            String keyword = searchField.getText().trim();

            List<Appointment> appointments =
                    appointmentDAO.searchAppointments(keyword);

            displayAppointments(appointments);

        } catch (SQLException ex) {

            ex.printStackTrace();

            System.err.println(
                    "Appointment search failed: " + ex.getMessage());
        }
    }

    private void displayAppointments(
            List<Appointment> appointments) {

        tableModel.setRowCount(0);

        int scheduled = 0;
        int completed = 0;
        int cancelled = 0;

        for (Appointment appointment : appointments) {

            tableModel.addRow(new Object[]{

                appointment.getAppointmentId(),
                appointment.getPatientId(),
                appointment.getDoctorsId(),
                appointment.getAppointmentDate(),
                appointment.getReason(),
                appointment.getStatus()

            });

            String status = appointment.getStatus();

            if (status != null) {

                switch (status.toLowerCase()) {

                    case "scheduled":
                        scheduled++;
                        break;

                    case "completed":
                        completed++;
                        break;

                    case "cancelled":
                        cancelled++;
                        break;
                }
            }
        }

        totalLabel.setText(
                String.valueOf(appointments.size()));

        scheduledLabel.setText(
                String.valueOf(scheduled));

        completedLabel.setText(
                String.valueOf(completed));

        cancelledLabel.setText(
                String.valueOf(cancelled));
    }

    private void selectAppointment() {

        int row = appointmentTable.getSelectedRow();

        if (row >= 0) {

            selectedAppointmentId =
                    Integer.parseInt(
                            tableModel.getValueAt(row, 0).toString());

            patientIdField.setText(
                    tableModel.getValueAt(row, 1).toString());

            doctorsIdField.setText(
                    tableModel.getValueAt(row, 2).toString());

            dateField.setText(
                    tableModel.getValueAt(row, 3).toString());

            Object reason =
                    tableModel.getValueAt(row, 4);

            reasonField.setText(
                    reason == null ? "" : reason.toString());

            statusCombo.setSelectedItem(
                    tableModel.getValueAt(row, 5).toString());
        }
    }

    private void clearForm() {

        patientIdField.setText("");
        doctorsIdField.setText("");
        dateField.setText("");
        reasonField.setText("");

        statusCombo.setSelectedIndex(0);

        selectedAppointmentId = -1;

        appointmentTable.clearSelection();
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Appointment Management Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName());

            } catch (Exception ex) {

                System.err.println(
                        "Could not set system appearance: "
                        + ex.getMessage());
            }

            new AppointmentView("Admin").setVisible(true);
        });
    }
}
