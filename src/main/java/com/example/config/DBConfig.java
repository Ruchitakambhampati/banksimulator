package com.example.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConfig {
    private static final String URL = "jdbc:mysql://localhost:3306/bank_schema?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "ruchi@2005";

  
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println(" MySQL Driver loaded successfully!");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException(" MySQL Driver not found in Tomcat lib folder!");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}


