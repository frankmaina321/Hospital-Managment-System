
package com.hospital.views;

import com.hospital.dao.UserDAO;
import com.hospital.models.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Arrays;
import java.util.List;

public class UserView extends JFrame {

    private final UserDAO userDAO = new UserDAO();

    private final String role;
    private final int currentUserId;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private JTextField searchField;

    private JTable userTable;
    private DefaultTableModel tableModel;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;

    private int selectedUserId = -1;

    // CONSTRUCTOR
    public UserView(String role, int currentUserId) {

        this.role = role == null ? "" : role.trim();
        this.currentUserId = currentUserId;

        userDAO.setRole(this.role);

        setTitle("Hospital Management System - User Management");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        if (!this.role.equalsIgnoreCase("Admin")) {

            JOptionPane.showMessageDialog(
                    null,
                    "Access denied! Only Admin can access User Management.",
                    "Access Denied",
                    JOptionPane.WARNING_MESSAGE
            );

            dispose();
            return;
        }

        initializeComponents();
        loadUsers();
    }

    // CONVENIENCE CONSTRUCTOR FOR ADMIN TESTING
    public UserView(String role) {
        this(role, -1);
    }

    private void initializeComponents() {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(240, 244, 248));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        // HEADER
        JLabel header = new JLabel(
                "USER MANAGEMENT",
                SwingConstants.CENTER
        );

        header.setFont(new Font("Arial", Font.BOLD, 24));
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setBackground(new Color(20, 40, 75));
        header.setPreferredSize(new Dimension(900, 55));

        mainPanel.add(header, BorderLayout.NORTH);

        // FORM
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
                BorderFactory.createTitledBorder("Add / Edit User Details")
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        usernameField = new JTextField(25);
        passwordField = new JPasswordField(25);

        roleCombo = new JComboBox<>(new String[]{
                "Admin",
                "Receptionist",
                "Doctor",
                "Pharmacist",
                "Accountant"
        });

        addFormRow(formPanel, gbc, 0, "Username:", usernameField);
        addFormRow(formPanel, gbc, 1, "Password:", passwordField);
        addFormRow(formPanel, gbc, 2, "Role:", roleCombo);

        // BUTTONS
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 12)
        );
        buttonPanel.setBackground(Color.WHITE);

        addButton = createButton(
                "Add User", new Color(40, 167, 69)
        );

        updateButton = createButton(
                "Update", new Color(0, 123, 255)
        );

        deleteButton = createButton(
                "Delete", new Color(220, 53, 69)
        );

        JButton clearButton = createButton(
                "Clear", new Color(255, 152, 0)
        );

        JButton refreshButton = createButton(
                "Refresh", new Color(20, 40, 75)
        );

        JButton closeButton = createButton(
                "Close", Color.GRAY
        );

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBackground(new Color(240, 244, 248));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        // SEARCH
        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );
        searchPanel.setBackground(Color.WHITE);

        searchField = new JTextField(25);

        JButton searchButton = createButton(
                "Search", new Color(20, 40, 75)
        );

        searchPanel.add(
                new JLabel("Search Username or Role:")
        );

        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        // TABLE
        tableModel = new DefaultTableModel(
                new String[]{
                        "User ID",
                        "Username",
                        "Role",
                        "Created At"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        userTable = new JTable(tableModel);
        userTable.setRowHeight(25);
        userTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        userTable.getTableHeader().setBackground(
                new Color(20, 40, 75)
        );

        userTable.getTableHeader().setForeground(Color.WHITE);

        userTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane tableScroll = new JScrollPane(userTable);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBackground(new Color(240, 244, 248));
        bottomPanel.add(searchPanel, BorderLayout.NORTH);
        bottomPanel.add(tableScroll, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(240, 244, 248));
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(bottomPanel, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addUser());

        updateButton.addActionListener(e -> updateUser());

        deleteButton.addActionListener(e -> deleteUser());

        clearButton.addActionListener(e -> clearFields());

        refreshButton.addActionListener(e -> loadUsers());

        closeButton.addActionListener(e -> dispose());

        searchButton.addActionListener(e -> searchUsers());

        searchField.addActionListener(e -> searchUsers());

        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectUser();
            }
        });
    }

    // FORM ROW
    private void addFormRow(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            JComponent field
    ) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;

        panel.add(new JLabel(label), gbc);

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
        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // CHECK ADMIN PERMISSION
    private boolean checkAdminPermission() {

        if (!role.equalsIgnoreCase("Admin")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Access denied! Admin permission required.",
                    "Permission Denied",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        return true;
    }

    // ADD USER
    private void addUser() {

        if (!checkAdminPermission()) {
            return;
        }

        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        String selectedRole =
                (String) roleCombo.getSelectedItem();

        if (username.isEmpty() || password.length == 0) {

            Arrays.fill(password, '\0');

            JOptionPane.showMessageDialog(
                    this,
                    "Enter username and password."
            );

            return;
        }

        if (username.length() > 50 || password.length < 8) {

            Arrays.fill(password, '\0');

            JOptionPane.showMessageDialog(
                    this,
                    "Username must be at most 50 characters "
                    + "and password must contain at least 8 characters."
            );

            return;
        }

        User user = new User(username, "", selectedRole);

        if (userDAO.addUser(user, password)) {

            JOptionPane.showMessageDialog(
                    this,
                    "User added successfully!"
            );

            clearFields();
            loadUsers();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not add user. Check whether the username already exists."
            );
        }
    }

    // UPDATE USER
    private void updateUser() {

        if (!checkAdminPermission()) {
            return;
        }

        if (selectedUserId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a user first."
            );

            return;
        }

        String username = usernameField.getText().trim();
        char[] newPassword = passwordField.getPassword();

        if (username.isEmpty() || username.length() > 50) {

            Arrays.fill(newPassword, '\0');

            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid username."
            );

            return;
        }

        if (newPassword.length > 0 && newPassword.length < 8) {

            Arrays.fill(newPassword, '\0');

            JOptionPane.showMessageDialog(
                    this,
                    "New password must contain at least 8 characters."
            );

            return;
        }

        User user = new User();

        user.setUserId(selectedUserId);
        user.setUsername(username);
        user.setRole((String) roleCombo.getSelectedItem());

        boolean success = userDAO.updateUser(user);

        if (success && newPassword.length > 0) {

            success = userDAO.updatePassword(
                    selectedUserId,
                    newPassword
            );

        } else {

            Arrays.fill(newPassword, '\0');
        }

        if (success) {

            JOptionPane.showMessageDialog(
                    this,
                    "User updated successfully!"
            );

            clearFields();
            loadUsers();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "User update failed."
            );
        }
    }

    // DELETE USER
    private void deleteUser() {

        if (!checkAdminPermission()) {
            return;
        }

        if (selectedUserId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a user first."
            );

            return;
        }

        if (selectedUserId == currentUserId) {

            JOptionPane.showMessageDialog(
                    this,
                    "You cannot delete the account currently in use.",
                    "Operation Not Allowed",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this user?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (userDAO.deleteUser(selectedUserId)) {

                JOptionPane.showMessageDialog(
                        this,
                        "User deleted successfully!"
                );

                clearFields();
                loadUsers();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not delete user."
                );
            }
        }
    }

    // LOAD USERS
    private void loadUsers() {

        if (!checkAdminPermission()) {
            return;
        }

        displayUsers(userDAO.getAllUsers());
    }

    // SEARCH USERS
    private void searchUsers() {

        if (!checkAdminPermission()) {
            return;
        }

        displayUsers(
                userDAO.searchUsers(
                        searchField.getText().trim()
                )
        );
    }

    // DISPLAY USERS
    private void displayUsers(List<User> users) {

        tableModel.setRowCount(0);

        for (User user : users) {

            tableModel.addRow(new Object[]{
                    user.getUserId(),
                    user.getUsername(),
                    user.getRole(),
                    user.getCreatedAt()
            });
        }
    }

    // SELECT USER
    private void selectUser() {

        int row = userTable.getSelectedRow();

        if (row >= 0) {

            selectedUserId = Integer.parseInt(
                    tableModel.getValueAt(row, 0).toString()
            );

            usernameField.setText(
                    tableModel.getValueAt(row, 1).toString()
            );

            roleCombo.setSelectedItem(
                    tableModel.getValueAt(row, 2).toString()
            );

            // Never display or prefill an existing password.
            passwordField.setText("");
        }
    }

    // CLEAR FIELDS
    private void clearFields() {

        selectedUserId = -1;

        usernameField.setText("");
        passwordField.setText("");

        roleCombo.setSelectedIndex(0);

        userTable.clearSelection();
    }

    // MAIN METHOD FOR TESTING
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new UserView("Admin").setVisible(true);
        });
    }
}