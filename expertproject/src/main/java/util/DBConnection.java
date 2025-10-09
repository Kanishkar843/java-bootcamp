package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database Connection Helper Class
 * This class manages the JDBC connection to MySQL database
 * It follows the Singleton pattern to ensure only one connection instance
 */
public class DBConnection {
    
    // Database connection parameters
    private static final String URL = "jdbc:mysql://localhost:3306/bank_db";
    private static final String USERNAME = "root";  // Change this to your MySQL username
    private static final String PASSWORD = "admin2";      // Change this to your MySQL password
    
    // JDBC Driver class name
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    
    // Singleton connection instance
    private static Connection connection = null;
    
    /**
     * Private constructor to prevent instantiation
     */
    private DBConnection() {
        // Private constructor
    }
    
    /**
     * Get database connection
     * This method returns a singleton connection to the database
     * If connection doesn't exist or is closed, it creates a new one
     * 
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Check if connection is null or closed
            if (connection == null || connection.isClosed()) {
                // Load MySQL JDBC Driver
                Class.forName(DRIVER);
                
                // Establish connection to database
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                
                System.out.println("Database connection established successfully!");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            System.err.println("Please add mysql-connector-java JAR to your project's build path.");
            e.printStackTrace();
            throw new SQLException("Driver not found", e);
        } catch (SQLException e) {
            System.err.println("Failed to establish database connection!");
            System.err.println("Please check your database URL, username, and password.");
            e.printStackTrace();
            throw e;
        }
        
        return connection;
    }
    
    /**
     * Close database connection
     * Call this method when the application is shutting down
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed successfully!");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection!");
            e.printStackTrace();
        }
    }
    
    /**
     * Test the database connection
     * This method can be used to verify if database is accessible
     * 
     * @return true if connection is successful, false otherwise
     */
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Connection test failed!");
            e.printStackTrace();
            return false;
        }
    }
}