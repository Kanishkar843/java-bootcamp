package model;
/**
 * Account Model Class (POJO)
 * This class represents a bank account with basic properties
 * Used to transfer data between database and GUI
 */
public class Account {
    
    // Private fields
    private int accNo;
    private String name;
    private double balance;
    
    /**
     * Default Constructor
     */
    public Account() {
    }
    
    /**
     * Parameterized Constructor
     * 
     * @param accNo Account number
     * @param name Account holder name
     * @param balance Account balance
     */
    public Account(int accNo, String name, double balance) {
        this.accNo = accNo;
        this.name = name;
        this.balance = balance;
    }
    
    /**
     * Constructor without account number (for new accounts)
     * 
     * @param name Account holder name
     * @param balance Account balance
     */
    public Account(String name, double balance) {
        this.name = name;
        this.balance = balance;
    }
    
    // Getter and Setter methods
    
    /**
     * Get account number
     * @return account number
     */
    public int getAccNo() {
        return accNo;
    }
    
    /**
     * Set account number
     * @param accNo account number
     */
    public void setAccNo(int accNo) {
        this.accNo = accNo;
    }
    
    /**
     * Get account holder name
     * @return account holder name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Set account holder name
     * @param name account holder name
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Get account balance
     * @return account balance
     */
    public double getBalance() {
        return balance;
    }
    
    /**
     * Set account balance
     * @param balance account balance
     */
    public void setBalance(double balance) {
        this.balance = balance;
    }
    
    /**
     * String representation of Account object
     * @return formatted string with account details
     */
    @Override
    public String toString() {
        return "Account [AccNo=" + accNo + ", Name=" + name + ", Balance=$" + balance + "]";
    }
}