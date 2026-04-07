package ui;

import db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    JTextField emailField;
    JPasswordField passwordField;
    JButton loginBtn, registerBtn;

    public LoginFrame() {

        setTitle("Login");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel("Email:"));
        emailField = new JTextField();
        add(emailField);

        add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        add(passwordField);

        loginBtn = new JButton("Login");
        registerBtn = new JButton("Register");

        add(loginBtn);
        add(registerBtn);

        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 🔥 LOGIN BUTTON
        loginBtn.addActionListener(e -> loginUser());

        // REGISTER BUTTON
        registerBtn.addActionListener(e -> new RegisterFrame());
    }

    // 🔥 COMPLETE LOGIN LOGIC
    private void loginUser() {

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter all fields!");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();

            // ✅ ADMIN LOGIN (FIRST PRIORITY)
            if (email.equals("admin@gmail.com") && password.equals("admin123")) {
                JOptionPane.showMessageDialog(this, "Admin Login Successful!");
                new AdminDashboard();   // 👉 Opens admin panel
                dispose();
                return; // 🚨 VERY IMPORTANT
            }

            // ✅ USER LOGIN
            String query = "SELECT * FROM users WHERE email=? AND password=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("id");

                JOptionPane.showMessageDialog(this, "Login Successful!");
                new UserDashboard(userId);  // 👉 Opens user dashboard
                dispose();

            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error connecting to database!");
        }
    }
}