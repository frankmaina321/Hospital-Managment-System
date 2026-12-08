
package com.hospital.views;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.Supplier;

public class DashboardView extends JFrame {

    private final String username;
    private final String role;
    private final int userId;

    private final Color NAVY = new Color(20, 40, 75);
    private final Color BLUE = new Color(41, 128, 185);
    private final Color LIGHT = new Color(240, 244, 248);
    private final Color WHITE = Color.WHITE;
    private final Color GREEN = new Color(39, 174, 96);
    private final Color RED = new Color(192, 57, 43);

    public DashboardView(String username, String role, int userId) {

        this.username = username;
        this.role = role;
        this.userId = userId;

        setTitle("Hospital Management System - Dashboard");
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        getContentPane().setBackground(LIGHT);

        add(createHeader(), BorderLayout.NORTH);
        add(createSidebar(), BorderLayout.WEST);
        add(createDashboardContent(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("HOSPITAL MANAGEMENT SYSTEM");
        title.setForeground(WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));

        JLabel welcome = new JLabel(
                "Welcome, " + username + " | Role: " + role
        );
        welcome.setForeground(WHITE);
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        header.add(title, BorderLayout.WEST);
        header.add(welcome, BorderLayout.EAST);

        return header;
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new EmptyBorder(20, 12, 20, 12));

        JLabel menuTitle = new JLabel("MAIN MENU");
        menuTitle.setForeground(new Color(190, 205, 225));
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        menuTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(menuTitle);
        sidebar.add(Box.createVerticalStrut(20));

        addMenuButtonIfAllowed(sidebar, "Patients",
                () -> new PatientView(role),
                "Admin", "Receptionist", "Doctor");

        addMenuButtonIfAllowed(sidebar, "Doctors",
                () -> new DoctorView(role),
                "Admin", "Receptionist", "Doctor");

        addMenuButtonIfAllowed(sidebar, "Departments",
                () -> new DepertmentView(role),
                "Admin", "Receptionist");

        addMenuButtonIfAllowed(sidebar, "Appointments",
                () -> new AppointmentView(role),
                "Admin", "Receptionist", "Doctor");

        addMenuButtonIfAllowed(sidebar, "Medical Records",
                () -> new MedicalRecordView(role),
                "Admin", "Doctor");

        addMenuButtonIfAllowed(sidebar, "Medicines",
                () -> new MedicineView(role),
                "Admin", "Pharmacist");

        addMenuButtonIfAllowed(sidebar, "Prescriptions",
                () -> new PrescriptionView(role),
                "Admin", "Doctor", "Pharmacist");

        addMenuButtonIfAllowed(sidebar, "Prescription Items",
                () -> new PrescriptionItemView(role),
                "Admin", "Doctor", "Pharmacist");

        addMenuButtonIfAllowed(sidebar, "Billing",
                () -> new BillView(role),
                "Admin", "Receptionist", "Accountant");

        addMenuButtonIfAllowed(sidebar, "Payments",
                () -> new PaymentView(role),
                "Admin", "Receptionist", "Accountant");

        // USER MANAGEMENT
        // Pass the logged-in user's ID to protect their account.
        addMenuButtonIfAllowed(sidebar, "User Management",
                () -> new UserView(role, userId),
                "Admin");

        sidebar.add(Box.createVerticalGlue());

        JButton logoutButton = new JButton("Logout");
        styleButton(logoutButton, RED);
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutButton.addActionListener(e -> logout());

        sidebar.add(logoutButton);

        return sidebar;
    }

    private JPanel createDashboardContent() {

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(LIGHT);
        content.setBorder(new EmptyBorder(35, 35, 35, 35));

        JPanel welcomePanel = new JPanel();
        welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));
        welcomePanel.setBackground(WHITE);
        welcomePanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel heading = new JLabel("Dashboard Overview");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 27));
        heading.setForeground(NAVY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel(
                "Manage hospital operations using the available modules."
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        description.setForeground(Color.DARK_GRAY);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userInfo = new JLabel(
                "Logged in as: " + username + " (" + role + ")"
        );
        userInfo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        userInfo.setForeground(BLUE);
        userInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        welcomePanel.add(heading);
        welcomePanel.add(Box.createVerticalStrut(15));
        welcomePanel.add(description);
        welcomePanel.add(Box.createVerticalStrut(20));
        welcomePanel.add(userInfo);

        content.add(welcomePanel, BorderLayout.NORTH);

        JPanel informationPanel = new JPanel(new GridLayout(1, 1));
        informationPanel.setBackground(LIGHT);
        informationPanel.setBorder(new EmptyBorder(25, 0, 0, 0));

        JLabel information = new JLabel(
                "<html><div style='text-align:center;'>"
                + "<h2>Welcome to your workspace</h2>"
                + "<p>Select a module from the left menu to continue.</p>"
                + "</div></html>",
                SwingConstants.CENTER
        );

        information.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        information.setForeground(NAVY);
        information.setOpaque(true);
        information.setBackground(WHITE);

        informationPanel.add(information);
        content.add(informationPanel, BorderLayout.CENTER);

        return content;
    }

    private JPanel createFooter() {

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(NAVY);
        footer.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel copyright = new JLabel("Hospital Management System");
        copyright.setForeground(WHITE);
        copyright.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel status = new JLabel("System Active");
        status.setForeground(GREEN);
        status.setFont(new Font("Segoe UI", Font.BOLD, 12));

        footer.add(copyright, BorderLayout.WEST);
        footer.add(status, BorderLayout.EAST);

        return footer;
    }

    private void addMenuButtonIfAllowed(
            JPanel sidebar,
            String buttonText,
            Supplier<JFrame> viewSupplier,
            String... allowedRoles) {

        if (!hasRole(allowedRoles)) {
            return;
        }

        JButton button = new JButton(buttonText);
        styleButton(button, BLUE);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.addActionListener(e -> openView(viewSupplier));

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
    }

    private boolean hasRole(String... allowedRoles) {

        if (role == null) {
            return false;
        }

        for (String allowedRole : allowedRoles) {
            if (role.equalsIgnoreCase(allowedRole)) {
                return true;
            }
        }

        return false;
    }

    private void styleButton(JButton button, Color background) {

        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(WHITE);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(205, 40));
        button.setPreferredSize(new Dimension(205, 40));
    }

    private void openView(Supplier<JFrame> viewSupplier) {

        try {

            JFrame view = viewSupplier.get();
            view.setLocationRelativeTo(this);
            view.setVisible(true);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not open the selected module:\n" + e.getMessage(),
                    "Module Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            dispose();

            LoginView login = new LoginView();
            login.setLocationRelativeTo(null);
            login.setVisible(true);
        }
    }
}