package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class SearchBusFrame extends JFrame {

    private JComboBox<String> routeBox;
    private JTextField dateField;
    private JTable table;
    private DefaultTableModel model;
    private int userId;

    public SearchBusFrame(int userId) {

        this.userId = userId;

        setTitle("Search Bus");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // TOP PANEL
        JPanel top = new JPanel(new GridLayout(2, 2, 10, 10));

        routeBox = new JComboBox<>();
        dateField = new JTextField();

        top.add(new JLabel("Select Route:"));
        top.add(routeBox);
        top.add(new JLabel("Travel Date (YYYY-MM-DD):"));
        top.add(dateField);

        add(top, BorderLayout.NORTH);

        // TABLE
        model = new DefaultTableModel(new String[]{"Bus ID", "Bus Name"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // BUTTON PANEL
        JPanel bottom = new JPanel();

        JButton searchBtn = new JButton("Search");
        JButton bookBtn = new JButton("Book Selected Bus");

        bottom.add(searchBtn);
        bottom.add(bookBtn);

        add(bottom, BorderLayout.SOUTH);

        // LOAD ROUTES
        loadRoutes();

        // SEARCH BUTTON ACTION
        searchBtn.addActionListener(e -> {

            String date = dateField.getText();

            if (!isValidDate(date)) {
                JOptionPane.showMessageDialog(this,
                        "Enter valid date (within next 7 days)");
                return;
            }

            searchBuses();
        });

        // BOOK BUTTON ACTION
        bookBtn.addActionListener(e -> {

            int row = table.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a bus first");
                return;
            }

            String date = dateField.getText();

            if (!isValidDate(date)) {
                JOptionPane.showMessageDialog(this,
                        "Booking allowed only within next 7 days");
                return;
            }

            int busId = (int) model.getValueAt(row, 0);

            new SeatSelectionFrame(userId, busId, getSelectedRouteId(), date);
        });

        setVisible(true);
    }

    // ✅ DATE VALIDATION METHOD
    private boolean isValidDate(String dateStr) {
        try {
            LocalDate selected = LocalDate.parse(dateStr);
            LocalDate today = LocalDate.now();
            LocalDate max = today.plusDays(7);

            return (!selected.isBefore(today) && !selected.isAfter(max));

        } catch (Exception e) {
            return false;
        }
    }

    private int getSelectedRouteId() {
        String selected = routeBox.getSelectedItem().toString();
        return Integer.parseInt(selected.split(" - ")[0]);
    }

    private void loadRoutes() {
        try (Connection con = DBConnection.getConnection()) {

            String sql = "SELECT * FROM routes";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                routeBox.addItem(rs.getInt("id") + " - " +
                        rs.getString("source") + " to " +
                        rs.getString("destination"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void searchBuses() {

        model.setRowCount(0);

        try (Connection con = DBConnection.getConnection()) {

            int routeId = getSelectedRouteId();

            String sql = "SELECT * FROM buses WHERE route_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, routeId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name")
                });
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No buses found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}