package dao;

import db.DBConnection;
import model.Booking;
import java.sql.*;

public class BookingDAO {

    public static void save(Booking b) {
        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO bookings(ticket_id,user_id,schedule_id,seats,total_amount,status) VALUES(?,?,?,?,?,?)"
            );

            ps.setString(1, b.ticketId);
            ps.setInt(2, b.userId);
            ps.setInt(3, b.scheduleId);
            ps.setString(4, b.seats);
            ps.setDouble(5, b.amount);
            ps.setString(6, b.status);

            ps.executeUpdate();

        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}