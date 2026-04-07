package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MyTicketsFrame extends JFrame {

    JTable table;
    DefaultTableModel model;
    int userId;

    public MyTicketsFrame(int userId) {

        this.userId = userId;

        setTitle("My Tickets");
        setSize(800, 400);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        model = new DefaultTableModel();
        table = new JTable(model);

        model.addColumn("Booking ID");
        model.addColumn("Bus");
        model.addColumn("Route");
        model.addColumn("Seat");
        model.addColumn("Date");

        loadTickets();

        JButton cancelBtn = new JButton("Cancel Selected Ticket");

        cancelBtn.addActionListener(e -> cancelBooking());

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(cancelBtn, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void loadTickets() {

        try {
            Connection con = DBConnection.getConnection();

            String query = "SELECT * FROM bookings WHERE user_id = ?";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                model.addRow(new Object[]{
                        rs.getInt("id"),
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