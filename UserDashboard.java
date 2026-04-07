package ui;

import javax.swing.*;

public class UserDashboard extends JFrame {

    int userId;

    public UserDashboard(int userId) {

        this.userId = userId;

        setTitle("User Dashboard");
        setSize(400, 300);
        setLayout(null);
        setLocationRelativeTo(null);

        JButton bookBtn = new JButton("Book Ticket");
        JButton myTickets = new JButton("My Tickets");
        JButton logout = new JButton("Logout");

        bookBtn.setBounds(100, 50, 200, 40);
        myTickets.setBounds(100, 110, 200, 40);
        logout.setBounds(100, 170, 200, 40);

        add(bookBtn);
        add(myTickets);
        add(logout);

        // ✅ CORRECT FLOW (FIXED)
        bookBtn.addActionListener(e -> new SearchBusFrame(userId));

        myTickets.addActionListener(e -> new MyTicketsFrame(userId));

        logout.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        setVisible(true);
    }
}