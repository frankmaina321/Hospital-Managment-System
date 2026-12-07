
package com.hospital.views;

import javax.swing.*;
import java.awt.*;

public class DashboardView extends JFrame {

    private final String username;
    private final String role;

    public DashboardView(String username, String role) {

        this.username = username;
        this.role = role;

        setTitle("Hospital Management System - Dashboard");
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initializeComponents();
    }

    private void initializeComponents() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 244, 248));

        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(20, 40, 75));
        headerPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel title = new JLabel("HOSPITAL MANAGEMENT SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(Color.WHITE);

        JLabel welcome = new JLabel(
            "Welcome, " + username + " (" + role + ")"
        );
        welcome.setFont(new Font("Arial", Font.PLAIN, 15));
        welcome.setForeground(Color.WHITE);

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(welcome, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(0, 1, 5, 5));
        sidebar.setBackground(new Color(30, 50, 85));
        sidebar.setPreferredSize(new Dimension(230, 600));
        sidebar.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        );

        JLabel menuTitle = new JLabel("  NAVIGATION MENU");
        menuTitle.setForeground(Color.WHITE);
        menuTitle.setFont(new Font("Arial", Font.BOLD, 15));

        sidebar.add(menuTitle);

        addMenuButton(sidebar, "Patients", () -> openView(new PatientView()));
        addMenuButton(sidebar, "Doctors", () -> openView(new DoctorView()));
        addMenuButton(sidebar, "Departments", () -> openView(new DepertmentView()));
        addMenuButton(sidebar, "Appointments", () -> openView(new AppointmentView()));
        addMenuButton(sidebar, "Medical Records", () -> openView(new MedicalRecordView()));
        addMenuButton(sidebar, "Medicines", () -> openView(new MedicineView()));
        addMenuButton(sidebar, "Prescriptions", () -> openView(new PrescriptionView()));
        addMenuButton(sidebar, "Prescription Items", () -> openView(new PrescriptionItemView()));
        addMenuButton(sidebar, "Billing", () -> openView(new BillView()));
        addMenuButton(sidebar, "Payments", () -> openView(new PaymentView()));

        if ("Admin".equalsIgnoreCase(role)) {
            addMenuButton(sidebar, "User Management",
                () -> openView(new UserView()));
        }

        JButton logoutButton = createButton(
            "Logout", new Color(220, 53, 69)
        );

        logoutButton.addActionListener(e -> logout());

        sidebar.add(logoutButton);

        mainPanel.add(sidebar, BorderLayout.WEST);

        // MAIN CONTENT
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(240, 244, 248));
        contentPanel.setBorder(
            BorderFactory.createEmptyBorder(35, 35, 35, 35)
        );

        JLabel welcomeTitle = new JLabel(
            "Welcome to the Hospital Dashboard",
            SwingConstants.CENTER
        );

        welcomeTitle.setFont(new Font("Arial", Font.BOLD, 27));
        welcomeTitle.setForeground(new Color(20, 40, 75));

        JLabel description = new JLabel(
            "<html><center>"
            + "Manage hospital operations from one central location."
            + "<br><br>"
            + "Select a module from the navigation menu to get started."
            + "</center></html>",
            SwingConstants.CENTER
        );

        description.setFont(new Font("Arial", Font.PLAIN, 17));
        description.setForeground(new Color(80, 80, 80));

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.setBackground(new Color(240, 244, 248));

        centerPanel.add(welcomeTitle);
        centerPanel.add(description);

        contentPanel.add(centerPanel, BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);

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
    }

    private void addMenuButton(
        JPanel panel, String text, Runnable action
    ) {

        JButton button = createButton(
            text, new Color(55, 85, 125)
        );

        button.addActionListener(e -> action.run());

        panel.add(button);
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private void openView(JFrame view) {
        view.setLocationRelativeTo(this);
        view.setVisible(true);
    }

    private void logout() {

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();

            SwingUtilities.invokeLater(() -> {
                new LoginView().setVisible(true);
            });
        }
    }
}

