package com.example.demo;

import java.util.ArrayList;

// Interface: contract of methods
interface Transactable {
    void deposit(double amount) throws InvalidAmountException;
    void withdraw(double amount) throws InvalidAmountException, InsufficientFundsException;
}

// Abstraction: cannot be instantiated directly
public abstract class Account implements Transactable {

    private String accountNo;
    private String pin;
    // Encapsulation: balance changes only via deposit/withdraw
    private double balance;
    private Customer customer;
    private ArrayList<Transaction> history = new ArrayList<>();

    Account(String accountNo, Customer customer, String pin, double openingBalance) {
        this.accountNo = accountNo;
        this.customer = customer;
        this.pin = pin;
        this.balance = openingBalance;
        if (openingBalance > 0) {
            history.add(new Transaction("DEPOSIT", openingBalance, balance));
        }
    }

    // Overloading: same name, different parameters
    public void deposit(double amount) throws InvalidAmountException {
        deposit(amount, "DEPOSIT");
    }

    public void deposit(double amount, String type) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero.");
        }
        balance = balance + amount;
        history.add(new Transaction(type, amount, balance));
    }

    public void withdraw(double amount) throws InvalidAmountException, InsufficientFundsException {
        withdraw(amount, "WITHDRAWAL");
    }

    public void withdraw(double amount, String type)
            throws InvalidAmountException, InsufficientFundsException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero.");
        }
        if (balance - amount < getMinimumBalance()) {
            throw new InsufficientFundsException("Insufficient funds. Available balance: Rs. "
                    + String.format("%.2f", balance));
        }
        balance = balance - amount;
        history.add(new Transaction(type, amount, balance));
    }

    // Lowest allowed balance; subclasses can override
    protected double getMinimumBalance() {
        return 0;
    }

    public boolean checkPin(String enteredPin) {
        return pin.equals(enteredPin);
    }

    public String getAccountNo()               { return accountNo; }
    public double getBalance()                 { return balance; }
    public Customer getCustomer()              { return customer; }
    public ArrayList<Transaction> getHistory() { return history; }

    // Every subclass must implement this
    public abstract String getAccountType();

    public void displayDetails() {
        System.out.println("-----------------------------------");
        System.out.println("Account No   : " + accountNo);
        System.out.println("Account Type : " + getAccountType());   // Polymorphism: runs the subclass version
        System.out.println("Name         : " + customer.getName());
        System.out.println("Address      : " + customer.getAddress());
        System.out.println("Phone        : " + customer.getPhone());
        System.out.println("Balance      : Rs. " + String.format("%.2f", balance));
        System.out.println("-----------------------------------");
    }
}

// Inheritance: gets everything from Account
class SavingsAccount extends Account {

    SavingsAccount(String accountNo, Customer customer, String pin, double openingBalance) {
        super(accountNo, customer, pin, openingBalance);
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }
}

class CurrentAccount extends Account {

    CurrentAccount(String accountNo, Customer customer, String pin, double openingBalance) {
        super(accountNo, customer, pin, openingBalance);
    }

    // Overriding: allows an overdraft of Rs. 5000
    @Override
    protected double getMinimumBalance() {
        return -5000;
    }

    @Override
    public String getAccountType() {
        return "Current (overdraft up to Rs. 5000)";
    }
}
