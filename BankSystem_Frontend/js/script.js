// BankSystem frontend connected to the Spring Boot REST API.
const API_BASE = "http://localhost:8080/api";
let currentAccountNumber = sessionStorage.getItem("banksystem_current_account");
let accountCache = null;

async function api(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: { "Content-Type": "application/json", ...(options.headers || {}) }
  });
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.detail || data.message || data.error || `Request failed (${response.status})`);
  return data;
}
function money(value) { return "₹" + Number(value).toFixed(2); }
function showMessage(elementId, message, type) {
  const el = document.getElementById(elementId);
  el.textContent = message;
  el.className = "message " + (type || "");
}
function navigate(page) {
  document.querySelectorAll(".page").forEach(section => section.classList.remove("active"));
  const target = document.getElementById(page + "Page");
  if (target) target.classList.add("active");
  window.scrollTo({ top: 0, behavior: "smooth" });
  if (page === "dashboard") renderDashboard();
}
document.querySelectorAll("[data-page]").forEach(button => {
  button.addEventListener("click", () => navigate(button.dataset.page));
});

document.getElementById("registerForm").addEventListener("submit", async event => {
  event.preventDefault();
  const name = document.getElementById("regName").value.trim();
  const address = document.getElementById("regAddress").value.trim();
  const phone = document.getElementById("regPhone").value.trim();
  const pin = document.getElementById("regPin").value.trim();
  const type = document.getElementById("regType").value;
  const openingBalance = Number(document.getElementById("regOpening").value);
  if (!/^\d{10}$/.test(phone)) return showMessage("registerMessage", "Phone number must contain exactly 10 digits.", "error");
  if (!/^\d{4}$/.test(pin)) return showMessage("registerMessage", "PIN must contain exactly 4 digits.", "error");
  if (!Number.isFinite(openingBalance) || openingBalance < 0) return showMessage("registerMessage", "Opening deposit cannot be negative.", "error");
  try {
    const result = await api("/accounts", { method: "POST", body: JSON.stringify({ name, address, phone, pin, type, openingBalance }) });
    showMessage("registerMessage", `Account created! Your account number is ${result.accountNumber}. Please save it and log in.`, "success");
    event.target.reset();
    document.getElementById("regOpening").value = "0";
  } catch (error) { showMessage("registerMessage", error.message, "error"); }
});

document.getElementById("loginForm").addEventListener("submit", async event => {
  event.preventDefault();
  const accountNumber = document.getElementById("loginAccount").value.trim();
  const pin = document.getElementById("loginPin").value.trim();
  try {
    accountCache = await api("/login", { method: "POST", body: JSON.stringify({ accountNumber, pin }) });
    currentAccountNumber = accountCache.accountNumber;
    sessionStorage.setItem("banksystem_current_account", currentAccountNumber);
    showMessage("loginMessage", "", "");
    navigate("dashboard");
    event.target.reset();
  } catch (error) { showMessage("loginMessage", error.message, "error"); }
});

document.getElementById("logoutBtn").addEventListener("click", () => {
  currentAccountNumber = null;
  accountCache = null;
  sessionStorage.removeItem("banksystem_current_account");
  navigate("home");
});

async function loadCurrentAccount() {
  if (!currentAccountNumber) throw new Error("Please log in again.");
  accountCache = await api(`/accounts/${encodeURIComponent(currentAccountNumber)}`);
  return accountCache;
}
async function renderDashboard() {
  if (!currentAccountNumber) { navigate("login"); return; }
  try {
    const account = await loadCurrentAccount();
    document.getElementById("customerName").textContent = account.name;
    document.getElementById("balanceValue").textContent = money(account.balance);
    document.getElementById("accountNumberValue").textContent = account.accountNumber;
    document.getElementById("phoneValue").textContent = account.phone;
    document.getElementById("customerAddress").textContent = account.address;
    document.getElementById("accountTypeLabel").textContent = account.type === "CURRENT" ? "Current Account" : "Savings Account";
    const list = document.getElementById("transactionList");
    const transactions = account.transactions || [];
    if (!transactions.length) list.innerHTML = '<p class="muted">No transactions yet.</p>';
    else list.innerHTML = [...transactions].reverse().map(t => {
      const incoming = t.type === "DEPOSIT" || t.type === "TRANSFER_IN";
      const sign = incoming ? "+" : "−";
      return `<div class="transaction-row"><div><strong>${escapeHtml(t.type.replaceAll("_", " "))}</strong><small>Balance after: ${money(t.balanceAfter)}</small></div><div class="${incoming ? "amount-in" : "amount-out"}">${sign}${money(t.amount)}</div></div>`;
    }).join("");
  } catch (error) {
    sessionStorage.removeItem("banksystem_current_account");
    currentAccountNumber = null;
    accountCache = null;
    showMessage("loginMessage", error.message, "error");
    navigate("login");
  }
}
function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, char => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#039;" }[char]));
}

document.querySelectorAll("[data-operation]").forEach(button => {
  button.addEventListener("click", () => showOperation(button.dataset.operation));
});
function showOperation(operation) {
  const area = document.getElementById("operationArea");
  if (!currentAccountNumber) return navigate("login");
  if (operation === "details") {
    loadCurrentAccount().then(account => {
      area.innerHTML = `<h4>Account details</h4><p class="muted">Name: ${escapeHtml(account.name)}<br>Address: ${escapeHtml(account.address)}<br>Phone: ${escapeHtml(account.phone)}<br>Account type: ${escapeHtml(account.type)}</p>`;
    }).catch(error => area.textContent = error.message);
    return;
  }
  if (operation === "transfer") {
    area.innerHTML = `<h4>Transfer money</h4><form id="operationForm"><label>Receiver account number<input id="receiverAccount" inputmode="numeric" required></label><label>Amount (₹)<input id="operationAmount" type="number" min="0.01" step="0.01" required></label><button class="btn primary" type="submit">Transfer</button><p id="operationMessage" class="message"></p></form>`;
  } else {
    const title = operation === "deposit" ? "Deposit money" : "Withdraw money";
    area.innerHTML = `<h4>${title}</h4><form id="operationForm"><label>Amount (₹)<input id="operationAmount" type="number" min="0.01" step="0.01" required></label><button class="btn primary" type="submit">Confirm ${operation}</button><p id="operationMessage" class="message"></p></form>`;
  }
  document.getElementById("operationForm").addEventListener("submit", event => {
    event.preventDefault();
    processOperation(operation);
  });
}
async function processOperation(operation) {
  const amount = Number(document.getElementById("operationAmount").value);
  const message = document.getElementById("operationMessage");
  if (!Number.isFinite(amount) || amount <= 0) {
    message.textContent = "Enter an amount greater than zero.";
    message.className = "message error";
    return;
  }
  try {
    let updated;
    const path = `/accounts/${encodeURIComponent(currentAccountNumber)}`;
    if (operation === "deposit") updated = await api(`${path}/deposit`, { method: "POST", body: JSON.stringify({ amount }) });
    else if (operation === "withdraw") updated = await api(`${path}/withdraw`, { method: "POST", body: JSON.stringify({ amount }) });
    else updated = await api(`${path}/transfer`, { method: "POST", body: JSON.stringify({
      receiverAccountNumber: document.getElementById("receiverAccount").value.trim(), amount
    }) });
    accountCache = updated;
    await renderDashboard();
    document.getElementById("operationArea").innerHTML = '<p class="message success">Transaction completed successfully.</p>';
  } catch (error) {
    message.textContent = error.message;
    message.className = "message error";
  }
}

// Existing session is refreshed from the backend when the dashboard is opened.
if (currentAccountNumber) renderDashboard();
