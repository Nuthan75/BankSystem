package com.example.demo;

// Encapsulation: private fields, accessed via getters/setters
class Customer {
    private String name;
    private String address;
    private String phone;

    Customer(String name, String address, String phone) {
        this.name = name;
        this.address = address;
        this.phone = phone;
    }

    String getName()    { return name; }
    String getAddress() { return address; }
    String getPhone()   { return phone; }

    void setName(String name)       { this.name = name; }
    void setAddress(String address) { this.address = address; }
    void setPhone(String phone)     { this.phone = phone; }
}

class Transaction {
    private String type;
    private double amount;
    private double balanceAfter;

    Transaction(String type, double amount, double balanceAfter) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    String getType() { return type; }
    double getAmount() { return amount; }
    double getBalanceAfter() { return balanceAfter; }

    public String toString() {
        return String.format("%-12s  Rs. %10.2f   Balance: Rs. %10.2f", type, amount, balanceAfter);
    }
}

// Custom exceptions
class InsufficientFundsException extends Exception {
    InsufficientFundsException(String message) { super(message); }
}

class InvalidAmountException extends Exception {
    InvalidAmountException(String message) { super(message); }
}

class AccountNotFoundException extends Exception {
    AccountNotFoundException(String message) { super(message); }
}
