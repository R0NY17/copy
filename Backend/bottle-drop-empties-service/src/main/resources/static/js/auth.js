
const CONFIG = { apiBaseUrl: "" };
const AUTH_KEY = "bottleDropAuth";

function getAuthData() {
  const value = localStorage.getItem(AUTH_KEY);
  return value ? JSON.parse(value) : null;
}

function authHeaders(json = false) {
  const authData = getAuthData();

  if (!authData || !authData.userId) {
    throw new Error("Please log in first.");
  }

  const headers = {
    "X-User-Id": authData.userId
  };

  if (json) {
    headers["Content-Type"] = "application/json";
  }

  return headers;
}

async function fetchWithAuth(url, options = {}) {
  options.headers = {
    ...(options.headers || {}),
    ...authHeaders(false)
  };

  const response = await fetch(url, options);

  if (response.status === 401 || response.status === 403) {
    performLogout(false);
    showNotification("Session expired or unauthorized.", true);
    throw new Error("Unauthorized");
  }

  return response;
}

function toggleAuthView(view) {
  if (view === "signup") {
    document.getElementById("login-form").classList.add("hidden");
    document.getElementById("signup-form").classList.remove("hidden");
    document.getElementById("auth-title").innerText = "Create Account";
  } else {
    document.getElementById("signup-form").classList.add("hidden");
    document.getElementById("login-form").classList.remove("hidden");
    document.getElementById("auth-title").innerText = "Sign In";
  }
}

async function performLogin() {
  const email = document.getElementById("loginEmail").value.trim();
  const password = document.getElementById("loginPassword").value;

  if (!email || !password) {
    showNotification("Please enter email and password.", true);
    return;
  }

  try {
    const response = await fetch(CONFIG.apiBaseUrl + "/api/auth/login", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, password })
    });

    const data = await response.json();

    if (response.ok && data.authenticated) {
      localStorage.setItem(AUTH_KEY, JSON.stringify(data));
      showNotification("Welcome back!");
      checkAuthAndLoad();
    } else {
      showNotification(data.message || "Invalid credentials.", true);
    }
  } catch (error) {
    showNotification("Login failed: " + error.message, true);
  }
}

async function performSignup() {
  const fullName = document.getElementById("signupName").value.trim();
  const email = document.getElementById("signupEmail").value.trim();
  const password = document.getElementById("signupPassword").value;
  const requestedRole = document.getElementById("signupRole").value;

  if (!fullName || !email || !password) {
    showNotification("Please fill all fields.", true);
    return;
  }

  try {
    const response = await fetch(CONFIG.apiBaseUrl + "/api/auth/register", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        fullName,
        email,
        password,
        visitor: requestedRole === "VISITOR",
        requestedRole,
        registrationCode: ""
      })
    });

    if (response.ok) {
      showNotification("Account created. Please log in.");
      toggleAuthView("login");
      document.getElementById("loginEmail").value = email;
      document.getElementById("loginPassword").value = "";
    } else {
      const error = await response.text();
      showNotification("Registration failed: " + error, true);
    }
  } catch (error) {
    showNotification("Registration failed: " + error.message, true);
  }
}

function performLogout(showToast = true) {
  localStorage.removeItem(AUTH_KEY);
  document.getElementById("app-container").classList.add("hidden");
  document.getElementById("auth-container").classList.remove("hidden");
  document.getElementById("loginPassword").value = "";

  if (showToast) {
    showNotification("You have been logged out.");
  }
}

function checkAuthAndLoad() {
  const authData = getAuthData();

  if (authData) {
    document.getElementById("auth-container").classList.add("hidden");
    document.getElementById("app-container").classList.remove("hidden");
    document.getElementById("session-label").innerText = `${authData.email || authData.userId} · ${authData.role || "USER"}`;
    refreshData();
  } else {
    document.getElementById("app-container").classList.add("hidden");
    document.getElementById("auth-container").classList.remove("hidden");
  }
}
