const API_BASE = (() => {
    if (location.protocol.startsWith("http") && location.port === "8080") return "/api/v1";
    return localStorage.getItem("tf_api_base") || "http://localhost:8080/api/v1";
})();

const state = {
    user: JSON.parse(localStorage.getItem("tf_user") || "null"),
    token: localStorage.getItem("tf_token"),
    users: [],
    products: [],
    suppliers: [],
    supplyLinks: [],
    movements: [],
    alerts: [],
    productivity: null,
    alertHistory: false,
    activeView: "dashboard",
    search: ""
};

const money = new Intl.NumberFormat("es-CO", {
    style: "currency",
    currency: "COP",
    maximumFractionDigits: 0
});

document.addEventListener("DOMContentLoaded", () => {
    if (document.getElementById("loginForm")) {
        initLogin();
        return;
    }

    if (!state.token) {
        window.location.href = "login.html";
        return;
    }

    initApp();
});

function initLogin() {
    const form = document.getElementById("loginForm");
    const message = document.getElementById("loginMessage");
    const emailInput = document.getElementById("email");
    const passwordInput = document.getElementById("password");

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        message.textContent = "Validando credenciales...";

        try {
            const response = await fetch(`${API_BASE}/auth/login`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    email: emailInput.value.trim(),
                    password: passwordInput.value
                })
            });

            const data = await readResponse(response);
            localStorage.setItem("tf_token", data.token);
            localStorage.setItem("tf_user", JSON.stringify({
                nombre: data.nombre,
                email: data.email,
                role: data.role,
                tokenType: data.tokenType,
                expiresIn: data.expiresIn
            }));

            window.location.href = "index.html";
        } catch (error) {
            message.textContent = error.message || "No se pudo iniciar sesion.";
        }
    });
}

function initApp() {
    bindNavigation();
    bindForms();
    renderUser();
    applyRoleAccess();
    loadAll();
}

function bindNavigation() {
    document.querySelectorAll(".nav-item").forEach((button) => {
        button.addEventListener("click", () => setView(button.dataset.view));
    });

    document.querySelectorAll("[data-jump]").forEach((button) => {
        button.addEventListener("click", () => setView(button.dataset.jump));
    });

    document.getElementById("logoutBtn").addEventListener("click", () => {
        localStorage.removeItem("tf_token");
        localStorage.removeItem("tf_user");
        window.location.href = "login.html";
    });

    document.getElementById("refreshBtn").addEventListener("click", loadAll);
    document.getElementById("exportBtn").addEventListener("click", downloadReport);
    document.getElementById("historyAlertsBtn").addEventListener("click", async () => {
        state.alertHistory = !state.alertHistory;
        document.getElementById("historyAlertsBtn").textContent = state.alertHistory ? "Ver pendientes" : "Ver historial";
        await loadAlerts();
    });

    document.getElementById("globalSearch").addEventListener("input", (event) => {
        state.search = event.target.value.trim().toLowerCase();
        renderProducts();
        renderSuppliers();
    });

    document.getElementById("saleProductSearch")?.addEventListener("input", fillProductSelects);
    document.getElementById("purchaseProductSearch")?.addEventListener("input", fillProductSelects);

    document.getElementById("newProductBtn").addEventListener("click", () => openProductModal());
    document.getElementById("newSupplierBtn").addEventListener("click", () => openSupplierModal());
    document.getElementById("newUserBtn")?.addEventListener("click", () => openUserModal());
    document.getElementById("newSupplyBtn")?.addEventListener("click", () => openSupplyModal());

    document.querySelectorAll("[data-close]").forEach((button) => {
        button.addEventListener("click", () => document.getElementById(button.dataset.close).close());
    });
}

function bindForms() {
    document.getElementById("productForm").addEventListener("submit", saveProduct);
    document.getElementById("supplierForm").addEventListener("submit", saveSupplier);
    document.getElementById("saleForm").addEventListener("submit", saveSale);
    document.getElementById("purchaseForm").addEventListener("submit", savePurchase);
    document.getElementById("userForm")?.addEventListener("submit", saveUser);
    document.getElementById("supplyForm")?.addEventListener("submit", saveSupply);
}

function renderUser() {
    const user = state.user || {};
    const name = user.nombre || user.email || "Usuario";
    document.getElementById("userName").textContent = name;
    document.getElementById("userRole").textContent = user.role || "Rol";
    document.getElementById("userInitials").textContent = initials(name);
}

async function loadAll() {
    try {
        const role = currentRole();
        const loaders = [loadProducts()];

        if (role === "ADMIN") loaders.push(loadUsers());
        if (["ADMIN", "CONTADOR"].includes(role)) loaders.push(loadMetrics(), loadMovements(), loadProductivity());
        if (["ADMIN", "COMPRAS"].includes(role)) loaders.push(loadSuppliers(), loadAlerts(), loadSupplyLinks());

        await Promise.allSettled(loaders);
        toast("Datos actualizados");
    } catch (error) {
        toast(error.message || "No se pudieron cargar los datos");
    }
}

async function loadMetrics() {
    const data = await api("/dashboard/metricas");
    setText("metricInventory", moneyValue(data.valorInventarioActual));
    setText("metricSales", moneyValue(data.valorTotalVentas));
    setText("metricProducts", data.totalProductosActivos ?? 0);
    setText("metricAlerts", data.alertasPendientes ?? 0);
}

async function loadProductivity() {
    state.productivity = await api("/dashboard/productividad");
    renderProductivity();
}

async function loadProducts() {
    state.products = await api("/productos");
    renderProducts();
    renderLowStock();
    fillProductSelects();
}

async function loadSuppliers() {
    state.suppliers = await api("/proveedores");
    renderSuppliers();
    fillSupplierSelect();
}

async function loadMovements() {
    state.movements = await api("/movimientos");
    renderMovements();
    renderRecentMovements();
}

async function loadAlerts() {
    state.alerts = await api(state.alertHistory ? "/alertas" : "/alertas/pendientes");
    renderAlerts();
}

async function loadUsers() {
    state.users = await api("/usuarios");
    renderUsers();
}

function renderUsers() {
    const table = document.getElementById("usersTable");
    if (!table) return;

    table.innerHTML = state.users.map((user) => `
        <tr>
            <td><strong>${escapeHtml(user.nombre)}</strong></td>
            <td>${escapeHtml(user.email)}</td>
            <td><span class="badge ok">${roleLabel(user.role)}</span></td>
            <td><span class="badge ${user.activo ? "ok" : "danger"}">${user.activo ? "Activo" : "Inactivo"}</span></td>
            <td>${formatDate(user.fechaCreacion)}</td>
            <td>
                <div class="row-actions">
                    <button class="mini-btn" data-edit-user="${user.id}">Editar</button>
                    <button class="mini-btn danger" data-delete-user="${user.id}">Eliminar</button>
                </div>
            </td>
        </tr>
    `).join("") || emptyRow(6, "No hay usuarios registrados.");

    table.querySelectorAll("[data-edit-user]").forEach((button) => {
        button.addEventListener("click", () => openUserModal(state.users.find((user) => String(user.id) === button.dataset.editUser)));
    });

    table.querySelectorAll("[data-delete-user]").forEach((button) => {
        button.addEventListener("click", () => deleteUser(button.dataset.deleteUser));
    });
}

async function loadSupplyLinks() {
    state.supplyLinks = await api("/producto-proveedores");
    renderSupplyLinks();
}

function renderSupplyLinks() {
    const table = document.getElementById("supplyTable");
    if (!table) return;

    table.innerHTML = state.supplyLinks.map((item) => `
        <tr>
            <td>${escapeHtml(item.productoNombre || "-")}</td>
            <td>${escapeHtml(item.proveedorNombre || "-")}</td>
            <td>${moneyValue(item.precioCompra)}</td>
            <td>${item.tiempoEntregaDias ?? 0} dias</td>
            <td><span class="badge ${item.activo ? "ok" : "danger"}">${item.activo ? "Activo" : "Inactivo"}</span></td>
            <td>
                <div class="row-actions">
                    <button class="mini-btn" data-edit-supply="${item.id}">Editar</button>
                    <button class="mini-btn danger" data-delete-supply="${item.id}">Eliminar</button>
                </div>
            </td>
        </tr>
    `).join("") || emptyRow(6, "No hay proveedores asociados a productos.");

    table.querySelectorAll("[data-edit-supply]").forEach((button) => {
        button.addEventListener("click", () => openSupplyModal(state.supplyLinks.find((item) => String(item.id) === button.dataset.editSupply)));
    });

    table.querySelectorAll("[data-delete-supply]").forEach((button) => {
        button.addEventListener("click", () => deleteSupply(button.dataset.deleteSupply));
    });
}

function renderProducts() {
    const rows = filterItems(state.products, ["codigo", "nombre", "categoria"]);
    const table = document.getElementById("productsTable");
    table.innerHTML = rows.map((product) => {
        const low = Number(product.stockActual) <= Number(product.stockMinimo);
        return `
            <tr>
                <td><strong>${escapeHtml(product.codigo)}</strong></td>
                <td>
                    <strong>${escapeHtml(product.nombre)}</strong>
                    <small>${escapeHtml(product.descripcion || "Sin descripcion")}</small>
                </td>
                <td>${escapeHtml(product.categoria)}</td>
                <td>${product.stockActual} / min ${product.stockMinimo}</td>
                <td>${moneyValue(product.precioVenta)}</td>
                <td><span class="badge ${low ? "warn" : "ok"}">${low ? "Stock bajo" : "Disponible"}</span></td>
                <td>
                    <div class="row-actions">
                        ${currentRole() === "ADMIN" ? `
                            <button class="mini-btn" data-edit-product="${product.id}">Editar</button>
                            <button class="mini-btn danger" data-delete-product="${product.id}">Eliminar</button>
                        ` : `<span class="muted">Solo lectura</span>`}
                    </div>
                </td>
            </tr>
        `;
    }).join("") || emptyRow(7, "No hay productos para mostrar.");

    table.querySelectorAll("[data-edit-product]").forEach((button) => {
        button.addEventListener("click", () => openProductModal(state.products.find((p) => String(p.id) === button.dataset.editProduct)));
    });

    table.querySelectorAll("[data-delete-product]").forEach((button) => {
        button.addEventListener("click", () => deleteProduct(button.dataset.deleteProduct));
    });
}

function renderSuppliers() {
    const rows = filterItems(state.suppliers, ["nombre", "nit", "email", "telefono"]);
    const table = document.getElementById("suppliersTable");
    table.innerHTML = rows.map((supplier) => `
        <tr>
            <td><strong>${escapeHtml(supplier.nombre)}</strong></td>
            <td>${escapeHtml(supplier.nit || "-")}</td>
            <td>${escapeHtml(supplier.telefono || "-")}</td>
            <td>${escapeHtml(supplier.email || "-")}</td>
            <td>${escapeHtml(supplier.direccion || "-")}</td>
            <td>
                <div class="row-actions">
                    <button class="mini-btn" data-edit-supplier="${supplier.id}">Editar</button>
                    ${currentRole() === "ADMIN" ? `<button class="mini-btn danger" data-delete-supplier="${supplier.id}">Eliminar</button>` : ""}
                </div>
            </td>
        </tr>
    `).join("") || emptyRow(6, "No hay proveedores para mostrar.");

    table.querySelectorAll("[data-edit-supplier]").forEach((button) => {
        button.addEventListener("click", () => openSupplierModal(state.suppliers.find((p) => String(p.id) === button.dataset.editSupplier)));
    });

    table.querySelectorAll("[data-delete-supplier]").forEach((button) => {
        button.addEventListener("click", () => deleteSupplier(button.dataset.deleteSupplier));
    });
}

function renderLowStock() {
    const lowStock = state.products
        .filter((product) => Number(product.stockActual) <= Number(product.stockMinimo))
        .slice(0, 6);

    document.getElementById("lowStockList").innerHTML = lowStock.map((product) => `
        <div class="list-item">
            <div>
                <strong>${escapeHtml(product.nombre)}</strong>
                <small>${escapeHtml(product.codigo)} - ${escapeHtml(product.categoria)}</small>
            </div>
            <span class="badge warn">${product.stockActual} uds</span>
        </div>
    `).join("") || `<div class="empty-state">No hay productos en stock bajo.</div>`;
}

function renderMovements() {
    const table = document.getElementById("movementsTable");
    table.innerHTML = state.movements.map((movement) => `
        <tr>
            <td>${formatDate(movement.fecha)}</td>
            <td><span class="badge ${movement.tipo === "VENTA" ? "danger" : "ok"}">${escapeHtml(movement.tipo)}</span></td>
            <td>${escapeHtml(movement.productoNombre || "-")}</td>
            <td>${escapeHtml(movement.proveedorNombre || "-")}</td>
            <td>${movement.cantidad ?? "-"}</td>
            <td>${moneyValue(movement.total)}</td>
            <td>${escapeHtml(movement.usuarioNombre || "-")}</td>
        </tr>
    `).join("") || emptyRow(7, "Aun no hay movimientos.");
}

function renderRecentMovements() {
    const recent = state.movements.slice(0, 6);
    document.getElementById("recentMovementList").innerHTML = recent.map((movement) => `
        <div class="list-item">
            <div>
                <strong>${escapeHtml(movement.productoNombre || "Movimiento")}</strong>
                <small>${formatDate(movement.fecha)} - ${escapeHtml(movement.usuarioNombre || "-")}</small>
            </div>
            <span class="badge ${movement.tipo === "VENTA" ? "danger" : "ok"}">${escapeHtml(movement.tipo)}</span>
        </div>
    `).join("") || `<div class="empty-state">Aun no hay movimientos registrados.</div>`;
}

function renderAlerts() {
    document.getElementById("alertsList").innerHTML = state.alerts.map((alert) => `
        <article class="alert-card">
            <span class="badge ${alert.estado === "PENDIENTE" ? "danger" : "ok"}">${escapeHtml(alert.estado)}</span>
            <h3>${escapeHtml(alert.productoNombre || "Producto")}</h3>
            <p>${escapeHtml(alert.mensaje || alert.tipo || "Alerta de inventario")}</p>
            <small>${formatDate(alert.fechaCreacion)}</small>
            ${alert.estado === "PENDIENTE" ? `<button class="ghost-btn full" data-attend-alert="${alert.id}">Marcar atendida</button>` : ""}
        </article>
    `).join("") || `<div class="empty-state">No hay alertas para mostrar.</div>`;

    document.querySelectorAll("[data-attend-alert]").forEach((button) => {
        button.addEventListener("click", () => attendAlert(button.dataset.attendAlert));
    });
}

function renderProductivity() {
    const data = state.productivity || {};
    setText("salesToday", moneyValue(data.ventasDia));
    setText("salesWeek", moneyValue(data.ventasSemana));
    setText("salesMonth", moneyValue(data.ventasMes));
    setText("estimatedProfit", moneyValue(data.gananciaEstimadaMes));
    renderMonthlySalesChart(data.ventasUltimosSeisMeses || []);
    renderRankChart("topProductsChart", data.productosMasVendidos || [], "No hay ventas registradas.");
    renderRankChart("slowProductsChart", data.productosMenosVendidos || [], "No hay productos vendidos en el rango.");
}

function renderMonthlySalesChart(items) {
    const container = document.getElementById("monthlySalesChart");
    if (!container) return;

    const max = Math.max(...items.map((item) => Number(item.total || 0)), 0);
    container.innerHTML = items.map((item) => {
        const value = Number(item.total || 0);
        const height = max > 0 ? Math.max(4, Math.round((value / max) * 160)) : 4;
        return `
            <div class="bar-item" title="${moneyValue(value)}">
                <div class="bar-fill" style="height:${height}px"></div>
                <small>${formatMonthLabel(item.periodo)}</small>
            </div>
        `;
    }).join("") || `<div class="chart-empty">No hay ventas registradas.</div>`;
}

function renderRankChart(id, items, emptyMessage) {
    const container = document.getElementById(id);
    if (!container) return;

    const max = Math.max(...items.map((item) => Number(item.cantidad || 0)), 0);
    container.innerHTML = items.map((item) => {
        const value = Number(item.cantidad || 0);
        const width = max > 0 ? Math.max(3, Math.round((value / max) * 100)) : 3;
        return `
            <div class="chart-row">
                <header>
                    <strong>${escapeHtml(item.producto)}</strong>
                    <span>${value} uds</span>
                </header>
                <div class="chart-track"><i style="width:${width}%"></i></div>
                <span>${moneyValue(item.total)}</span>
            </div>
        `;
    }).join("") || `<div class="chart-empty">${emptyMessage}</div>`;
}

function openProductModal(product) {
    const form = document.getElementById("productForm");
    form.reset();
    document.getElementById("productModalTitle").textContent = product ? "Editar producto" : "Nuevo producto";

    if (product) {
        fillForm(form, {
            id: product.id,
            codigo: product.codigo,
            nombre: product.nombre,
            descripcion: product.descripcion,
            categoria: product.categoria,
            precioVenta: product.precioVenta,
            stockActual: product.stockActual,
            stockMinimo: product.stockMinimo
        });
    }

    document.getElementById("productModal").showModal();
}

function openSupplierModal(supplier) {
    const form = document.getElementById("supplierForm");
    form.reset();
    document.getElementById("supplierModalTitle").textContent = supplier ? "Editar proveedor" : "Nuevo proveedor";

    if (supplier) {
        fillForm(form, supplier);
    }

    document.getElementById("supplierModal").showModal();
}

function openUserModal(user) {
    const form = document.getElementById("userForm");
    form.reset();
    form.elements.password.required = !user;

    if (user) {
        fillForm(form, {
            id: user.id,
            nombre: user.nombre,
            email: user.email,
            role: user.role,
            activo: String(Boolean(user.activo))
        });
    } else {
        form.elements.activo.value = "true";
    }

    document.getElementById("userModal").showModal();
}

function openSupplyModal(item) {
    const form = document.getElementById("supplyForm");
    form.reset();

    if (item) {
        fillForm(form, {
            productoId: item.productoId,
            proveedorId: item.proveedorId,
            precioCompra: item.precioCompra,
            tiempoEntregaDias: item.tiempoEntregaDias
        });
    }

    document.getElementById("supplyModal").showModal();
}

async function saveProduct(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const data = formData(form);
    const id = data.id;
    delete data.id;

    data.precioVenta = Number(data.precioVenta);
    data.stockActual = Number(data.stockActual);
    data.stockMinimo = Number(data.stockMinimo);

    await api(id ? `/productos/${id}` : "/productos", {
        method: id ? "PUT" : "POST",
        body: JSON.stringify(data)
    });

    document.getElementById("productModal").close();
    toast(id ? "Producto actualizado" : "Producto creado");
    await loadProducts();
    await loadMetrics();
}

async function saveSupplier(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const data = formData(form);
    const id = data.id;
    delete data.id;

    await api(id ? `/proveedores/${id}` : "/proveedores", {
        method: id ? "PUT" : "POST",
        body: JSON.stringify(data)
    });

    document.getElementById("supplierModal").close();
    toast(id ? "Proveedor actualizado" : "Proveedor creado");
    await loadSuppliers();
    await loadMetrics();
}

async function saveUser(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const data = formData(form);
    const id = data.id;
    delete data.id;

    data.activo = data.activo === "true";
    if (!data.password) delete data.password;

    await api(id ? `/usuarios/${id}` : "/usuarios", {
        method: id ? "PUT" : "POST",
        body: JSON.stringify(data)
    });

    document.getElementById("userModal").close();
    form.reset();
    toast(id ? "Usuario actualizado" : "Usuario creado");
    await loadUsers();
}

async function saveSupply(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const data = formData(form);
    data.productoId = Number(data.productoId);
    data.proveedorId = Number(data.proveedorId);
    data.precioCompra = Number(data.precioCompra);
    data.tiempoEntregaDias = Number(data.tiempoEntregaDias);

    await api("/producto-proveedores", {
        method: "POST",
        body: JSON.stringify(data)
    });

    document.getElementById("supplyModal").close();
    form.reset();
    toast("Abastecimiento guardado");
    await loadSupplyLinks();
}

async function saveSale(event) {
    event.preventDefault();
    const data = formData(event.currentTarget);
    data.productoId = Number(data.productoId);
    data.cantidad = Number(data.cantidad);

    await api("/ventas", { method: "POST", body: JSON.stringify(data) });
    event.currentTarget.reset();
    fillProductSelects();
    toast("Venta registrada");
    await loadAll();
}

async function savePurchase(event) {
    event.preventDefault();
    const data = formData(event.currentTarget);
    data.productoId = Number(data.productoId);
    data.proveedorId = Number(data.proveedorId);
    data.cantidad = Number(data.cantidad);
    data.precioUnitario = Number(data.precioUnitario);

    await api("/compras", { method: "POST", body: JSON.stringify(data) });
    event.currentTarget.reset();
    fillProductSelects();
    toast("Compra registrada");
    await loadAll();
}

async function deleteProduct(id) {
    if (!confirm("Eliminar este producto?")) return;
    await api(`/productos/${id}`, { method: "DELETE" });
    toast("Producto eliminado");
    await loadProducts();
    await loadMetrics();
}

async function deleteSupplier(id) {
    if (!confirm("Eliminar este proveedor?")) return;
    await api(`/proveedores/${id}`, { method: "DELETE" });
    toast("Proveedor eliminado");
    await loadSuppliers();
    await loadMetrics();
}

async function deleteUser(id) {
    if (!confirm("Eliminar este usuario? Quedara inactivo en la base de datos.")) return;
    await api(`/usuarios/${id}`, { method: "DELETE" });
    toast("Usuario eliminado");
    await loadUsers();
}

async function deleteSupply(id) {
    if (!confirm("Eliminar esta asociacion de abastecimiento?")) return;
    await api(`/producto-proveedores/${id}`, { method: "DELETE" });
    toast("Asociacion eliminada");
    await loadSupplyLinks();
}

async function attendAlert(id) {
    await api(`/alertas/${id}/atender`, { method: "PUT" });
    toast("Alerta atendida");
    await loadAlerts();
    await loadMetrics();
}

async function downloadReport() {
    const response = await fetch(`${API_BASE}/reportes/movimientos/excel`, {
        headers: authHeaders()
    });

    if (!response.ok) {
        const message = await response.text();
        throw new Error(message || "No se pudo descargar el reporte");
    }

    const blob = await response.blob();
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = "movimientos_inventario.xlsx";
    document.body.appendChild(link);
    link.click();
    link.remove();
    URL.revokeObjectURL(url);
}

async function api(path, options = {}) {
    const response = await fetch(`${API_BASE}${path}`, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            ...authHeaders(),
            ...(options.headers || {})
        }
    });

    if (response.status === 401 || response.status === 403) {
        if (response.status === 401) {
            localStorage.removeItem("tf_token");
            localStorage.removeItem("tf_user");
            window.location.href = "login.html";
        }
        throw new Error("No tienes permisos para esta accion.");
    }

    return readResponse(response);
}

async function readResponse(response) {
    if (response.status === 204) return null;

    const contentType = response.headers.get("content-type") || "";
    const data = contentType.includes("application/json")
        ? await response.json()
        : await response.text();

    if (!response.ok) {
        throw new Error(parseError(data));
    }

    return data;
}

function authHeaders() {
    return state.token ? { Authorization: `Bearer ${state.token}` } : {};
}

function parseError(error) {
    if (!error) return "Ocurrio un error inesperado.";
    if (typeof error === "string") return error;
    if (error.message) return error.message;
    if (error.error) return error.error;
    if (Array.isArray(error.errors)) return error.errors.join(", ");
    return "No se pudo completar la operacion.";
}

function setView(view) {
    state.activeView = view;
    document.querySelectorAll(".nav-item").forEach((button) => {
        button.classList.toggle("active", button.dataset.view === view);
    });
    document.querySelectorAll(".view").forEach((section) => {
        section.classList.toggle("active", section.id === `${view}View`);
    });

    const titles = {
        dashboard: "Panel de control",
        usuarios: "Usuarios y roles",
        productos: "Productos",
        proveedores: "Proveedores",
        operaciones: "Compras y ventas",
        abastecimiento: "Abastecimiento",
        alertas: "Alertas",
        movimientos: "Movimientos"
    };
    document.getElementById("viewTitle").textContent = titles[view] || "Inventario";
}

function applyRoleAccess() {
    const role = currentRole();
    const allowedViews = {
        ADMIN: ["dashboard", "usuarios", "productos", "proveedores", "operaciones", "abastecimiento", "alertas", "movimientos"],
        COMPRAS: ["productos", "proveedores", "operaciones", "abastecimiento", "alertas"],
        VENDEDOR: ["productos", "operaciones"],
        CONTADOR: ["dashboard", "productos", "movimientos"]
    }[role] || ["productos"];

    document.querySelectorAll(".nav-item").forEach((button) => {
        button.hidden = !allowedViews.includes(button.dataset.view);
    });

    document.getElementById("newProductBtn").hidden = role !== "ADMIN";
    document.getElementById("newSupplierBtn").hidden = !["ADMIN", "COMPRAS"].includes(role);
    document.getElementById("saleForm").hidden = !["ADMIN", "VENDEDOR"].includes(role);
    document.getElementById("purchaseForm").hidden = !["ADMIN", "COMPRAS"].includes(role);
    document.getElementById("newSupplyBtn").hidden = !["ADMIN", "COMPRAS"].includes(role);
    document.getElementById("historyAlertsBtn").hidden = !["ADMIN", "COMPRAS"].includes(role);
    document.getElementById("exportBtn").hidden = !["ADMIN", "CONTADOR"].includes(role);

    if (!allowedViews.includes(state.activeView)) {
        setView(allowedViews[0]);
    }
}

function currentRole() {
    return state.user?.role || "";
}

function roleLabel(role) {
    return {
        ADMIN: "Administrador",
        COMPRAS: "Encargado de compras",
        VENDEDOR: "Vendedor",
        CONTADOR: "Contador"
    }[role] || role || "-";
}

function fillProductSelects() {
    const saleTerm = document.getElementById("saleProductSearch")?.value.trim().toLowerCase() || "";
    const purchaseTerm = document.getElementById("purchaseProductSearch")?.value.trim().toLowerCase() || "";
    document.getElementById("saleProduct").innerHTML = productOptions(saleTerm);
    document.getElementById("purchaseProduct").innerHTML = productOptions(purchaseTerm);
    const supplyProduct = document.getElementById("supplyProduct");
    if (supplyProduct) supplyProduct.innerHTML = productOptions("");
}

function productOptions(term) {
    const filtered = term
        ? state.products.filter((product) => productMatches(product, term))
        : state.products;

    return filtered.map((product) => (
        `<option value="${product.id}">${escapeHtml(product.codigo)} - ${escapeHtml(product.nombre)}</option>`
    )).join("") || `<option value="">No hay productos disponibles</option>`;
}

function productMatches(product, term) {
    return ["codigo", "nombre", "categoria", "descripcion"].some((key) =>
        String(product[key] || "").toLowerCase().includes(term)
    );
}

function fillSupplierSelect() {
    const options = state.suppliers.map((supplier) => (
        `<option value="${supplier.id}">${escapeHtml(supplier.nombre)}</option>`
    )).join("");
    document.getElementById("purchaseSupplier").innerHTML = options;
    const supplySupplier = document.getElementById("supplySupplier");
    if (supplySupplier) supplySupplier.innerHTML = options;
}

function filterItems(items, keys) {
    if (!state.search) return items;
    return items.filter((item) => keys.some((key) => String(item[key] || "").toLowerCase().includes(state.search)));
}

function formData(form) {
    return Object.fromEntries(new FormData(form).entries());
}

function fillForm(form, values) {
    Object.entries(values).forEach(([key, value]) => {
        if (form.elements[key]) form.elements[key].value = value ?? "";
    });
}

function setText(id, value) {
    const element = document.getElementById(id);
    if (element) element.textContent = value;
}

function moneyValue(value) {
    return money.format(Number(value || 0));
}

function formatDate(value) {
    if (!value) return "-";
    return new Intl.DateTimeFormat("es-CO", {
        dateStyle: "medium",
        timeStyle: "short"
    }).format(new Date(value));
}

function formatMonthLabel(value) {
    if (!value) return "-";
    const [year, month] = String(value).split("-");
    return `${month}/${String(year).slice(-2)}`;
}

function initials(value) {
    return String(value)
        .split(/\s+/)
        .filter(Boolean)
        .slice(0, 2)
        .map((part) => part[0])
        .join("")
        .toUpperCase() || "TF";
}

function emptyRow(colspan, message) {
    return `<tr><td colspan="${colspan}"><div class="empty-state">${message}</div></td></tr>`;
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

let toastTimer;
function toast(message) {
    const element = document.getElementById("toast");
    if (!element) return;
    element.textContent = message;
    element.classList.add("show");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => element.classList.remove("show"), 2600);
}
