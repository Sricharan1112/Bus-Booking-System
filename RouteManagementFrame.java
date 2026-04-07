package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class RouteManagementFrame extends JFrame {

    private JTextField sourceField, destinationField;
    private JTable table;
    private DefaultTableModel model;

    public RouteManagementFrame() {
        setTitle("Manage Routes");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // INPUT PANEL
        JPanel top = new JPanel(new GridLayout(2, 2, 10, 10));

        sourceField = new JTextField();
        destinationField = new JTextField();

        top.add(new JLabel("Source:"));
        top.add(sourceField);
        top.add(new JLabel("Destination:"));
        top.add(destinationField);

        add(top, BorderLayout.NORTH);

        // TABLE
        model = new DefaultTableModel(new String[]{"ID", "Source", "Destination"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // BUTTONS
        JPanel bottom = new JPanel();

        JButton addBtn = new JButton("Add Route");
        JButton deleteBtn = new JButton("Delete Route");
        JButton refreshBtn = new JButton("Refresh");

        bottom.add(addBtn);
        bottom.add(deleteBtn);
        bottom.add(refreshBtn);

        add(bottom, BorderLayout.SOUTH);

        // ACTIONS
        addBtn.addActionListener(e -> addRoute());
        deleteBtn.addActionListener(e -> deleteRoute());
        refreshBtn.addActionListener(e -> loadRoutes());

        loadRoutes();

        setVisible(true);
    }

    private void addRoute() {
        String source = sourceField.getText();
        String dest = destinationField.getText();

        if (source.isEmpty() || dest.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter all fields");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO routes (source, destination) VALUES (?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, source);
            ps.setString(2, dest);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Route Added!");

            sourceField.setText("");
            destinationField.setText("");

            loadRoutes();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deleteRoute() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a route");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        try (Connection con = DBConnection.getConnection()) {
            String sql = "DELETE FROM routes WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Route Deleted!");

            loadRoutes();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadRoutes() {
        model.setRowCount(0);

        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT * FROM routes";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("source"),
                        rs.getString("destination")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}