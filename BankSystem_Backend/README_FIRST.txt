BANKSYSTEM - CONNECTED FRONTEND + SPRING BOOT BACKEND

This package combines the supplied BankSystem frontend with the supplied Java banking logic and a Spring Boot REST API.

RUN THE BACKEND (Windows)
1. Install Java 17 or newer.
2. Open this BankSystem_Backend folder in VS Code.
3. Open a terminal in this folder (the folder containing build.gradle).
4. Run: .\gradlew.bat bootRun
5. Keep this terminal open. The API listens on http://localhost:8080.

RUN THE WEBSITE
1. Open the BankSystem_Frontend folder in VS Code.
2. Open index.html with the Live Server extension.
3. The usual address is http://127.0.0.1:5500.
4. Keep the backend terminal running while using the site.

CONNECTED FEATURES
- Create account and receive an account number
- Customer login with account number and PIN
- Account summary and details
- Deposit and withdraw
- Transfer between accounts
- Transaction history

NOTES
- Use Live Server; do not open index.html as a file:// URL.
- The API allows common local frontend origins on ports 5500 and 3000. If Live Server uses another port, add that origin to @CrossOrigin in BankController.java.
- Bank.java stores accounts in memory. All accounts and transactions are reset when the backend is stopped or restarted. No database is included because the request was to connect the existing frontend and backend only.
- This is a student demonstration project, not a production banking system. Do not enter real customer details, real PINs, or use real money.
