package ui;

import db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.Random;
import java.util.regex.Pattern;

public class RegisterFrame extends JFrame {

    private JTextField nameField, emailField, mobileField, otpField;
    private JPasswordField passwordField, confirmPasswordField;
    private String generatedOTP = "";

    public RegisterFrame() {

        setTitle("User Registration");
        setSize(400, 500);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(8, 2, 10, 10));

        // FIELDS
        nameField = new JTextField();
        emailField = new JTextField();
        mobileField = new JTextField();
        otpField = new JTextField();
        passwordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();

        JButton sendOtpBtn = new JButton("Send OTP");
        JButton registerBtn = new JButton("Register");

        // UI
        add(new JLabel("Name"));
        add(nameField);

        add(new JLabel("Email"));
        add(emailField);

        add(new JLabel("Mobile"));
        add(mobileField);

        add(new JLabel(""));
        add(sendOtpBtn);

        add(new JLabel("Enter OTP"));
        add(otpField);

        add(new JLabel("Password"));
        add(passwordField);

        add(new JLabel("Confirm Password"));
        add(confirmPasswordField);

        add(new JLabel(""));
        add(registerBtn);

        // SEND OTP
        sendOtpBtn.addActionListener(e -> sendOTP());

        // REGISTER
        registerBtn.addActionListener(e -> registerUser());

        setVisible(true);
    }

    // ✅ OTP GENERATION
    private void sendOTP() {

        String mobile = mobileField.getText();

        if (!isValidMobile(mobile)) {
            JOptionPane.showMessageDialog(this, "Enter valid 10-digit mobile number");
            return;
        }

        generatedOTP = String.valueOf(1000 + new Random().nextInt(9000));

        JOptionPane.showMessageDialog(this,
                "OTP Sent (Demo): " + generatedOTP);
    }

    // ✅ REGISTER USER
    private void registerUser() {

        String name = nameField.getText();
        String email = emailField.getText();
        String mobile = mobileField.getText();
        String otp = otpField.getText();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        // VALIDATIONS
        if (name.isEmpty() || email.isEmpty() || mobile.isEmpty()
                || otp.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {

            JOptionPane.showMessageDialog(this, "Fill all fields");
            return;
        }

        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Invalid email format");
            return;
        }

        if (!isValidMobile(mobile)) {
            JOptionPane.showMessageDialog(this, "Invalid mobile number");
            return;
        }

        if (!otp.equals(generatedOTP)) {
            JOptionPane.showMessageDialog(this, "Invalid OTP");
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match");
            return;
        }

        // SAVE TO DB
        try (Connection con = DBConnection.getConnection()) {

            String sql = "INSERT INTO users(name, email, mobile, password) VALUES (?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, mobile);
            ps.setString(4, password);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Registration Successful!");

            dispose();
            new LoginFrame();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ EMAIL VALIDATION
    private boolean isValidEmail(String email) {
        return Pattern.matches("^[A-Za-z0-9+_.-]+@(.+)$", email);
    }

    // ✅ MOBILE VALIDATION
    private boolean isValidMobile(String mobile) {
        return mobile.matches("\\d{10}");
    }
}