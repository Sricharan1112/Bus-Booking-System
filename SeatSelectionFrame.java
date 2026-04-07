package ui;

import db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class SeatSelectionFrame extends JFrame {

    private int userId, busId, routeId;
    private String date;

    private ArrayList<Integer> selectedSeats = new ArrayList<>();
    private JButton[] seatButtons = new JButton[40];

    // 👉 NEW
    private JTextField nameField;

    // 👉 PRICE PER SEAT
    private final int PRICE_PER_SEAT = 500;

    public SeatSelectionFrame(int userId, int busId, int routeId, String date) {

        this.userId = userId;
        this.busId = busId;
        this.routeId = routeId;
        this.date = date;

        setTitle("Select Seats");
        setSize(700, 550);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 🔝 TOP PANEL (Passenger Name)
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Passenger Name:"));
        nameField = new JTextField(15);
        topPanel.add(nameField);

        add(topPanel, BorderLayout.NORTH);

        // 🎯 SEAT PANEL
        JPanel seatPanel = new JPanel(new GridLayout(5, 8, 10, 10));

        for (int i = 1; i <= 40; i++) {
            JButton seat = new JButton(String.valueOf(i));
            seatButtons[i - 1] = seat;

            int seatNo = i;

            seat.addActionListener(e -> {
                if (selectedSeats.contains(seatNo)) {
                    selectedSeats.remove((Integer) seatNo);
                    seat.setBackground(null);
                } else {
                    selectedSeats.add(seatNo);
                    seat.setBackground(Color.GREEN);
                }
            });

            seatPanel.add(seat);
        }

        add(seatPanel, BorderLayout.CENTER);

        JButton bookBtn = new JButton("Confirm Booking");
        add(bookBtn, BorderLayout.SOUTH);

        bookBtn.addActionListener(e -> bookSeats());

        // 🔴 Mark booked seats
        markBookedSeats();

        setVisible(true);
    }

    // 🔴 Already booked seats
    private void markBookedSeats() {
        try (Connection con = DBConnection.getConnection()) {

            String sql = "SELECT seat_no FROM bookings WHERE bus_id=? AND travel_date=?";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, busId);
            ps.setString(2, date);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int seat = rs.getInt("seat_no");

                seatButtons[seat - 1].setBackground(Color.RED);
                seatButtons[seat - 1].setEnabled(false);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🎟 BOOK + PRINT
    private void bookSeats() {

        String passengerName = nameField.getText().trim();

        if (passengerName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter passenger name");
            return;
        }

        if (selectedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select seats first");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            int totalPrice = selectedSeats.size() * PRICE_PER_SEAT;

            StringBuilder ticket = new StringBuilder();

            ticket.append("========== BUS TICKET ==========\n");
            ticket.append("Passenger: ").append(passengerName).append("\n");
            ticket.append("User ID: ").append(userId).append("\n");
            ticket.append("Bus ID: ").append(busId).append("\n");
            ticket.append("Route ID: ").append(routeId).append("\n");
            ticket.append("Date: ").append(date).append("\n");
            ticket.append("Seats: ").append(selectedSeats).append("\n");
            ticket.append("Price per Seat: ₹").append(PRICE_PER_SEAT).append("\n");
            ticket.append("Total Amount: ₹").append(totalPrice).append("\n");
            ticket.append("================================\n");

            for (int seat : selectedSeats) {

                String checkSql = "SELECT * FROM bookings WHERE bus_id=? AND seat_no=? AND travel_date=?";
                PreparedStatement checkPs = con.prepareStatement(checkSql);

                checkPs.setInt(1, busId);
                checkPs.setInt(2, seat);
                checkPs.setString(3, date);

                ResultSet rs = checkPs.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Seat " + seat + " already booked!");
                    return;
                }

                String sql = "INSERT INTO bookings(user_id, bus_id, route_id, seat_no, travel_date) VALUES (?,?,?,?,?)";
                PreparedStatement ps = con.prepareStatement(sql);

                ps.setInt(1, userId);
                ps.setInt(2, busId);
                ps.setInt(3, routeId);
                ps.setInt(4, seat);
                ps.setString(5, date);

                ps.executeUpdate();
            }

            // 🎟 SHOW TICKET
            JTextArea textArea = new JTextArea(ticket.toString());
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

            int option = JOptionPane.showConfirmDialog(
                    this,
                    new JScrollPane(textArea),
                    "Your Ticket",
                    JOptionPane.OK_CANCEL_OPTION
            );

            // 🖨 PRINT
            if (option == JOptionPane.OK_OPTION) {
                textArea.print();
            }

            JOptionPane.showMessageDialog(this, "Booking Successful!");
            dispose();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}