
package com.hospital.views;

import com.hospital.dao.DepertmentDAO;
import com.hospital.models.Depertment;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class DepertmentView extends JFrame {

    private JTable depertmentTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;

    private final DepertmentDAO depertmentDAO = new DepertmentDAO();

    private final String role;
    private final boolean canManageDepartments;

    private final Color NAVY = new Color(25, 42, 86);
    private final Color DARK_NAVY = new Color(17, 29, 61);
    private final Color LIGHT_BACKGROUND = new Color(242, 245, 250);
    private final Color GREEN = new Color(39, 150, 91);
    private final Color BLUE = new Color(40, 116, 190);
    private final Color RED = new Color(190, 55, 55);
    private final Color GREY = new Color(105, 115, 130);

    public DepertmentView(String role) {

    this.role = role == null ? "" : role.trim();

    // Pass authenticated user's role to DepertmentDAO
    depertmentDAO.setRole(this.role);

    this.canManageDepartments =
            this.role.equalsIgnoreCase("Admin");

        if (role == null ||
                (!role.equalsIgnoreCase("Admin")
                && !role.equalsIgnoreCase("Receptionist"))) {

            JOptionPane.showMessageDialog(
                    null,
                    "You do not have permission to access Departments.",
                    "Access Denied",
                    JOptionPane.WARNING_MESSAGE
            );

            dispose();
            return;
        }

        setTitle("Hospital Management System - Departments");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createInterface();
        loadDepertments();
    }

    private void styleButton(JButton button, Color background) {

        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
    }

    private void createInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(LIGHT_BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15
        ));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DARK_NAVY);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(
                20, 15, 20, 15
        ));

        JLabel heading = new JLabel(
                "DEPARTMENTS MANAGEMENT",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(Color.WHITE);

        headerPanel.add(heading, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center panel
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(LIGHT_BACKGROUND);

        // Search panel
        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER)
        );

        searchPanel.setBackground(LIGHT_BACKGROUND);

        JLabel searchLabel = new JLabel("Search Department:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 13));
        searchLabel.setForeground(NAVY);

        searchField = new JTextField(25);
        searchField.setFont(new Font("Arial", Font.PLAIN, 13));

        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear Search");

        styleButton(searchButton, BLUE);
        styleButton(clearButton, GREY);

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);

        centerPanel.add(searchPanel, BorderLayout.NORTH);

        // Department table
        String[] columns = {
            "Department ID",
            "Department Name",
            "Description"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        depertmentTable = new JTable(tableModel);

        depertmentTable.setRowHeight(28);
        depertmentTable.setFont(new Font("Arial", Font.PLAIN, 13));

        depertmentTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        depertmentTable.setBackground(Color.WHITE);
        depertmentTable.setForeground(Color.BLACK);
        depertmentTable.setSelectionBackground(
                new Color(210, 225, 245)
        );
        depertmentTable.setSelectionForeground(Color.BLACK);
        depertmentTable.setGridColor(new Color(215, 220, 230));

        JTableHeader tableHeader = depertmentTable.getTableHeader();

        tableHeader.setBackground(NAVY);
        tableHeader.setForeground(Color.WHITE);
        tableHeader.setFont(new Font("Arial", Font.BOLD, 13));
        tableHeader.setPreferredSize(new Dimension(100, 32));

        JScrollPane scrollPane = new JScrollPane(depertmentTable);
        scrollPane.getViewport().setBackground(Color.WHITE);

        centerPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Bottom buttons
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 10)
        );

        buttonPanel.setBackground(LIGHT_BACKGROUND);

        addButton = new JButton("Add Department");
        editButton = new JButton("Edit Selected");
        deleteButton = new JButton("Delete Selected");

        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        styleButton(addButton, GREEN);
        styleButton(editButton, BLUE);
        styleButton(deleteButton, RED);
        styleButton(refreshButton, NAVY);
        styleButton(closeButton, GREY);

        // Only Admin can manage departments
        addButton.setEnabled(canManageDepartments);
        editButton.setEnabled(canManageDepartments);
        deleteButton.setEnabled(canManageDepartments);

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Button actions
        addButton.addActionListener(e -> addDepertment());

        editButton.addActionListener(e -> editDepertment());

        deleteButton.addActionListener(e -> deleteDepertment());

        searchButton.addActionListener(e -> searchDepertments());

        searchField.addActionListener(e -> searchDepertments());

        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadDepertments();
        });

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadDepertments();
        });

        closeButton.addActionListener(e -> dispose());

        add(mainPanel);
    }

    private boolean checkManagementPermission() {

        if (!canManageDepartments) {

            JOptionPane.showMessageDialog(
                    this,
                    "Only Admin users can add, edit or delete departments.",
                    "Permission Denied",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        return true;
    }

    // Display all departments
    private void loadDepertments() {

        tableModel.setRowCount(0);

        List<Depertment> depertments =
                depertmentDAO.getAllDepertments();

        for (Depertment depertment : depertments) {

            tableModel.addRow(new Object[]{
                depertment.getDepertmentId(),
                depertment.getDepertmentName(),
                depertment.getDescription()
            });
        }
    }

    // Add department
    private void addDepertment() {

        if (!checkManagementPermission()) {
            return;
        }

        JTextField nameField = new JTextField(20);
        JTextArea descriptionArea = new JTextArea(4, 20);

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.setBackground(LIGHT_BACKGROUND);

        panel.add(new JLabel("Department Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(descriptionArea));

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Add New Department",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {

            String name = nameField.getText().trim();
            String description = descriptionArea.getText().trim();

            if (name.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Department name is required!"
                );

                return;
            }

            if (name.length() > 100 || description.length() > 255) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please check the maximum field lengths."
                );

                return;
            }

            Depertment depertment =
                    new Depertment(name, description);

            if (depertmentDAO.addDepertment(depertment)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Department added successfully!"
                );

                loadDepertments();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Failed to add department. Check the error output."
                );
            }
        }
    }

    // Edit selected department
    private void editDepertment() {

        if (!checkManagementPermission()) {
            return;
        }

        int selectedRow = depertmentTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a department to edit."
            );

            return;
        }

        int depertmentId = Integer.parseInt(
                tableModel.getValueAt(selectedRow, 0).toString()
        );

        String currentName =
                tableModel.getValueAt(selectedRow, 1).toString();

        Object descriptionValue =
                tableModel.getValueAt(selectedRow, 2);

        String currentDescription = descriptionValue == null
                ? "" : descriptionValue.toString();

        JTextField nameField = new JTextField(currentName, 20);

        JTextArea descriptionArea =
                new JTextArea(currentDescription, 4, 20);

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.setBackground(LIGHT_BACKGROUND);

        panel.add(new JLabel("Department Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(descriptionArea));

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Edit Department",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {

            String name = nameField.getText().trim();
            String description = descriptionArea.getText().trim();

            if (name.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Department name is required!"
                );

                return;
            }

            if (name.length() > 100 || description.length() > 255) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please check the maximum field lengths."
                );

                return;
            }

            Depertment depertment = new Depertment(
                    depertmentId,
                    name,
                    description
            );

            if (depertmentDAO.updateDepertment(depertment)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Department updated successfully!"
                );

                loadDepertments();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Department update failed."
                );
            }
        }
    }

    // Delete selected department
    private void deleteDepertment() {

        if (!checkManagementPermission()) {
            return;
        }

        int selectedRow = depertmentTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a department to delete."
            );

            return;
        }

        int depertmentId = Integer.parseInt(
                tableModel.getValueAt(selectedRow, 0).toString()
        );

        String depertmentName =
                tableModel.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete "
                        + depertmentName + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (depertmentDAO.deleteDepertment(depertmentId)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Department deleted successfully!"
                );

                loadDepertments();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Department deletion failed. "
                        + "It may be linked to existing doctors or other records."
                );
            }
        }
    }

    // Search departments
    private void searchDepertments() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadDepertments();
            return;
        }

        tableModel.setRowCount(0);

        List<Depertment> depertments =
                depertmentDAO.searchDepertments(keyword);

        for (Depertment depertment : depertments) {

            tableModel.addRow(new Object[]{
                depertment.getDepertmentId(),
                depertment.getDepertmentName(),
                depertment.getDescription()
            });
        }
    }

    // Run this class independently
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new DepertmentView("Admin").setVisible(true);
        });
    }
}