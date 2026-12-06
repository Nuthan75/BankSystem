package com.example.demo;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5500", "http://127.0.0.1:5500", "http://localhost:3000"})
public class BankController {
    private final Bank bank = new Bank();

    public record RegisterRequest(String name, String address, String phone, String pin,
                                  String type, double openingBalance) {}
    public record LoginRequest(String accountNumber, String pin) {}
    public record AmountRequest(double amount) {}
    public record TransferRequest(String receiverAccountNumber, double amount) {}
    public record TransactionDto(String type, double amount, double balanceAfter) {}
    public record AccountDto(String accountNumber, String name, String address, String phone,
                             String type, double balance, List<TransactionDto> transactions) {}
    public record CreatedAccount(String accountNumber, String message) {}

    @PostMapping("/accounts")
    public CreatedAccount createAccount(@RequestBody RegisterRequest request) {
        if (request.name() == null || request.name().isBlank() ||
            request.address() == null || request.address().isBlank() ||
            request.phone() == null || !request.phone().matches("\\d{10}") ||
            request.pin() == null || !request.pin().matches("\\d{4}") ||
            request.type() == null || !(request.type().equals("SAVINGS") || request.type().equals("CURRENT")) ||
            request.openingBalance() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please enter valid registration details.");
        }
        Customer customer = new Customer(request.name().trim(), request.address().trim(), request.phone());
        Account account = bank.createAccount(request.type(), customer, request.pin(), request.openingBalance());
        return new CreatedAccount(account.getAccountNo(), "Account created successfully.");
    }

    @PostMapping("/login")
    public AccountDto login(@RequestBody LoginRequest request) {
        Account account = find(request.accountNumber());
        if (request.pin() == null || !account.checkPin(request.pin())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid account number or PIN.");
        }
        return toDto(account);
    }

    @GetMapping("/accounts/{accountNumber}")
    public AccountDto getAccount(@PathVariable String accountNumber) {
        return toDto(find(accountNumber));
    }

    @PostMapping("/accounts/{accountNumber}/deposit")
    public AccountDto deposit(@PathVariable String accountNumber, @RequestBody AmountRequest request) {
        Account account = find(accountNumber);
        try { account.deposit(request.amount()); }
        catch (InvalidAmountException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
        return toDto(account);
    }

    @PostMapping("/accounts/{accountNumber}/withdraw")
    public AccountDto withdraw(@PathVariable String accountNumber, @RequestBody AmountRequest request) {
        Account account = find(accountNumber);
        try { account.withdraw(request.amount()); }
        catch (InvalidAmountException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
        catch (InsufficientFundsException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
        return toDto(account);
    }

    @PostMapping("/accounts/{accountNumber}/transfer")
    public AccountDto transfer(@PathVariable String accountNumber, @RequestBody TransferRequest request) {
        Account from = find(accountNumber);
        try { bank.transfer(from, request.receiverAccountNumber(), request.amount()); }
        catch (AccountNotFoundException | InvalidAmountException | InsufficientFundsException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return toDto(from);
    }

    private Account find(String accountNumber) {
        try { return bank.findAccount(accountNumber); }
        catch (AccountNotFoundException e) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage()); }
    }

    private AccountDto toDto(Account account) {
        List<TransactionDto> transactions = account.getHistory().stream()
            .map(t -> new TransactionDto(t.getType(), t.getAmount(), t.getBalanceAfter()))
            .collect(Collectors.toList());
        String type = account.getAccountType().startsWith("Current") ? "CURRENT" : "SAVINGS";
        Customer c = account.getCustomer();
        return new AccountDto(account.getAccountNo(), c.getName(), c.getAddress(), c.getPhone(),
                              type, account.getBalance(), transactions);
    }
}
