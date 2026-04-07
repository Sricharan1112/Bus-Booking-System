package ui;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {

    public AdminDashboard() {

        setTitle("Admin Dashboard");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 1, 10, 10));

        JButton viewBookings = new JButton("View Bookings");
        JButton manageRoutes = new JButton("Manage Routes");
        JButton manageBuses = new JButton("Manage Buses");
        JButton logout = new JButton("Logout");

        add(viewBookings);
        add(manageRoutes);
        add(manageBuses);
        add(logout);

        viewBookings.addActionListener(e -> new AdminBookingsFrame());
        manageRoutes.addActionListener(e -> new RouteManagementFrame());
        manageBuses.addActionListener(e -> new BusManagementFrame());

        logout.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        setVisible(true);
    }
}