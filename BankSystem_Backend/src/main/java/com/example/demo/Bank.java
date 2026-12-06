package com.example.demo;

import java.util.ArrayList;

public class Bank {

    private ArrayList<Account> accounts = new ArrayList<>();
    private int nextAccountNumber = 1001;

    public Account createAccount(String type, Customer customer, String pin, double openingBalance) {
        String accountNo = String.valueOf(nextAccountNumber);
        nextAccountNumber++;

        // Polymorphism: Account variable holds a subclass object
        Account account;
        if (type.equals("SAVINGS")) {
            account = new SavingsAccount(accountNo, customer, pin, openingBalance);
        } else {
            account = new CurrentAccount(accountNo, customer, pin, openingBalance);
        }

        accounts.add(account);
        return account;
    }

    public Account findAccount(String accountNo) throws AccountNotFoundException {
        for (Account acc : accounts) {
            if (acc.getAccountNo().equals(accountNo)) {
                return acc;
            }
        }
        throw new AccountNotFoundException("No account found with number " + accountNo);
    }

    public void transfer(Account from, String toAccountNo, double amount)
            throws AccountNotFoundException, InvalidAmountException, InsufficientFundsException {

        // Check the receiver exists before moving money
        Account to = findAccount(toAccountNo);

        if (from.getAccountNo().equals(to.getAccountNo())) {
            throw new InvalidAmountException("You cannot transfer money to your own account.");
        }
        from.withdraw(amount, "TRANSFER_OUT");
        to.deposit(amount, "TRANSFER_IN");
    }

    public void closeAccount(String accountNo) throws AccountNotFoundException {
        Account acc = findAccount(accountNo);
        accounts.remove(acc);
    }

    public ArrayList<Account> getAllAccounts() {
        return accounts;
    }

    public ArrayList<Account> search(String text) {
        ArrayList<Account> found = new ArrayList<>();
        String lower = text.toLowerCase();
        for (Account acc : accounts) {
            boolean numberMatches = acc.getAccountNo().contains(lower);
            boolean nameMatches = acc.getCustomer().getName().toLowerCase().contains(lower);
            if (numberMatches || nameMatches) {
                found.add(acc);
            }
        }
        return found;
    }
}
