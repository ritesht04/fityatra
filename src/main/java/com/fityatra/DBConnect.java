package com.fityatra;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

class DBConnect {
    public static void main(String[] args) {
        try {
            // JDBC Driver load
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Connection details
            String url = "jdbc:mysql://localhost:3306/fityatra";
            String username = "root";
            String password = "ritesh@123";
            
            // Connection creation
            Connection con = DriverManager.getConnection(url, username, password);

            if (con.isClosed()) {
                System.out.println("Connection is Closed");
            } else {
                System.out.println("Connection Created...");
            }

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}
