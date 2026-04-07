package ui;

import db.DBConnection;
import util.Session;

import javax.swing.*;
import java.sql.*;

public class BookingHistoryFrame extends JFrame {

    JTextArea area;

    public BookingHistoryFrame() {
        setSize(400,300);

        area = new JTextArea();
        add(new JScrollPane(area));

        load();

        setVisible(true);
    }

    void load() {
        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM bookings WHERE user_id=?"
            );

            ps.setInt(1, Session.userId);

            ResultSet rs = ps.executeQuery();

            while(rs.next()) {
                area.append(
                    rs.getString("ticket_id")+" | "+
                    rs.getString("seats")+" | "+
                    rs.getString("status")+"\n"
                );
            }

        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}