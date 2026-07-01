package com.ils.ui;

import javax.swing.*;
import java.awt.*;

/** Simple hard-coded login screen (admin/admin). Entry point of the application. */
public class LoginFrame extends JFrame {

    private final JTextField userField = new JTextField(15);
    private final JPasswordField passField = new JPasswordField(15);

    public LoginFrame() {
        setTitle("Invoice & Ledger — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(400, 240);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Invoice & Ledger Management", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Username:"), g);
        g.gridx = 1;               form.add(userField, g);
        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Password:"), g);
        g.gridx = 1;               form.add(passField, g);
        add(form, BorderLayout.CENTER);

        JButton login = new JButton("Login");
        JPanel south = new JPanel();
        south.add(login);
        add(south, BorderLayout.SOUTH);

        login.addActionListener(e -> attemptLogin());
        getRootPane().setDefaultButton(login);
        userField.setText("admin");
        passField.setText("admin");
    }

    private void attemptLogin() {
        String u = userField.getText().trim();
        String p = new String(passField.getPassword());
        if ("admin".equals(u) && "admin".equals(p)) {
            dispose();
            SwingUtilities.invokeLater(() -> new DashboardFrame().setVisible(true));
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials", "Login", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
