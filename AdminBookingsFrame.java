package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminBookingsFrame extends JFrame {

    JTable table;
    DefaultTableModel model;

    public AdminBookingsFrame() {

        setTitle("All Bookings");
        setSize(900, 400);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        model = new DefaultTableModel();
        table = new JTable(model);

        model.addColumn("Booking ID");
        model.addColumn("User");
        model.addColumn("Bus");
        model.addColumn("Route");
        model.addColumn("Seat");
        model.addColumn("Date");

        loadBookings(); // 🔥 IMPORTANT

        JButton refreshBtn = new JButton("Refresh");
        JButton cancelBtn = new JButton("Cancel Booking");

        JPanel panel = new JPanel();
        panel.add(cancelBtn);
        panel.add(refreshBtn);

        refreshBtn.addActionListener(e -> refreshTable());
        cancelBtn.addActionListener(e -> cancelBooking());

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(panel, BorderLayout.SOUTH);

        setVisible(true);
    }

    // ✅ LOAD BOOKINGS (FIXED)
    private void loadBookings() {

        try {
            Connection con = DBConnection.getConnection();

            String query = "SELECT * FROM bookings";  // 🔥 SIMPLE FIX

            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                model.addRow(new Object[]{
                        rs.getInt("id"),
                        "User " + rs.getInt("user_id"),
                        "Bus " + rs.getInt("bus_id"),
                        "Route " + rs.getInt("route_id"),
                        rs.getInt("seat_no"),
                        rs.getDate("travel_date")
                });
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ REFRESH BUTTON
    private void refreshTable() {

        model.setRowCount(0); // clear table
        loadBookings();
    }

    // ✅ CANCEL BOOKING
    private void cancelBooking() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a booking first");
            return;
        }

        int bookingId = (int) model.getValueAt(row, 0);

        try {
            Connection con = DBConnection.getConnection();

            String query = "DELETE FROM bookings WHERE id=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, bookingId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Booking Cancelled");

            model.removeRow(row);

            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}