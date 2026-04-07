package db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String url = "jdbc:mysql://127.0.0.1:3306/bus_booking2?useSSL=false&serverTimezone=UTC";
            String user = "root";
            String password = "root";  // 🔥 SAME as MySQL login

            Connection con = DriverManager.getConnection(url, user, password);

            System.out.println("✅ DB CONNECTED");

            return con;

        } catch (Exception e) {
            System.out.println("❌ DB FAILED");
            e.printStackTrace();
        }
        return null;
    }
}