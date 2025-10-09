package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

import util.DBConnection;

/**
 * Bank Management System - Main GUI Application
 * This class creates the main JFrame window with all UI components
 * and implements CRUD operations for bank accounts
 */
public class BankApp extends JFrame {
    
    // GUI Components
    private JTextField txtAccNo, txtName, txtBalance;
    private JButton btnAdd, btnView, btnUpdate, btnDelete, btnClear;
    private JTable table;
    private DefaultTableModel tableModel;
    
    // Table column names
    private String[] columnNames = {"Account No", "Name", "Balance"};
    
    /**
     * Constructor - Initializes the GUI
     */
    public BankApp() {
        // Set frame properties
        setTitle("Bank Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);  // Center the window
        setLayout(new BorderLayout(10, 10));
        
        // Create and add panels
        add(createTopPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
        
        // Test database connection on startup
        testDatabaseConnection();
        
        // Load initial data
        loadTableData();
    }
    
    /**
     * Create top panel with input fields
     * @return JPanel containing input fields
     */
    private JPanel createTopPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Account Details"));
        panel.setBackground(new Color(240, 248, 255));
        
        // Account Number field
        panel.add(new JLabel("Account Number:"));
        txtAccNo = new JTextField();
        panel.add(txtAccNo);
        
        // Name field
        panel.add(new JLabel("Name:"));
        txtName = new JTextField();
        panel.add(txtName);
        
        // Balance field
        panel.add(new JLabel("Balance:"));
        txtBalance = new JTextField();
        panel.add(txtBalance);
        
        // Empty space for alignment
        panel.add(new JLabel(""));
        
        // Clear button
        btnClear = new JButton("Clear Fields");
        btnClear.setBackground(new Color(255, 228, 196));
        btnClear.addActionListener(e -> clearFields());
        panel.add(btnClear);
        
        return panel;
    }
    
    /**
     * Create center panel with JTable
     * @return JPanel containing JTable
     */
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Account Records"));
        
        // Create table model and table
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;  // Make table read-only
            }
        };
        
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        table.getTableHeader().setBackground(new Color(70, 130, 180));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Add mouse listener to populate fields when row is clicked
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    txtAccNo.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    txtName.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    txtBalance.setText(tableModel.getValueAt(selectedRow, 2).toString());
                }
            }
        });
        
        // Add table to scroll pane
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Create bottom panel with action buttons
     * @return JPanel containing action buttons
     */
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBackground(new Color(245, 245, 245));
        
        // Add Account button
        btnAdd = new JButton("Add Account");
        btnAdd.setBackground(new Color(144, 238, 144));
        btnAdd.setPreferredSize(new Dimension(140, 35));
        btnAdd.addActionListener(e -> addAccount());
        panel.add(btnAdd);
        
        // View All button
        btnView = new JButton("View All");
        btnView.setBackground(new Color(173, 216, 230));
        btnView.setPreferredSize(new Dimension(140, 35));
        btnView.addActionListener(e -> loadTableData());
        panel.add(btnView);
        
        // Update Balance button
        btnUpdate = new JButton("Update Balance");
        btnUpdate.setBackground(new Color(255, 215, 0));
        btnUpdate.setPreferredSize(new Dimension(140, 35));
        btnUpdate.addActionListener(e -> updateBalance());
        panel.add(btnUpdate);
        
        // Delete Account button
        btnDelete = new JButton("Delete Account");
        btnDelete.setBackground(new Color(255, 99, 71));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setPreferredSize(new Dimension(140, 35));
        btnDelete.addActionListener(e -> deleteAccount());
        panel.add(btnDelete);
        
        return panel;
    }
    
    /**
     * Test database connection on startup
     */
    private void testDatabaseConnection() {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn != null) {
                JOptionPane.showMessageDialog(this, 
                    "Database connected successfully!", 
                    "Connection Status", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Failed to connect to database!\n" + e.getMessage(), 
                "Connection Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Add new account to database
     */
    private void addAccount() {
        // Validate input fields
        if (txtName.getText().trim().isEmpty() || txtBalance.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter Name and Balance!", 
                "Input Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            // Parse balance
            double balance = Double.parseDouble(txtBalance.getText().trim());
            String name = txtName.getText().trim();
            
            // Validate balance
            if (balance < 0) {
                JOptionPane.showMessageDialog(this, 
                    "Balance cannot be negative!", 
                    "Input Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Get database connection
            Connection conn = DBConnection.getConnection();
            
            // Prepare SQL query
            String sql = "INSERT INTO accounts (name, balance) VALUES (?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setDouble(2, balance);
            
            // Execute query
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Account added successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadTableData();  // Refresh table
            }
            
            pstmt.close();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid number for balance!", 
                "Input Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Failed to add account!\n" + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Load all accounts from database into JTable
     */
    private void loadTableData() {
        try {
            // Clear existing table data
            tableModel.setRowCount(0);
            
            // Get database connection
            Connection conn = DBConnection.getConnection();
            
            // Prepare SQL query
            String sql = "SELECT * FROM accounts ORDER BY acc_no";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            // Populate table with data
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("acc_no"),
                    rs.getString("name"),
                    String.format("%.2f", rs.getDouble("balance"))
                };
                tableModel.addRow(row);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Failed to load data!\n" + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Update account balance in database
     */
    private void updateBalance() {
        // Validate input fields
        if (txtAccNo.getText().trim().isEmpty() || txtBalance.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter Account Number and new Balance!", 
                "Input Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            // Parse input values
            int accNo = Integer.parseInt(txtAccNo.getText().trim());
            double newBalance = Double.parseDouble(txtBalance.getText().trim());
            
            // Validate balance
            if (newBalance < 0) {
                JOptionPane.showMessageDialog(this, 
                    "Balance cannot be negative!", 
                    "Input Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Get database connection
            Connection conn = DBConnection.getConnection();
            
            // Prepare SQL query
            String sql = "UPDATE accounts SET balance = ? WHERE acc_no = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setDouble(1, newBalance);
            pstmt.setInt(2, accNo);
            
            // Execute query
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Balance updated successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadTableData();  // Refresh table
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Account not found!", 
                    "Update Failed", 
                    JOptionPane.WARNING_MESSAGE);
            }
            
            pstmt.close();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Please enter valid numbers for Account Number and Balance!", 
                "Input Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Failed to update balance!\n" + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Delete account from database
     */
    private void deleteAccount() {
        // Validate input field
        if (txtAccNo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter Account Number to delete!", 
                "Input Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            // Parse account number
            int accNo = Integer.parseInt(txtAccNo.getText().trim());
            
            // Confirm deletion
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete Account #" + accNo + "?", 
                "Confirm Delete", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                // Get database connection
                Connection conn = DBConnection.getConnection();
                
                // Prepare SQL query
                String sql = "DELETE FROM accounts WHERE acc_no = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, accNo);
                
                // Execute query
                int rowsAffected = pstmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, 
                        "Account deleted successfully!", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                    clearFields();
                    loadTableData();  // Refresh table
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Account not found!", 
                        "Delete Failed", 
                        JOptionPane.WARNING_MESSAGE);
                }
                
                pstmt.close();
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid Account Number!", 
                "Input Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Failed to delete account!\n" + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Clear all input fields
     */
    private void clearFields() {
        txtAccNo.setText("");
        txtName.setText("");
        txtBalance.setText("");
        table.clearSelection();
    }
    
    /**
     * Main method - Entry point of the application
     */
    public static void main(String[] args) {
        // Use SwingUtilities to ensure thread safety
        SwingUtilities.invokeLater(() -> {
            try {
                // Set Look and Feel to system default
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            // Create and display the main window
            BankApp app = new BankApp();
            app.setVisible(true);
            
            // Add window closing event to close database connection
            app.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    DBConnection.closeConnection();
                }
            });
        });
    }
}