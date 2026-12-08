
package com.hospital.views;

import java.awt.AWTEvent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.WindowEvent;

import javax.swing.JButton;
import javax.swing.SwingUtilities;

public class UIStyle {

    private static final Color NAVY = new Color(25, 45, 85);
    private static final Color GREEN = new Color(39, 174, 96);
    private static final Color BLUE = new Color(41, 128, 185);
    private static final Color RED = new Color(192, 57, 43);
    private static final Color TEAL = new Color(22, 160, 133);
    private static final Color GRAY = new Color(100, 110, 125);
    private static final Color DARK = new Color(52, 73, 94);

    private UIStyle() {
    }

    public static void install() {

        Toolkit.getDefaultToolkit().addAWTEventListener(
                event -> {

                    if (event instanceof WindowEvent) {

                        WindowEvent we = (WindowEvent) event;

                        if (we.getID() == WindowEvent.WINDOW_OPENED) {

                            Window window = we.getWindow();

                            SwingUtilities.invokeLater(
                                    () -> apply(window)
                            );
                        }
                    }
                },
                AWTEvent.WINDOW_EVENT_MASK
        );
    }

    public static void apply(Container container) {

        for (Component component : container.getComponents()) {

            if (component instanceof JButton) {

                JButton button = (JButton) component;

                String name = button.getText();

                if (name == null) {
                    name = "";
                }

                name = name.toLowerCase();

                Color color = NAVY;

                if (name.contains("add")
                        || name.contains("save")
                        || name.contains("register")) {

                    color = GREEN;

                } else if (name.contains("update")
                        || name.contains("edit")) {

                    color = BLUE;

                } else if (name.contains("delete")
                        || name.contains("remove")) {

                    color = RED;

                } else if (name.contains("refresh")
                        || name.contains("search")) {

                    color = TEAL;

                } else if (name.contains("clear")
                        || name.contains("reset")) {

                    color = GRAY;

                } else if (name.contains("close")
                        || name.contains("logout")
                        || name.contains("cancel")) {

                    color = DARK;
                }

                button.setBackground(color);
                button.setForeground(Color.WHITE);
                button.setOpaque(true);
                button.setContentAreaFilled(true);
                button.setBorderPainted(false);
                button.setFocusPainted(false);

                button.setFont(new java.awt.Font(
                        "Segoe UI",
                        java.awt.Font.BOLD,
                        12
                ));
            }

            if (component instanceof Container) {
                apply((Container) component);
            }
        }
    }
}
