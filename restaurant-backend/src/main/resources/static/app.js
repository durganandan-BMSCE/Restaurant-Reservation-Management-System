const API = "/api";

function showToast(message, type = "success") {
  const toast = document.getElementById("toast");
  toast.textContent = message;
  toast.className = `toast ${type}`;
  setTimeout(() => toast.classList.add("hidden"), 4000);
}

async function apiFetch(url, options = {}) {
  const res = await fetch(API + url, {
    headers: { "Content-Type": "application/json" },
    ...options
  });
  if (!res.ok) {
    let errMsg = `Error ${res.status}: ${res.statusText}`;
    try {
      const errBody = await res.json();
      errMsg = errBody.message || errBody.error || errMsg;
    } catch (_) {}
    throw new Error(errMsg);
  }
  return res.status === 204 ? null : res.json();
}

// Tries primary URL first, falls back to secondary URL if 404
async function apiFetchWithFallback(primaryUrl, fallbackUrl, options = {}) {
  try {
    return await apiFetch(primaryUrl, options);
  } catch (err) {
    if (err.message.includes("404") && fallbackUrl) {
      return await apiFetch(fallbackUrl, options);
    }
    throw err;
  }
}

function switchTab(tabName, btn) {
  document.querySelectorAll(".tab-panel").forEach(p => p.classList.remove("active"));
  document.querySelectorAll(".tab-btn").forEach(b => b.classList.remove("active"));
  document.getElementById(`tab-${tabName}`).classList.add("active");
  btn.classList.add("active");
  loadAllData();
}

// ---------- RESILIENT LOADERS ----------
async function loadAllData() {
  const [custRes, tblRes, catRes, itemRes, resvRes] = await Promise.allSettled([
    apiFetch("/customers"),
    apiFetchWithFallback("/dining-tables", "/tables"),
    apiFetchWithFallback("/menu-categories", "/categories"),
    apiFetch("/menu-items"),
    apiFetch("/reservations")
  ]);

  const customers = custRes.status === "fulfilled" ? custRes.value : [];
  const tables = tblRes.status === "fulfilled" ? tblRes.value : [];
  const categories = catRes.status === "fulfilled" ? catRes.value : [];
  const items = itemRes.status === "fulfilled" ? itemRes.value : [];
  const reservations = resvRes.status === "fulfilled" ? resvRes.value : [];

  renderStats(customers, tables, items, reservations);
  renderCustomers(customers);
  renderTables(tables);
  renderCategories(categories);
  renderMenuItems(items);
  renderReservations(reservations);
}

function renderStats(customers, tables, items, reservations) {
  document.getElementById("stat-reservations").textContent = reservations.length;
  document.getElementById("stat-tables").textContent = tables.filter(t => t.tableStatus === "AVAILABLE").length;
  document.getElementById("stat-items").textContent = items.length;
  document.getElementById("stat-customers").textContent = customers.length;
}

function renderCustomers(customers) {
  const tbody = document.getElementById("customers-body");
  const select = document.getElementById("res-customer");
  tbody.innerHTML = "";
  select.innerHTML = '<option value="">Select Customer...</option>';

  customers.forEach(c => {
    tbody.innerHTML += `
      <tr>
        <td>${c.customerId}</td>
        <td><strong>${c.customerName}</strong></td>
        <td>${c.phone}</td>
        <td>${c.email || "-"}</td>
        <td>${c.notes || "-"}</td>
        <td><button class="btn-sm btn-danger" onclick="deleteCustomer(${c.customerId})">Delete</button></td>
      </tr>`;
    select.innerHTML += `<option value="${c.customerId}">${c.customerName} (${c.phone})</option>`;
  });
}

function renderTables(tables) {
  const tbody = document.getElementById("tables-body");
  const select = document.getElementById("res-table");
  tbody.innerHTML = "";
  select.innerHTML = '<option value="">Select Table...</option>';

  tables.forEach(t => {
    tbody.innerHTML += `
      <tr>
        <td><strong>${t.tableNumber}</strong></td>
        <td>${t.sectionName}</td>
        <td>${t.seatingCapacity} Guests</td>
        <td><span class="badge ${t.tableStatus}">${t.tableStatus}</span></td>
        <td>
          <button class="btn-sm btn-secondary" onclick="toggleTableStatus(${t.tableId}, '${t.tableStatus}')">Toggle Status</button>
          <button class="btn-sm btn-danger" onclick="deleteTable(${t.tableId})">Delete</button>
        </td>
      </tr>`;
    select.innerHTML += `<option value="${t.tableId}">${t.tableNumber} - ${t.sectionName} (Cap: ${t.seatingCapacity})</option>`;
  });
}

function renderCategories(categories) {
  const list = document.getElementById("categories-list");
  const select = document.getElementById("item-category");
  list.innerHTML = "";
  select.innerHTML = '<option value="">Select Category...</option>';

  categories.forEach(cat => {
    list.innerHTML += `<li>${cat.categoryName} <button class="btn-sm btn-danger" onclick="deleteCategory(${cat.categoryId})">×</button></li>`;
    select.innerHTML += `<option value="${cat.categoryId}">${cat.categoryName}</option>`;
  });
}

function renderMenuItems(items) {
  const tbody = document.getElementById("items-body");
  tbody.innerHTML = "";

  items.forEach(item => {
    tbody.innerHTML += `
      <tr>
        <td>${item.itemCode}</td>
        <td><strong>${item.itemName}</strong></td>
        <td>${item.category ? item.category.categoryName : "-"}</td>
        <td>${item.dietaryLabel || "-"}</td>
        <td>₹${Number(item.price).toFixed(2)}</td>
        <td><span class="badge ${item.availabilityStatus}">${item.availabilityStatus}</span></td>
        <td>
          <button class="btn-sm btn-secondary" onclick="toggleItemStatus(${item.menuItemId}, '${item.availabilityStatus}')">Toggle Stock</button>
          <button class="btn-sm btn-danger" onclick="deleteMenuItem(${item.menuItemId})">Delete</button>
        </td>
      </tr>`;
  });
}

function renderReservations(reservations) {
  const tbody = document.getElementById("reservations-body");
  const dashBody = document.getElementById("dashboard-reservations-body");
  tbody.innerHTML = "";
  dashBody.innerHTML = "";

  reservations.forEach(r => {
    const custName = r.customer ? r.customer.customerName : "-";
    const tblObj = r.diningTable || r.table;
    const tblInfo = tblObj ? `${tblObj.tableNumber} (${tblObj.seatingCapacity})` : "-";
    const slot = `${r.startTime.slice(0,5)} - ${r.endTime.slice(0,5)}`;

    dashBody.innerHTML += `
      <tr>
        <td><strong>${r.reservationCode}</strong></td>
        <td>${custName}</td>
        <td>${tblObj ? tblObj.tableNumber : "-"}</td>
        <td>${r.reservationDate}</td>
        <td>${slot}</td>
        <td>${r.guestCount}</td>
        <td><span class="badge ${r.status}">${r.status}</span></td>
      </tr>`;

    tbody.innerHTML += `
      <tr>
        <td><strong>${r.reservationCode}</strong></td>
        <td>${custName}</td>
        <td>${tblInfo}</td>
        <td>${r.reservationDate} | ${slot}</td>
        <td>${r.guestCount}</td>
        <td><span class="badge ${r.status}">${r.status}</span></td>
        <td>
          ${r.status !== "CANCELLED" ? `<button class="btn-sm btn-danger" onclick="cancelReservation(${r.reservationId})">Cancel</button>` : "-"}
        </td>
      </tr>`;
  });
}

// ---------- ACTIONS ----------
async function createCustomer(e) {
  e.preventDefault();
  try {
    await apiFetch("/customers", {
      method: "POST",
      body: JSON.stringify({
        customerName: document.getElementById("cust-name").value,
        phone: document.getElementById("cust-phone").value,
        email: document.getElementById("cust-email").value || null,
        notes: document.getElementById("cust-notes").value
      })
    });
    e.target.reset();
    showToast("Customer added!");
    loadAllData();
  } catch (err) { showToast(err.message, "error"); }
}

async function deleteCustomer(id) {
  try {
    await apiFetch(`/customers/${id}`, { method: "DELETE" });
    showToast("Customer deleted");
    loadAllData();
  } catch (err) { showToast(err.message, "error"); }
}

async function createTable(e) {
  e.preventDefault();
  try {
    await apiFetchWithFallback("/dining-tables", "/tables", {
      method: "POST",
      body: JSON.stringify({
        tableNumber: document.getElementById("tbl-number").value,
        seatingCapacity: parseInt(document.getElementById("tbl-capacity").value),
        sectionName: document.getElementById("tbl-section").value,
        tableStatus: document.getElementById("tbl-status").value
      })
    });
    e.target.reset();
    showToast("Dining table added!");
    loadAllData();
  } catch (err) { showToast(err.message, "error"); }
}

async function toggleTableStatus(id, current) {
  const next = current === "AVAILABLE" ? "MAINTENANCE" : "AVAILABLE";
  try {
    await apiFetchWithFallback(`/dining-tables/${id}/status?status=${next}`, `/tables/${id}/status?status=${next}`, { method: "PATCH" });
    showToast(`Table marked ${next}`);
    loadAllData();
  } catch (err) { showToast(err.message, "error"); }
}

async function deleteTable(id) {
  try {
    await apiFetchWithFallback(`/dining-tables/${id}`, `/tables/${id}`, { method: "DELETE" });
    showToast("Table deleted");
    loadAllData();
  } catch (err) { showToast(err.message, "error"); }
}

async function createCategory(e) {
  e.preventDefault();
  try {
    await apiFetchWithFallback("/menu-categories", "/categories", {
      method: "POST",
      body: JSON.stringify({
        categoryName: document.getElementById("cat-name").value,
        description: document.getElementById("cat-desc").value,
        active: document.getElementById("cat-active").checked
      })
    });
    e.target.reset();
    showToast("Category created!");
    loadAllData();
  } catch (err) { showToast(err.message, "error"); }
}

async function deleteCategory(id) {
  try {
    await apiFetchWithFallback(`/menu-categories/${id}`, `/categories/${id}`, { method: "DELETE" });
    showToast("Category deleted");
    loadAllData();
  } catch (err) { showToast(err.message, "error"); }
}

async function createMenuItem(e) {
  e.preventDefault();
  try {
    await apiFetch("/menu-items", {
      method: "POST",
      body: JSON.stringify({
        itemCode: document.getElementById("item-code").value,
        itemName: document.getElementById("item-name").value,
        price: parseFloat(document.getElementById("item-price").value),
        category: { categoryId: parseInt(document.getElementById("item-category").value) },
        dietaryLabel: document.getElementById("item-dietary").value,
        availabilityStatus: document.getElementById("item-status").value
      })
    });
    e.target.reset();
    showToast("Menu item added!");
    loadAllData();
  } catch (err) { showToast(err.message, "error"); }
}

async function toggleItemStatus(id, current) {
  const next = current === "AVAILABLE" ? "OUT_OF_STOCK" : "AVAILABLE";
  try {
    await apiFetch(`/menu-items/${id}/availability?status=${next}`, { method: "PATCH" });
    showToast(`Item marked ${next}`);
    loadAllData();
  } catch (err) { showToast(err.message, "error"); }
}

async function deleteMenuItem(id) {
  try {
    await apiFetch(`/menu-items/${id}`, { method: "DELETE" });
    showToast("Menu item deleted");
    loadAllData();
  } catch (err) { showToast(err.message, "error"); }
}

async function createReservation(e) {
  e.preventDefault();
  const start = document.getElementById("res-start").value;
  const end = document.getElementById("res-end").value;
  const tableId = parseInt(document.getElementById("res-table").value);
  try {
    await apiFetch("/reservations", {
      method: "POST",
      body: JSON.stringify({
        customer: { customerId: parseInt(document.getElementById("res-customer").value) },
        diningTable: { tableId: tableId },
        table: { tableId: tableId },
        reservationDate: document.getElementById("res-date").value,
        startTime: start.length === 5 ? `${start}:00` : start,
        endTime: end.length === 5 ? `${end}:00` : end,
        guestCount: parseInt(document.getElementById("res-guests").value),
        specialRequest: document.getElementById("res-notes").value
      })
    });
    e.target.reset();
    showToast("Reservation confirmed!");
    loadAllData();
  } catch (err) { showToast(err.message, "error"); }
}

async function cancelReservation(id) {
  try {
    await apiFetch(`/reservations/${id}/cancel`, { method: "PATCH" });
    showToast("Reservation cancelled");
    loadAllData();
  } catch (err) { showToast(err.message, "error"); }
}

// Initial load
loadAllData();