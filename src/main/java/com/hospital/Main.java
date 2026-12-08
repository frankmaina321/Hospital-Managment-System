
package com.hospital;

import com.hospital.views.LoginView;
import com.hospital.views.UIStyle;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {

        // Set Windows system appearance
        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );

        } catch (Exception e) {
            System.out.println(
                    "Could not set system appearance: "
                    + e.getMessage()
            );
        }

        // Install global button styling
        UIStyle.install();

        // Launch the login window
        SwingUtilities.invokeLater(() -> {

            LoginView login = new LoginView();

            login.setVisible(true);

        });
    }
}
