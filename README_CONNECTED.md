# BankSystem - Frontend + Backend Connected

This package combines the supplied HTML/CSS/JavaScript frontend with the Spring Boot backend and REST API controller.

## Requirements
- Java 17
- Internet connection on first Gradle run (to download dependencies)
- VS Code Live Server extension (recommended)

## 1. Start the backend
Open a terminal in `BankSystem_Backend` and run:

Windows:
```powershell
.\\gradlew.bat bootRun
```

macOS/Linux:
```bash
./gradlew bootRun
```

The API runs at `http://localhost:8080`.

## 2. Start the frontend
Open `BankSystem_Frontend/index.html` with VS Code Live Server. The usual URL is `http://127.0.0.1:5500`.

Do not open the HTML using `file://`; use Live Server so the browser origin matches the backend CORS configuration.

## Connected features
- Create account
- Login using account number and 4-digit PIN
- View account summary and transaction history
- Deposit, withdraw, and transfer
- Account details

## Important limitations
- The supplied `Bank` class stores accounts in memory. Data is lost whenever the backend restarts.
- This is an educational demo, not production banking software. It has no database, hardened authentication, encrypted PIN storage, or production-grade transaction controls. Do not use real customer data or real money.
- The API is configured for common local development origins (ports 5500 and 3000). If Live Server uses another port, update `@CrossOrigin` in `BankController.java`.
