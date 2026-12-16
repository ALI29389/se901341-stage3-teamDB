package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Tier 3: opens a connection to our MySQL database (we use XAMPP)
public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/pitch_booking"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Amman";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // XAMPP root password is empty by default

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver is missing", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
