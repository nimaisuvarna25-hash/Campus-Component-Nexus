package campuscomponentnexus;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/campus_component_nexus?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "nimai1202"; // Replace with your MySQL root password

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, 
                "MySQL JDBC Driver not found! Include mysql-connector-j.jar in your library path.\nError: " + e.getMessage(), 
                "Driver Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Failed to connect to database! Ensure MySQL is running and credentials are correct.\nError: " + e.getMessage(), 
                "Database Connection Error", JOptionPane.ERROR_MESSAGE);
        }
        return conn;
    }
}