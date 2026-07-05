const STORAGE_KEYS = {
  users: 'bottledrop.userAccess.users',
  currentUser: 'bottledrop.userAccess.currentUser'
};

const ROLES = {
  VISITOR: {
    label: 'Visitor',
    description: 'Can maintain a personal account and access visitor-facing platform features.',
    permissions: ['View own profile', 'Update own contact details', 'Use visitor platform features']
  },
  PLANNER: {
    label: 'Planner',
    description: 'Can manage user accounts and assign platform roles for event operations.',
    permissions: ['Create staff accounts', 'Assign roles', 'Activate or deactivate users', 'Access user management']
  },
  WAREHOUSE_ASSISTANT: {
    label: 'Warehouse Assistant',
    description: 'Can authenticate for warehouse-related tasks handled by the Warehouse & Supply service.',
    permissions: ['Access warehouse service', 'View own profile', 'Update own contact details']
  },
  BARTENDER: {
    label: 'Bartender',
    description: 'Can authenticate for bar and sales tasks handled by the Bar & Sales service.',
    permissions: ['Access bar service', 'View own profile', 'Update own contact details']
  },
  BOTTLE_DROP_STAFF: {
    label: 'Bottle Drop Staff',
    description: 'Can authenticate for empty bottle collection tasks handled by the Bottle Drop service.',
    permissions: ['Access bottle drop service', 'View own profile', 'Update own contact details']
  }
};

const DEFAULT_USERS = [
  {
    id: 'U-1001',
    fullName: 'Priya Mehta',
    email: 'priya.planner@bottledrop.local',
    role: 'PLANNER',
    status: 'ACTIVE',
    phone: '+49 170 100 100',
    createdAt: '2026-06-20'
  },
  {
    id: 'U-1002',
    fullName: 'Anjali Visitor',
    email: 'visitor@bottledrop.local',
    role: 'VISITOR',
    status: 'ACTIVE',
    phone: '+49 170 200 200',
    createdAt: '2026-06-22'
  },
  {
    id: 'U-1003',
    fullName: 'Max Keller',
    email: 'max.bartender@bottledrop.local',
    role: 'BARTENDER',
    status: 'ACTIVE',
    phone: '+49 170 300 300',
    createdAt: '2026-06-24'
  },
  {
    id: 'U-1004',
    fullName: 'Lena Weiss',
    email: 'lena.warehouse@bottledrop.local',
    role: 'WAREHOUSE_ASSISTANT',
    status: 'INACTIVE',
    phone: '+49 170 400 400',
    createdAt: '2026-06-25'
  }
];

function loadUsers() {
  const storedUsers = localStorage.getItem(STORAGE_KEYS.users);
  if (!storedUsers) {
    localStorage.setItem(STORAGE_KEYS.users, JSON.stringify(DEFAULT_USERS));
    return DEFAULT_USERS;
  }
  return JSON.parse(storedUsers);
}

function saveUsers(users) {
  localStorage.setItem(STORAGE_KEYS.users, JSON.stringify(users));
}

function getCurrentUser() {
  const storedUser = localStorage.getItem(STORAGE_KEYS.currentUser);
  if (storedUser) {
    return JSON.parse(storedUser);
  }
  const planner = loadUsers().find((user) => user.role === 'PLANNER');
  localStorage.setItem(STORAGE_KEYS.currentUser, JSON.stringify(planner));
  return planner;
}

function setCurrentUser(user) {
  localStorage.setItem(STORAGE_KEYS.currentUser, JSON.stringify(user));
}

function getRoleLabel(role) {
  return ROLES[role]?.label || role;
}

function getStatusBadge(status) {
  return status === 'ACTIVE'
    ? '<span class="badge badge-success">Active</span>'
    : '<span class="badge badge-warning">Inactive</span>';
}

function getRoleBadge(role) {
  return `<span class="badge badge-neutral">${getRoleLabel(role)}</span>`;
}

function setMessage(elementId, message, state = '') {
  const messageElement = document.getElementById(elementId);
  if (!messageElement) return;
  messageElement.textContent = message;
  messageElement.dataset.state = state;
}

function generateUserId() {
  const number = Math.floor(1000 + Math.random() * 9000);
  return `U-${number}`;
}

function getToday() {
  return new Date().toISOString().slice(0, 10);
}

function getQueryParam(name) {
  return new URLSearchParams(window.location.search).get(name);
}

function protectPlannerPage() {
  const currentUser = getCurrentUser();
  if (currentUser.role !== 'PLANNER') {
    window.location.href = 'access-denied.html';
    return false;
  }
  return true;
}

function setupDashboard() {
  const users = loadUsers();
  const currentUser = getCurrentUser();
  const activeUsers = users.filter((user) => user.status === 'ACTIVE').length;
  const staffUsers = users.filter((user) => user.role !== 'VISITOR').length;

  document.getElementById('totalUsers').textContent = users.length;
  document.getElementById('activeUsers').textContent = activeUsers;
  document.getElementById('staffUsers').textContent = staffUsers;
  document.getElementById('currentRole').textContent = getRoleLabel(currentUser.role);

  const recentList = document.getElementById('recentUsers');
  recentList.innerHTML = users.slice(-4).reverse().map((user) => `
    <li>
      <span class="user-name">${user.fullName}</span>
      <span class="user-email">${user.email} · ${getRoleLabel(user.role)} · ${user.status}</span>
    </li>
  `).join('');
}

function setupSignup() {
  const form = document.getElementById('signupForm');
  form.addEventListener('submit', (event) => {
    event.preventDefault();
    const formData = new FormData(form);
    const password = formData.get('password');
    const confirmPassword = formData.get('confirmPassword');

    if (password !== confirmPassword) {
      setMessage('signupMessage', 'Password and confirmation password do not match.', 'error');
      return;
    }

    const users = loadUsers();
    const email = formData.get('email').trim().toLowerCase();

    if (users.some((user) => user.email.toLowerCase() === email)) {
      setMessage('signupMessage', 'An account with this email already exists.', 'error');
      return;
    }

    const newUser = {
      id: generateUserId(),
      fullName: formData.get('fullName').trim(),
      email,
      phone: formData.get('phone').trim(),
      role: 'VISITOR',
      status: 'ACTIVE',
      createdAt: getToday()
    };

    users.push(newUser);
    saveUsers(users);
    setCurrentUser(newUser);
    setMessage('signupMessage', 'Visitor account created. You can open My Profile now.', 'success');
    form.reset();
  });
}

function setupLogin() {
  const form = document.getElementById('loginForm');
  const demoButtons = document.querySelectorAll('[data-demo-role]');

  form.addEventListener('submit', (event) => {
    event.preventDefault();
    const formData = new FormData(form);
    const email = formData.get('email').trim().toLowerCase();
    const user = loadUsers().find((candidate) => candidate.email.toLowerCase() === email);

    if (!user) {
      setMessage('loginMessage', 'No demo account found for this email.', 'error');
      return;
    }

    if (user.status !== 'ACTIVE') {
      setMessage('loginMessage', 'This account is inactive. A planner must reactivate it first.', 'error');
      return;
    }

    setCurrentUser(user);
    setMessage('loginMessage', `Logged in as ${user.fullName}. Open My Profile to continue.`, 'success');
  });

  demoButtons.forEach((button) => {
    button.addEventListener('click', () => {
      const role = button.dataset.demoRole;
      const user = loadUsers().find((candidate) => candidate.role === role && candidate.status === 'ACTIVE');
      if (!user) {
        setMessage('loginMessage', `No active demo user found for ${getRoleLabel(role)}.`, 'error');
        return;
      }
      setCurrentUser(user);
      setMessage('loginMessage', `Demo login successful: ${user.fullName}.`, 'success');
    });
  });
}

function setupProfile() {
  const user = getCurrentUser();
  const roleInfo = ROLES[user.role];

  document.getElementById('profileName').textContent = user.fullName;
  document.getElementById('profileEmail').textContent = user.email;
  document.getElementById('profileRole').innerHTML = getRoleBadge(user.role);
  document.getElementById('profileStatus').innerHTML = getStatusBadge(user.status);
  document.getElementById('profileId').textContent = user.id;
  document.getElementById('profilePhone').textContent = user.phone || 'Not provided';
  document.getElementById('profileCreatedAt').textContent = user.createdAt;
  document.getElementById('roleDescription').textContent = roleInfo.description;

  document.getElementById('permissionList').innerHTML = roleInfo.permissions.map((permission) => `
    <li>${permission}</li>
  `).join('');
}

function setupUsersPage() {
  if (!protectPlannerPage()) return;
  const users = loadUsers();
  const tableBody = document.getElementById('usersTableBody');

  tableBody.innerHTML = users.map((user) => `
    <tr>
      <td>
        <span class="user-name">${user.fullName}</span>
        <span class="user-email">${user.email}</span>
      </td>
      <td>${getRoleBadge(user.role)}</td>
      <td>${getStatusBadge(user.status)}</td>
      <td>${user.createdAt}</td>
      <td>
        <menu class="table-actions">
          <a class="btn-secondary" href="user-form.html?id=${encodeURIComponent(user.id)}">Edit</a>
          <button class="btn-danger" type="button" data-delete-user="${user.id}">Delete</button>
        </menu>
      </td>
    </tr>
  `).join('');

  document.querySelectorAll('[data-delete-user]').forEach((button) => {
    button.addEventListener('click', () => {
      const userId = button.dataset.deleteUser;
      const remainingUsers = loadUsers().filter((user) => user.id !== userId);
      saveUsers(remainingUsers);
      setupUsersPage();
    });
  });
}

function setupUserForm() {
  if (!protectPlannerPage()) return;
  const form = document.getElementById('userForm');
  const userId = getQueryParam('id');
  const users = loadUsers();
  const existingUser = users.find((user) => user.id === userId);

  if (existingUser) {
    document.getElementById('formTitle').textContent = 'Edit User Account';
    document.getElementById('fullName').value = existingUser.fullName;
    document.getElementById('email').value = existingUser.email;
    document.getElementById('phone').value = existingUser.phone || '';
    document.getElementById('role').value = existingUser.role;
    document.getElementById('status').value = existingUser.status;
  }

  form.addEventListener('submit', (event) => {
    event.preventDefault();
    const formData = new FormData(form);
    const submittedUser = {
      id: existingUser?.id || generateUserId(),
      fullName: formData.get('fullName').trim(),
      email: formData.get('email').trim().toLowerCase(),
      phone: formData.get('phone').trim(),
      role: formData.get('role'),
      status: formData.get('status'),
      createdAt: existingUser?.createdAt || getToday()
    };

    const updatedUsers = existingUser
      ? users.map((user) => user.id === existingUser.id ? submittedUser : user)
      : [...users, submittedUser];

    saveUsers(updatedUsers);
    setMessage('userFormMessage', 'User account saved successfully.', 'success');
  });
}

function setupAccessCheck() {
  const form = document.getElementById('accessCheckForm');
  const result = document.getElementById('accessResult');

  form.addEventListener('submit', (event) => {
    event.preventDefault();
    const formData = new FormData(form);
    const role = formData.get('role');
    const operation = formData.get('operation');

    const allowedOperations = {
      VISITOR: ['VIEW_OWN_PROFILE'],
      PLANNER: ['VIEW_OWN_PROFILE', 'MANAGE_USERS', 'ASSIGN_ROLES', 'ACCESS_WAREHOUSE_SERVICE', 'ACCESS_BAR_SERVICE', 'ACCESS_BOTTLE_DROP_SERVICE'],
      WAREHOUSE_ASSISTANT: ['VIEW_OWN_PROFILE', 'ACCESS_WAREHOUSE_SERVICE'],
      BARTENDER: ['VIEW_OWN_PROFILE', 'ACCESS_BAR_SERVICE'],
      BOTTLE_DROP_STAFF: ['VIEW_OWN_PROFILE', 'ACCESS_BOTTLE_DROP_SERVICE']
    };

    const isAllowed = allowedOperations[role].includes(operation);
    result.innerHTML = isAllowed
      ? `<strong class="badge badge-success">Access granted</strong><p>${getRoleLabel(role)} may perform ${operation.replaceAll('_', ' ').toLowerCase()}.</p>`
      : `<strong class="badge badge-danger">Access denied</strong><p>${getRoleLabel(role)} may not perform ${operation.replaceAll('_', ' ').toLowerCase()}.</p>`;
  });
}

function setupCurrentUserBanner() {
  const banner = document.getElementById('currentUserBanner');
  if (!banner) return;
  const user = getCurrentUser();
  banner.textContent = `${user.fullName} · ${getRoleLabel(user.role)}`;
}

function setupPage() {
  setupCurrentUserBanner();
  const page = document.body.dataset.page;

  if (page === 'dashboard') setupDashboard();
  if (page === 'signup') setupSignup();
  if (page === 'login') setupLogin();
  if (page === 'profile') setupProfile();
  if (page === 'users') setupUsersPage();
  if (page === 'user-form') setupUserForm();
  if (page === 'access-check') setupAccessCheck();
}

document.addEventListener('DOMContentLoaded', setupPage);
