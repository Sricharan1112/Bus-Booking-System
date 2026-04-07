package ui;

import db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class BusManagementFrame extends JFrame {

    JTextField busNameField, routeIdField;

    public BusManagementFrame() {

        setTitle("Manage Buses");
        setSize(300, 200);
        setLayout(new GridLayout(3, 2, 10, 10));
        setLocationRelativeTo(null);

        busNameField = new JTextField();
        routeIdField = new JTextField();

        JButton addBtn = new JButton("Add Bus");

        add(new JLabel("Bus Name:"));
        add(busNameField);
        add(new JLabel("Route ID:"));
        add(routeIdField);
        add(new JLabel(""));
        add(addBtn);

        addBtn.addActionListener(e -> addBus());

        setVisible(true);
    }

    // ✅ ADD BUS METHOD (FIXED)
    private void addBus() {

        String busName = busNameField.getText().trim();
        String routeText = routeIdField.getText().trim();

        if (busName.isEmpty() || routeText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all fields");
            return;
        }

        try {
            int routeId = Integer.parseInt(routeText);

            Connection con = DBConnection.getConnection();

            // 🔥 CORRECT QUERY (IMPORTANT)
            String query = "INSERT INTO buses(name, route_id) VALUES (?, ?)";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, busName);
            ps.setInt(2, routeId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Bus Added Successfully ✅");
                busNameField.setText("");
                routeIdField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to Add Bus ❌");
            }

            ps.close();
            con.close();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Route ID must be number");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}