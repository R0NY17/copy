
let transactions = [];
let selectedDropPointId = null;

function shortId(id) {
  return id ? id.substring(0, 8) + "..." : "-";
}

function money(value) {
  return "€" + Number(value || 0).toFixed(2);
}

function badge(status) {
  const s = status || "UNKNOWN";
  if (s === "COMPLETED") return `<span class="inline-flex items-center px-2 py-0.5 rounded text-xs font-medium bg-green-100 text-green-800">Completed</span>`;
  if (s === "IN_PROGRESS") return `<span class="inline-flex items-center px-2 py-0.5 rounded text-xs font-medium bg-blue-100 text-blue-800">In Progress</span>`;
  if (s === "STARTED") return `<span class="inline-flex items-center px-2 py-0.5 rounded text-xs font-medium bg-slate-100 text-slate-700">Started</span>`;
  return `<span class="inline-flex items-center px-2 py-0.5 rounded text-xs font-medium bg-red-100 text-red-800">${s}</span>`;
}

function showNotification(message, isError = false) {
  const container = document.getElementById("toast-container");
  const toast = document.createElement("div");
  toast.className = `px-4 py-3 rounded-lg shadow-lg text-[13px] font-medium transition-all duration-300 flex items-center gap-2 border ${isError ? "bg-red-50 border-red-200 text-red-800" : "bg-slate-900 border-slate-800 text-white"}`;
  toast.innerHTML = isError
    ? `<svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg><span>${message}</span>`
    : `<svg class="w-4 h-4 text-green-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path></svg><span>${message}</span>`;
  container.appendChild(toast);

  setTimeout(() => {
    toast.style.opacity = "0";
    toast.style.transform = "translateY(10px)";
    setTimeout(() => toast.remove(), 300);
  }, 3000);
}

function switchTab(tabId) {
  ["dashboard", "management", "simulator", "transfers"].forEach((id) => {
    document.getElementById("view-" + id).classList.add("hidden");
    document.getElementById("nav-" + id).className = "nav-link";
  });

  if (tabId === "management") {
    selectedDropPointId = null;
    renderDropPoints();
  }

  document.getElementById("view-" + tabId).classList.remove("hidden");
  document.getElementById("nav-" + tabId).className = "nav-active";

  const titles = {
    dashboard: "Live Dashboard",
    management: "Drop Points",
    simulator: "Bottle Return Simulator",
    transfers: "Transfer Requests"
  };

  document.getElementById("header-title").innerText = titles[tabId];
}

async function refreshData() {
  try {
    const response = await fetchWithAuth(CONFIG.apiBaseUrl + "/api/bottle-drop");
    transactions = await response.json();

    renderDashboard();
    renderDropPoints();
    renderTransfers();
    renderSelects();
    renderSidebar();

    showNotification("Data synced successfully.");
  } catch (error) {
    if (error.message !== "Unauthorized") {
      showNotification(error.message, true);
    }
  }
}

function renderDashboard() {
  const tbody = document.getElementById("table-transactions");
  tbody.innerHTML = "";

  const bottleTotal = transactions.reduce((sum, t) => sum + Number(t.bottleCount || 0), 0);
  const refundTotal = transactions.reduce((sum, t) => sum + Number(t.totalRefund || 0), 0);
  const transferCandidates = transactions.filter((t) => Number(t.bottleCount || 0) > 0).length;

  document.getElementById("metric-transactions").innerText = transactions.length;
  document.getElementById("metric-bottles").innerText = bottleTotal;
  document.getElementById("metric-refund").innerText = money(refundTotal);
  document.getElementById("metric-transfers").innerText = transferCandidates;

  if (transactions.length === 0) {
    tbody.innerHTML = `<tr><td colspan="5" class="py-6 text-center text-[13px] text-slate-400 italic">No transactions yet.</td></tr>`;
    return;
  }

  transactions.forEach((t) => {
    tbody.innerHTML += `<tr class="hover:bg-slate-50 table-row-hover"><td class="py-3 px-6 font-mono text-xs text-slate-500" title="${t.transactionId}">${shortId(t.transactionId)}</td><td class="py-3 px-6 font-medium text-slate-900">${t.dropPointName}<span class="text-slate-400 text-xs ml-1">${t.dropPointId}</span></td><td class="py-3 px-6">${badge(t.status)}</td><td class="py-3 px-6 text-right font-medium">${t.bottleCount}</td><td class="py-3 px-6 text-right font-semibold text-green-700">${money(t.totalRefund)}</td></tr>`;
  });
}

function groupedDropPoints() {
  const map = new Map();

  transactions.forEach((t) => {
    if (!map.has(t.dropPointId)) {
      map.set(t.dropPointId, { id: t.dropPointId, name: t.dropPointName, latestStatus: t.status, count: 0, bottles: 0, refund: 0 });
    }

    const p = map.get(t.dropPointId);
    p.count += 1;
    p.bottles += Number(t.bottleCount || 0);
    p.refund += Number(t.totalRefund || 0);
    p.latestStatus = t.status;
  });

  return Array.from(map.values());
}

function renderDropPoints() {
  const tbody = document.getElementById("table-drop-points");
  tbody.innerHTML = "";

  const allPoints = groupedDropPoints();
  const points = selectedDropPointId ? allPoints.filter((p) => p.id === selectedDropPointId) : allPoints;

  const tableTitle = document.querySelector("#view-management article h3");
  if (tableTitle) tableTitle.innerText = selectedDropPointId ? `Selected Drop Point: ${selectedDropPointId}` : "Active Drop Points";

  if (points.length === 0) {
    tbody.innerHTML = `<tr><td colspan="5" class="py-6 text-center text-[13px] text-slate-400 italic">No drop points available.</td></tr>`;
    return;
  }

  points.forEach((p) => {
    tbody.innerHTML += `<tr class="hover:bg-slate-50 table-row-hover"><td class="py-3 px-6 font-medium text-slate-900">${p.name}<span class="text-slate-400 text-xs ml-1">${p.id}</span></td><td class="py-3 px-6">${badge(p.latestStatus)}</td><td class="py-3 px-6 text-right">${p.count}</td><td class="py-3 px-6 text-right font-medium">${p.bottles}</td><td class="py-3 px-6 text-right font-semibold text-green-700">${money(p.refund)}</td></tr>`;
  });
}

function showDropPoint(dropPointId) {
  selectedDropPointId = dropPointId;

  ["dashboard", "management", "simulator", "transfers"].forEach((id) => {
    document.getElementById("view-" + id).classList.add("hidden");
    document.getElementById("nav-" + id).className = "nav-link";
  });

  document.getElementById("view-management").classList.remove("hidden");
  document.getElementById("nav-management").className = "nav-active";
  document.getElementById("header-title").innerText = `Drop Point ${dropPointId}`;

  renderDropPoints();
  renderSidebar();
}

function renderTransfers() {
  const tbody = document.getElementById("table-transfers");
  tbody.innerHTML = "";

  const candidates = transactions.filter((t) => Number(t.bottleCount || 0) > 0);

  if (candidates.length === 0) {
    tbody.innerHTML = `<tr><td colspan="5" class="py-6 text-center text-[13px] text-slate-400 italic">No transfer candidates yet. Scan bottles first.</td></tr>`;
    return;
  }

  candidates.forEach((t) => {
    tbody.innerHTML += `<tr class="hover:bg-blue-50/40 table-row-hover"><td class="py-3 px-6 font-mono text-xs text-slate-500" title="${t.transactionId}">${shortId(t.transactionId)}</td><td class="py-3 px-6 font-medium text-slate-900">${t.dropPointName}</td><td class="py-3 px-6">${badge(t.status)}</td><td class="py-3 px-6 text-right font-medium">${t.bottleCount}</td><td class="py-3 px-6 text-right font-semibold text-green-700">${money(t.totalRefund)}</td></tr>`;
  });
}

function renderSidebar() {
  const sidebar = document.getElementById("sidebar-dynamic-list");
  sidebar.innerHTML = "";

  const points = groupedDropPoints();

  if (points.length === 0) {
    sidebar.innerHTML = `<li class="px-2 py-1 text-[12px] text-slate-400 italic">No drop points active</li>`;
    return;
  }

  points.forEach((p) => {
    const activeClass = selectedDropPointId === p.id ? "bg-brand-light text-brand-hover" : "text-slate-600 hover:bg-slate-100 hover:text-brand-primary";
    sidebar.innerHTML += `<li><button type="button" onclick="showDropPoint('${p.id}')" class="w-full flex items-center gap-2 px-2 py-1.5 text-[13px] cursor-pointer rounded-md transition-colors ${activeClass}"><svg class="w-5 h-5 shrink-0 opacity-80" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 21s6-5.2 6-11a6 6 0 0 0-12 0c0 5.8 6 11 6 11z"/><circle cx="12" cy="10" r="2"/></svg><span class="truncate font-medium">${p.id}</span></button></li>`;
  });
}

function renderSelects() {
  ["scanTransactionId", "completeTransactionId", "transferTransactionId"].forEach((id) => {
    const select = document.getElementById(id);
    const previousValue = select.value;

    select.innerHTML = "";

    if (transactions.length === 0) {
      select.innerHTML = `<option value="">No transactions available</option>`;
      return;
    }

    transactions.forEach((t) => {
      select.innerHTML += `<option value="${t.transactionId}">${shortId(t.transactionId)} — ${t.dropPointId} — ${t.status}</option>`;
    });

    if (previousValue && transactions.some((t) => t.transactionId === previousValue)) {
      select.value = previousValue;
    }
  });
}

async function postJson(path, body, message) {
  try {
    const options = { method: "POST", headers: authHeaders(true) };
    if (body !== null) options.body = JSON.stringify(body);

    const response = await fetch(CONFIG.apiBaseUrl + path, options);

    if (!response.ok) {
      const error = await response.json().catch(() => ({}));
      throw new Error(error.message || error.error || "Request failed.");
    }

    await refreshData();
    showNotification(message);
  } catch (error) {
    showNotification(error.message, true);
  }
}

async function startTransaction() {
  const body = {
    dropPointId: document.getElementById("startDropPointId").value,
    dropPointName: document.getElementById("startDropPointName").value,
    address: document.getElementById("startAddress").value,
    capacity: Number(document.getElementById("startCapacity").value)
  };

  await postJson("/api/bottle-drop/start", body, "Transaction started.");
}

async function scanBottle() {
  const id = document.getElementById("scanTransactionId").value;
  if (!id) return showNotification("Select a transaction first.", true);

  const body = {
    barcode: document.getElementById("scanBarcode").value,
    bottleType: document.getElementById("scanBottleType").value,
    refundValue: Number(document.getElementById("scanRefundValue").value)
  };

  await postJson(`/api/bottle-drop/${id}/scan`, body, "Bottle scanned.");
}

async function completeTransaction() {
  const id = document.getElementById("completeTransactionId").value;
  if (!id) return showNotification("Select a transaction first.", true);
  await postJson(`/api/bottle-drop/${id}/complete`, null, "Transaction completed.");
}

async function requestTransfer() {
  const id = document.getElementById("transferTransactionId").value;
  if (!id) return showNotification("Select a transaction first.", true);
  await postJson(`/api/bottle-drop/${id}/transfer`, null, "Transfer requested.");
}

checkAuthAndLoad();
