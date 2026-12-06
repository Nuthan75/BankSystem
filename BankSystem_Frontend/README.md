# BankSystem Frontend

This folder contains an HTML, CSS and JavaScript frontend preview for the existing Java BankSystem project.

## Run it
1. Extract the ZIP file.
2. Open the `BankSystem_Frontend` folder in Visual Studio Code.
3. Open `index.html` in a browser (or use the VS Code Live Server extension).
4. Create a sample account, then log in using the generated account number and your 4-digit PIN.

## Files
- `index.html` — page structure
- `css/style.css` — styling and responsive layout
- `js/script.js` — form validation and demo interactions

## Important
This is a frontend-only demonstration. It stores sample account information in the browser's localStorage. It does NOT call or connect to your Java classes, and it must NOT be used for real banking or real customer data.

To connect it to your existing Java backend later, the Java application needs to expose API endpoints (for example using a Java web framework). Keep your existing Java banking logic as the starting point.
