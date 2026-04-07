package ui;

import db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class PaymentFrame extends JFrame {

    int userId, busId, routeId;
    String travelDate;
    ArrayList<Integer> selectedSeats;

    public PaymentFrame(int userId, int busId, int routeId, String travelDate, ArrayList<Integer> selectedSeats) {

        this.userId = userId;
        this.busId = busId;
        this.routeId = routeId;
        this.travelDate = travelDate;
        this.selectedSeats = selectedSeats;

        setTitle("Payment");
        setSize(300, 200);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        JButton payBtn = new JButton("Confirm Payment");

        payBtn.addActionListener(e -> processBooking());

        add(payBtn, BorderLayout.CENTER);

        setVisible(true);
    }

    private void processBooking() {

        try {
            Connection con = DBConnection.getConnection();

            // 🔍 CHECK FOR ALREADY BOOKED SEATS
            String checkQuery = "SELECT * FROM bookings WHERE bus_id=? AND travel_date=? AND seat_no=?";
            PreparedStatement checkPs = con.prepareStatement(checkQuery);

            for (int seat : selectedSeats) {

                checkPs.setInt(1, busId);
                checkPs.setDate(2, Date.valueOf(travelDate));
                checkPs.setInt(3, seat);

                ResultSet rs = checkPs.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Seat " + seat + " already booked!");
                    return;
                }
            }

            // ✅ INSERT BOOKINGS
            String insertQuery = "INSERT INTO bookings(user_id, bus_id, route_id, seat_no, travel_date) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(insertQuery);

            for (int seat : selectedSeats) {

                ps.setInt(1, userId);
                ps.setInt(2, busId);
                ps.setInt(3, routeId);
                ps.setInt(4, seat);
                ps.setDate(5, Date.valueOf(travelDate));

                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Booking Successful!");

            ps.close();
            checkPs.close();
            con.close();

            dispose();

        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "Seat already booked!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}