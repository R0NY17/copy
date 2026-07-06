const API_BASE = "/api/user-access";

const SIGNUP_SUCCESS_MESSAGE_KEY = "bottledrop.signupSuccessMessage";
const LOGIN_INFO_MESSAGE_KEY = "bottledrop.loginInfoMessage";
const PROFILE_MESSAGE_KEY = "bottledrop.profileMessage";
const ACCESS_DENIED_MESSAGE_KEY = "bottledrop.accessDeniedMessage";

const ADMIN_ROLE = "ADMIN";

const ADMIN_ONLY_PAGES = new Set([
  "dashboard",
  "users",
  "user-form",
  "access-check"
]);

const ROLE_LABELS = {
  ADMIN: "Admin",
  VISITOR: "Visitor",
  PLANNER: "Planner",
  BARTENDER: "Bartender",
  WAREHOUSE_STAFF: "Warehouse Staff"
};

const ROLE_DESCRIPTIONS = {
  ADMIN: "Admins can access the User Access Service dashboard, user lookup, and access validation pages.",
  VISITOR: "Visitors can view their own profile and use visitor-facing platform features.",
  PLANNER: "Planners can coordinate the event and access planning-related platform functions.",
  BARTENDER: "Bartenders can access bar and sales related platform functions.",
  WAREHOUSE_STAFF: "Warehouse staff can access warehouse and supply related platform functions."
};

const ROLE_PERMISSIONS = {
  ADMIN: [
    "Access User Access Service dashboard",
    "Use user lookup",
    "Use access check",
    "Validate user access workflows"
  ],
  VISITOR: [
    "View own profile",
    "Use visitor-facing platform features"
  ],
  PLANNER: [
    "Access planning functions",
    "Coordinate platform setup"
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
  updateNavigationForRole();

  initializeSignupPage();
  initializeLoginPage();
  initializeAccessDeniedPage();

  if (!guardAdminOnlyPage()) {
    return;
  }

  initializeAccessCheckPage();
  initializeUserLookupPage();
  initializeProfilePage();
  initializeDashboardPage();
});

function getCurrentPage() {
  return document.body.dataset.page || "";
}

function isAdmin(user) {
  return user && user.role === ADMIN_ROLE;
}

function guardAdminOnlyPage() {
  const page = getCurrentPage();

  if (!ADMIN_ONLY_PAGES.has(page)) {
    return true;
  }

  const currentUser = getCurrentUser();

  if (!currentUser) {
    sessionStorage.setItem(
      LOGIN_INFO_MESSAGE_KEY,
      "Please log in first. Only Admin users can access User Access Service management pages."
    );

    window.location.href = "login.html";
    return false;
  }

  if (!isAdmin(currentUser)) {
    sessionStorage.setItem(
      ACCESS_DENIED_MESSAGE_KEY,
      `Access denied. Your role is ${formatRole(currentUser.role)}. Only Admin users can access this User Access Service page.`
    );

    window.location.href = "access-denied.html";
    return false;
  }

  return true;
}

function getFileNameFromHref(href) {
  if (!href) {
    return "";
  }

  try {
    const url = new URL(href, window.location.origin);
    return url.pathname.split("/").pop();
  } catch {
    return href.replace(/^\//, "");
  }
}

function updateNavigationForRole() {
  const currentUser = getCurrentUser();
  const admin = isAdmin(currentUser);

  const adminOnlyFiles = new Set([
    "dashboard.html",
    "users.html",
    "user-form.html",
    "access-check.html"
  ]);

  document.querySelectorAll("a.nav-link").forEach(link => {
    const href = link.getAttribute("href") || "";
    const fileName = getFileNameFromHref(href);
    const listItem = link.closest("li");

    if (!listItem) {
      return;
    }

    if (adminOnlyFiles.has(fileName)) {
      listItem.hidden = !admin;
    }
  });
}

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
  updateNavigationForRole();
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

  banner.textContent = `${currentUser.fullName || currentUser.email || "Logged-in user"} · ${formatRole(currentUser.role)}`;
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

function showPageNotice(message, isError = false) {
  if (!message) {
    return;
  }

  const pageContent = document.querySelector(".page-content") || document.querySelector("main") || document.body;

  const notice = document.createElement("output");
  notice.className = "status-message";
  notice.setAttribute("aria-live", "polite");
  notice.textContent = message;
  notice.classList.toggle("error", isError);

  pageContent.prepend(notice);
}

async function readResponse(response) {
  const contentType = response.headers.get("content-type");

  if (contentType && contentType.includes("application/json")) {
    return response.json();
  }

  return response.text();
}

function buildHeaders(includeJsonContentType = false) {
  const headers = {};

  if (includeJsonContentType) {
    headers["Content-Type"] = "application/json";
  }

  const currentUser = getCurrentUser();

  if (currentUser && currentUser.userId) {
    headers["X-Actor-User-Id"] = currentUser.userId;
  }

  return headers;
}

async function apiGet(path) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: buildHeaders(false)
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(extractErrorMessage(data));
  }

  return data;
}

async function apiSend(path, method, body) {
  const response = await fetch(`${API_BASE}${path}`, {
    method,
    headers: buildHeaders(true),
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

function ensureRoleOption(selectElement, value, label) {
  if (!selectElement) {
    return;
  }

  const existingOption = selectElement.querySelector(`option[value="${value}"]`);

  if (existingOption) {
    existingOption.textContent = label;
    return;
  }

  const option = document.createElement("option");
  option.value = value;
  option.textContent = label;
  selectElement.appendChild(option);
}

function ensureSignupRoleOptions(requestedRoleSelect) {
  ensureRoleOption(requestedRoleSelect, "ADMIN", "Admin");
  ensureRoleOption(requestedRoleSelect, "PLANNER", "Planner");
  ensureRoleOption(requestedRoleSelect, "BARTENDER", "Bartender");
  ensureRoleOption(requestedRoleSelect, "WAREHOUSE_STAFF", "Warehouse Staff");
}

function ensureAccessRoleOptions(requiredRoleSelect) {
  if (!requiredRoleSelect) {
    return;
  }

  Object.entries(ROLE_LABELS).forEach(([value, label]) => {
    ensureRoleOption(requiredRoleSelect, value, label);
  });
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

  ensureSignupRoleOptions(requestedRoleSelect);

  function updateStaffFields() {
    const isVisitor = visitorSelect.value === "true";

    staffFields.hidden = isVisitor;
    staffFields.setAttribute("aria-hidden", String(isVisitor));

    registrationCodeInput.required = !isVisitor;
    requestedRoleSelect.required = !isVisitor;

    registrationCodeInput.disabled = isVisitor;
    requestedRoleSelect.disabled = isVisitor;

    if (isVisitor) {
      registrationCodeInput.value = "";
      requestedRoleSelect.value = "PLANNER";
    }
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

    const phoneInput = document.getElementById("phone");
    const phone = phoneInput ? phoneInput.value.trim() : "";

    if (phone && !/^\d{1,10}$/.test(phone)) {
      showMessage("signupMessage", "Phone number must contain only digits and must be less than 11 digits.", true);
      return;
    }

    const isVisitor = visitorSelect.value === "true";

    const requestBody = {
      fullName: document.getElementById("fullName").value,
      email: document.getElementById("email").value,
      phone,
      password,
      visitor: isVisitor
    };

    if (!isVisitor) {
      requestBody.requestedRole = requestedRoleSelect.value;
      requestBody.registrationCode = registrationCodeInput.value;
    }

    try {
      const createdUser = await apiSend("/users", "POST", requestBody);

      sessionStorage.setItem(
        SIGNUP_SUCCESS_MESSAGE_KEY,
        `Account created successfully. Assigned role: ${formatRole(createdUser.role)}. Please log in.`
      );

      window.location.href = "login.html";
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

  const signupSuccessMessage = sessionStorage.getItem(SIGNUP_SUCCESS_MESSAGE_KEY);
  const loginInfoMessage = sessionStorage.getItem(LOGIN_INFO_MESSAGE_KEY);
  const loginMessages = [signupSuccessMessage, loginInfoMessage].filter(Boolean);

  if (loginMessages.length > 0) {
    showMessage("loginMessage", loginMessages.join(" "), false);
    sessionStorage.removeItem(SIGNUP_SUCCESS_MESSAGE_KEY);
    sessionStorage.removeItem(LOGIN_INFO_MESSAGE_KEY);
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

      sessionStorage.setItem(
        PROFILE_MESSAGE_KEY,
        `Login successful. Role: ${formatRole(loginResult.role)}.`
      );

      window.location.href = "profile.html";
    } catch (error) {
      showMessage("loginMessage", `Login failed: ${error.message}`, true);
    }
  });
}

function initializeAccessDeniedPage() {
  if (!document.body.matches("[data-page='access-denied']")) {
    return;
  }

  const message = sessionStorage.getItem(ACCESS_DENIED_MESSAGE_KEY);

  if (message) {
    showPageNotice(message, true);
    sessionStorage.removeItem(ACCESS_DENIED_MESSAGE_KEY);
  }
}

function initializeAccessCheckPage() {
  const form = document.getElementById("accessCheckForm");

  if (!form) {
    return;
  }

  const requiredRoleSelect = document.getElementById("requiredRole");
  ensureAccessRoleOptions(requiredRoleSelect);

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
    <strong class="badge ${decision.allowed ? "badge-success" : "badge-danger"}">${escapeHtml(allowedText)}</strong>
    <p><strong>User ID:</strong> ${escapeHtml(decision.userId || "-")}</p>
    <p><strong>Actual role:</strong> ${escapeHtml(roleText)}</p>
    <p><strong>Required role:</strong> ${escapeHtml(requiredRoleText)}</p>
    <p><strong>Status:</strong> ${escapeHtml(formatStatus(decision.accountStatus))}</p>
    <p><strong>Reason:</strong> ${escapeHtml(decision.reason || "-")}</p>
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
    <p><strong>User ID:</strong> ${escapeHtml(user.userId || "-")}</p>
    <p><strong>Name:</strong> ${escapeHtml(user.fullName || "-")}</p>
    <p><strong>Email:</strong> ${escapeHtml(user.email || "-")}</p>
    <p><strong>Phone:</strong> ${escapeHtml(user.phone || "-")}</p>
    <p><strong>Role:</strong> ${escapeHtml(formatRole(user.role))}</p>
    <p><strong>Status:</strong> ${escapeHtml(formatStatus(user.accountStatus))}</p>
    <p><strong>Created at:</strong> ${escapeHtml(user.createdAt || "-")}</p>
  `;
}

function initializeProfilePage() {
  if (!document.body.matches("[data-page='profile']")) {
    return;
  }

  const profileMessage = sessionStorage.getItem(PROFILE_MESSAGE_KEY);

  if (profileMessage) {
    showPageNotice(profileMessage, false);
    sessionStorage.removeItem(PROFILE_MESSAGE_KEY);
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
  setText("profilePhone", currentUser.phone || "-");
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

function escapeHtml(value) {
  return String(value)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#039;");
}