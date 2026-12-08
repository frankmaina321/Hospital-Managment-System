
package com.hospital.views;

import com.hospital.dao.UserDAO;
import com.hospital.models.User;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class LoginView extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    private final UserDAO userDAO = new UserDAO();

    public LoginView() {

        setTitle("Hospital Management System - Login");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        initializeComponents();
    }

    private void initializeComponents() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 244, 248));

        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(20, 40, 75));
        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 15, 25, 15)
        );

        JLabel title = new JLabel(
                "HOSPITAL MANAGEMENT SYSTEM",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 21));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "User Login Portal",
                SwingConstants.CENTER
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.WHITE);

        headerPanel.add(title, BorderLayout.CENTER);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // LOGIN FORM
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 35, 25, 35)
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;

        formPanel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        formPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;

        formPanel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        formPanel.add(passwordField, gbc);

        // BUTTONS
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10)
        );

        buttonPanel.setBackground(Color.WHITE);

        JButton loginButton = createButton(
                "Login", new Color(40, 167, 69)
        );

        JButton clearButton = createButton(
                "Clear", new Color(255, 152, 0)
        );

        buttonPanel.add(loginButton);
        buttonPanel.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 1;

        formPanel.add(buttonPanel, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // FOOTER
        JLabel footer = new JLabel(
                "Hospital Management System | 2026",
                SwingConstants.CENTER
        );

        footer.setOpaque(true);
        footer.setBackground(new Color(20, 40, 75));
        footer.setForeground(Color.WHITE);
        footer.setBorder(
                BorderFactory.createEmptyBorder(12, 10, 12, 10)
        );

        mainPanel.add(footer, BorderLayout.SOUTH);

        setContentPane(mainPanel);

        // BUTTON ACTIONS
        loginButton.addActionListener(e -> login());

        clearButton.addActionListener(e -> clearFields());

        passwordField.addActionListener(e -> login());
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // LOGIN AUTHENTICATION
    private void login() {

        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        if (username.isEmpty() || password.length == 0) {

            Arrays.fill(password, '\0');

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter both username and password.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            User user = userDAO.login(username, password);

            if (user != null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Login successful. Welcome, "
                        + user.getUsername() + "!"
                );

                // PASS USERNAME, ROLE AND USER ID
                DashboardView dashboard = new DashboardView(
                        user.getUsername(),
                        user.getRole(),
                        user.getUserId()
                );

                dashboard.setVisible(true);

                dispose();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid username or password.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );

                passwordField.setText("");
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Login error: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {

            // CLEAR PASSWORD FROM MEMORY
            Arrays.fill(password, '\0');
        }
    }

    // CLEAR FIELDS
    private void clearFields() {

        usernameField.setText("");
        passwordField.setText("");
        usernameField.requestFocus();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new LoginView().setVisible(true);
        });
    }
}