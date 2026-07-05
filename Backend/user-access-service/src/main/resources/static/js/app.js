const API_BASE = "/api/user-access";

const ROLE_LABELS = {
  VISITOR: "Visitor",
  PLANNER: "Planner",
  BARTENDER: "Bartender",
  WAREHOUSE_STAFF: "Warehouse Staff"
};

const ROLE_DESCRIPTIONS = {
  VISITOR: "Visitors can view their own profile and use visitor-facing platform features.",
  PLANNER: "Planners can coordinate the event and access planning-related platform functions.",
  BARTENDER: "Bartenders can access bar and sales related platform functions.",
  WAREHOUSE_STAFF: "Warehouse staff can access warehouse and supply related platform functions."
};

const ROLE_PERMISSIONS = {
  VISITOR: [
    "View own profile",
    "Use visitor-facing platform features"
  ],
  PLANNER: [
    "Access planning functions",
    "Coordinate platform setup",
    "Validate access for operational workflows"
  ],
  BARTENDER: [
    "Access bar service",
    "Work with bar and sales operations"
  ],
  WAREHOUSE_STAFF: [
    "Access warehouse service",
    "Work with warehouse and supply operations"
  ]
};

document.addEventListener("DOMContentLoaded", () => {
  updateCurrentUserBanner();
  initializeSignupPage();
  initializeLoginPage();
  initializeAccessCheckPage();
  initializeUserLookupPage();
  initializeProfilePage();
  initializeDashboardPage();
});

function getCurrentUser() {
  const rawUser = localStorage.getItem("bottledrop.currentUser");

  if (!rawUser) {
    return null;
  }

  try {
    return JSON.parse(rawUser);
  } catch {
    localStorage.removeItem("bottledrop.currentUser");
    return null;
  }
}

function setCurrentUser(user) {
  localStorage.setItem("bottledrop.currentUser", JSON.stringify(user));
  rememberRecentUser(user);
  updateCurrentUserBanner();
}

function rememberRecentUser(user) {
  if (!user || !user.userId) {
    return;
  }

  const recentUsers = getRecentUsers();
  const filteredUsers = recentUsers.filter(existingUser => existingUser.userId !== user.userId);
  filteredUsers.unshift(user);

  localStorage.setItem("bottledrop.recentUsers", JSON.stringify(filteredUsers.slice(0, 8)));
}

function getRecentUsers() {
  const rawUsers = localStorage.getItem("bottledrop.recentUsers");

  if (!rawUsers) {
    return [];
  }

  try {
    return JSON.parse(rawUsers);
  } catch {
    localStorage.removeItem("bottledrop.recentUsers");
    return [];
  }
}

function updateCurrentUserBanner() {
  const banner = document.getElementById("currentUserBanner");

  if (!banner) {
    return;
  }

  const currentUser = getCurrentUser();

  if (!currentUser) {
    banner.textContent = "No user logged in";
    return;
  }

  banner.textContent = `${currentUser.fullName || currentUser.email} · ${formatRole(currentUser.role)}`;
}

function formatRole(role) {
  return ROLE_LABELS[role] || role || "-";
}

function formatStatus(status) {
  return status || "-";
}

function setOutput(element, data) {
  if (!element) {
    return;
  }

  if (typeof data === "string") {
    element.textContent = data;
    return;
  }

  element.textContent = JSON.stringify(data, null, 2);
}

function showMessage(elementId, message, isError = false) {
  const element = document.getElementById(elementId);

  if (!element) {
    return;
  }

  element.textContent = message;
  element.classList.toggle("error", isError);
}

async function readResponse(response) {
  const contentType = response.headers.get("content-type");

  if (contentType && contentType.includes("application/json")) {
    return response.json();
  }

  return response.text();
}

async function apiGet(path) {
  const response = await fetch(`${API_BASE}${path}`);
  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(extractErrorMessage(data));
  }

  return data;
}

async function apiSend(path, method, body) {
  const response = await fetch(`${API_BASE}${path}`, {
    method,
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(body)
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(extractErrorMessage(data));
  }

  return data;
}

function extractErrorMessage(data) {
  if (!data) {
    return "Request failed.";
  }

  if (typeof data === "string") {
    return data;
  }

  return data.message || data.error || JSON.stringify(data);
}

function initializeSignupPage() {
  const form = document.getElementById("signupForm");

  if (!form) {
    return;
  }

  const visitorSelect = document.getElementById("visitor");
  const staffFields = document.getElementById("staffSignupFields");
  const registrationCodeInput = document.getElementById("registrationCode");
  const requestedRoleSelect = document.getElementById("requestedRole");

  function updateStaffFields() {
    const isVisitor = visitorSelect.value === "true";

    staffFields.hidden = isVisitor;
    staffFields.setAttribute("aria-hidden", String(isVisitor));

    registrationCodeInput.required = !isVisitor;
    requestedRoleSelect.required = !isVisitor;
  }

  visitorSelect.addEventListener("change", updateStaffFields);
  updateStaffFields();

  form.addEventListener("submit", async event => {
    event.preventDefault();

    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;

    if (password !== confirmPassword) {
      showMessage("signupMessage", "Passwords do not match.", true);
      return;
    }

    const isVisitor = visitorSelect.value === "true";

    const requestBody = {
      fullName: document.getElementById("fullName").value,
      email: document.getElementById("email").value,
      password,
      visitor: isVisitor
    };

    if (!isVisitor) {
      requestBody.requestedRole = requestedRoleSelect.value;
      requestBody.registrationCode = registrationCodeInput.value;
    }

    try {
      const createdUser = await apiSend("/users", "POST", requestBody);
      setCurrentUser(createdUser);

      showMessage(
        "signupMessage",
        `Account created successfully. Assigned role: ${formatRole(createdUser.role)}. User ID: ${createdUser.userId}`,
        false
      );

      const accessUserId = document.getElementById("accessUserId");

      if (accessUserId) {
        accessUserId.value = createdUser.userId;
      }
    } catch (error) {
      showMessage("signupMessage", `Signup failed: ${error.message}`, true);
    }
  });
}

function initializeLoginPage() {
  const form = document.getElementById("loginForm");

  if (!form) {
    return;
  }

  document.querySelectorAll("[data-demo-email]").forEach(button => {
    button.addEventListener("click", () => {
      document.getElementById("email").value = button.dataset.demoEmail;
      document.getElementById("password").value = button.dataset.demoPassword;
    });
  });

  form.addEventListener("submit", async event => {
    event.preventDefault();

    const requestBody = {
      email: document.getElementById("email").value,
      password: document.getElementById("password").value
    };

    try {
      const loginResult = await apiSend("/login", "POST", requestBody);

      if (!loginResult.authenticated) {
        showMessage("loginMessage", loginResult.message || "Login failed.", true);
        return;
      }

      setCurrentUser(loginResult);

      showMessage(
        "loginMessage",
        `Login successful. Role: ${formatRole(loginResult.role)}. User ID: ${loginResult.userId}`,
        false
      );
    } catch (error) {
      showMessage("loginMessage", `Login failed: ${error.message}`, true);
    }
  });
}

function initializeAccessCheckPage() {
  const form = document.getElementById("accessCheckForm");

  if (!form) {
    return;
  }

  const currentUser = getCurrentUser();
  const accessUserIdInput = document.getElementById("accessUserId");

  if (currentUser && currentUser.userId && accessUserIdInput) {
    accessUserIdInput.value = currentUser.userId;
  }

  form.addEventListener("submit", async event => {
    event.preventDefault();

    const requestBody = {
      userId: document.getElementById("accessUserId").value,
      requiredRole: document.getElementById("requiredRole").value
    };

    try {
      const decision = await apiSend("/access/validate", "POST", requestBody);
      renderAccessDecision(decision);
    } catch (error) {
      const result = document.getElementById("accessResult");
      setOutput(result, `Access check failed: ${error.message}`);
    }
  });
}

function renderAccessDecision(decision) {
  const result = document.getElementById("accessResult");

  if (!result) {
    return;
  }

  const allowedText = decision.allowed ? "Access granted" : "Access denied";
  const roleText = formatRole(decision.actualRole || decision.role);
  const requiredRoleText = formatRole(decision.requiredRole);

  result.innerHTML = `
    <strong class="badge ${decision.allowed ? "badge-success" : "badge-danger"}">${allowedText}</strong>
    <p><strong>User ID:</strong> ${decision.userId || "-"}</p>
    <p><strong>Actual role:</strong> ${roleText}</p>
    <p><strong>Required role:</strong> ${requiredRoleText}</p>
    <p><strong>Status:</strong> ${formatStatus(decision.accountStatus)}</p>
    <p><strong>Reason:</strong> ${decision.reason || "-"}</p>
  `;
}

function initializeUserLookupPage() {
  const form = document.getElementById("lookupUserForm");

  if (!form) {
    return;
  }

  const currentUser = getCurrentUser();
  const lookupInput = document.getElementById("lookupUserId");

  if (currentUser && currentUser.userId && lookupInput) {
    lookupInput.value = currentUser.userId;
  }

  form.addEventListener("submit", async event => {
    event.preventDefault();

    const userId = document.getElementById("lookupUserId").value;

    try {
      const user = await apiGet(`/users/${userId}`);
      rememberRecentUser(user);
      renderUserLookup(user);
    } catch (error) {
      setOutput(document.getElementById("userLookupResult"), `User lookup failed: ${error.message}`);
    }
  });
}

function renderUserLookup(user) {
  const result = document.getElementById("userLookupResult");

  if (!result) {
    return;
  }

  result.innerHTML = `
    <strong class="badge badge-neutral">User found</strong>
    <p><strong>User ID:</strong> ${user.userId || "-"}</p>
    <p><strong>Name:</strong> ${user.fullName || "-"}</p>
    <p><strong>Email:</strong> ${user.email || "-"}</p>
    <p><strong>Role:</strong> ${formatRole(user.role)}</p>
    <p><strong>Status:</strong> ${formatStatus(user.accountStatus)}</p>
    <p><strong>Created at:</strong> ${user.createdAt || "-"}</p>
  `;
}

function initializeProfilePage() {
  if (!document.body.matches("[data-page='profile']")) {
    return;
  }

  const currentUser = getCurrentUser();

  if (!currentUser) {
    setText("profileName", "No user logged in");
    setText("profileEmail", "Please login first.");
    setText("profileId", "-");
    setText("profileRole", "-");
    setText("profileStatus", "-");
    setText("profilePhone", "-");
    setText("profileCreatedAt", "-");
    setText("roleDescription", "No active user session.");
    renderPermissions([]);
    return;
  }

  setText("profileName", currentUser.fullName || "User");
  setText("profileEmail", currentUser.email || "-");
  setText("profileId", currentUser.userId || "-");
  setText("profileRole", formatRole(currentUser.role));
  setText("profileStatus", formatStatus(currentUser.accountStatus));
  setText("profilePhone", "-");
  setText("profileCreatedAt", currentUser.createdAt || "-");
  setText("roleDescription", ROLE_DESCRIPTIONS[currentUser.role] || "Role description unavailable.");

  renderPermissions(ROLE_PERMISSIONS[currentUser.role] || []);
}

function renderPermissions(permissions) {
  const list = document.getElementById("permissionList");

  if (!list) {
    return;
  }

  list.innerHTML = "";

  if (permissions.length === 0) {
    const item = document.createElement("li");
    item.textContent = "No permissions available.";
    list.appendChild(item);
    return;
  }

  permissions.forEach(permission => {
    const item = document.createElement("li");
    item.textContent = permission;
    list.appendChild(item);
  });
}

function initializeDashboardPage() {
  if (!document.body.matches("[data-page='dashboard']")) {
    return;
  }

  const recentUsers = getRecentUsers();
  const currentUser = getCurrentUser();

  setText("totalUsers", String(recentUsers.length));
  setText("activeUsers", String(recentUsers.filter(user => user.accountStatus === "ACTIVE").length));
  setText("staffUsers", String(recentUsers.filter(user => user.role && user.role !== "VISITOR").length));
  setText("currentRole", currentUser ? formatRole(currentUser.role) : "-");

  const recentUsersList = document.getElementById("recentUsers");

  if (!recentUsersList) {
    return;
  }

  recentUsersList.innerHTML = "";

  if (recentUsers.length === 0) {
    const item = document.createElement("li");
    item.textContent = "No recent accounts yet. Create one from the signup page.";
    recentUsersList.appendChild(item);
    return;
  }

  recentUsers.forEach(user => {
    const item = document.createElement("li");
    item.textContent = `${user.fullName || user.email} — ${formatRole(user.role)} — ${user.userId}`;
    recentUsersList.appendChild(item);
  });
}

function setText(id, value) {
  const element = document.getElementById(id);

  if (element) {
    element.textContent = value;
  }
}