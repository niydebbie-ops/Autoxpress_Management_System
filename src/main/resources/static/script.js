
// ==========================================
// AUTOXPRESS MANAGEMENT SYSTEM
// ==========================================

// API URLS
const API_URL = "/api/products";
const CUSTOMER_API_URL = "/api/customers";
const SALES_API_URL = "/api/sales";
const CLINIC_API_URL = "/api/clinic-services";
const SUPPLIER_API_URL = "/api/suppliers";
const IMPORT_BATCH_API_URL = "/api/import-batches";
const IMPORT_ITEM_API_URL = "/api/import-items";

// DATA ARRAYS
let allProducts = [];
let allCustomers = [];
let allSales = [];
let allClinicServices = [];
let allSuppliers = [];
let allImportBatches = [];
let allImportItems = [];
let editingProductId = null;
let editingCustomerId = null;
let editingSupplierId = null;
let editingSaleId = null;
let editingClinicServiceId = null;
let editingImportBatchId = null;
let editingImportItemId = null;

let csrfToken;
let csrfHeaderName = "X-XSRF-TOKEN";
let currentUserRole = null;

const ROLE_MODULE_ACCESS = {
    ADMIN: ["dashboard", "inventory", "sales", "customers", "clinic", "suppliers", "reports"],
    MANAGER: ["dashboard", "inventory", "sales", "customers", "clinic", "suppliers"],
    SALESPERSON: ["dashboard", "inventory", "sales", "customers", "clinic"]
};

// Business permissions are deliberately kept separate from module access.
// A user may be allowed to review a module without being allowed to change it.
const ROLE_PERMISSIONS = {
    ADMIN: {
        product: ["archive"], customer: ["archive"], supplier: ["archive"], sale: ["archive"], clinic: ["archive"], importBatch: ["archive"], importItem: ["archive"]
    },
    MANAGER: {
        product: ["create", "update"], customer: ["create", "update"],
        supplier: ["create", "update"], importBatch: ["create", "update"], importItem: ["create", "update"], sale: ["create", "update"], clinic: ["create", "update"]
    },
    SALESPERSON: {
        product: [], customer: ["create"], supplier: [], importBatch: [], importItem: [], sale: ["create"]
    }
};

function can(resource, action) {
    return (ROLE_PERMISSIONS[currentUserRole]?.[resource] || []).includes(action);
}

function permissionButtons(resource, id) {
    const buttons = [];
    if (can(resource, "update")) buttons.push(`<button type="button" class="table-action edit" data-action="edit-${resource}" data-id="${id}">Edit</button>`);
    if (can(resource, "delete")) buttons.push(`<button type="button" class="table-action delete" data-action="delete-${resource}" data-id="${id}">Delete</button>`);
    if (can(resource, "archive")) buttons.push(`<button type="button" class="table-action delete" data-action="archive-${resource}" data-id="${id}">Archive</button>`);
    return buttons.join(" ");
}

function applyBusinessPermissions() {
    const formRules = [
        ["productForm", "product"], ["customerForm", "customer"], ["supplierForm", "supplier"],
        ["importBatchForm", "importBatch"], ["importItemForm", "importItem"],
        ["salesForm", "sale"], ["clinicForm", "clinic"]
    ];
    formRules.forEach(([formId, resource]) => {
        const section = document.getElementById(formId)?.closest(".form-section");
        if (section) section.hidden = !can(resource, "create") && !can(resource, "update");
    });
    document.querySelectorAll(".table-actions").forEach(cell => {
        if (!cell.querySelector(".table-action")) cell.hidden = true;
    });
}

async function apiFetch(url, options = {}) {
    const requestOptions = { ...options, headers: { ...(options.headers || {}) } };
    const method = (requestOptions.method || "GET").toUpperCase();

    if (method !== "GET" && method !== "HEAD") {
        if (!csrfToken) {
            const csrfResponse = await fetch("/csrf");
            if (!csrfResponse.ok) throw new Error("Unable to prepare a secure request.");
            const csrfData = await csrfResponse.json();
            csrfToken = csrfData.token;
            csrfHeaderName = csrfData.headerName || "X-XSRF-TOKEN";
        }
        requestOptions.headers[csrfHeaderName] = csrfToken;
    }

    return fetch(url, requestOptions);
}


// ==========================================
// 1. PAGE NAVIGATION
// ==========================================

const MODULE_SECTIONS = [
    "dashboard", "inventory", "sales", "customers",
    "clinic", "suppliers", "reports"
];

function showSection(sectionId, updateUrl = true) {
    if (!MODULE_SECTIONS.includes(sectionId)) {
        sectionId = "dashboard";
    }

    document.querySelectorAll(".module-section").forEach(section => {
        section.style.display = "none";
    });

    const dashboard = document.getElementById("dashboard");
    const dashboardModules = document.querySelector(".dashboard-modules");

    if (dashboard) dashboard.style.display = "none";
    if (dashboardModules) dashboardModules.style.display = "none";

    if (sectionId === "dashboard") {
        if (dashboard) dashboard.style.display = "flex";
        if (dashboardModules) dashboardModules.style.display = "block";
    } else {
        const selectedSection = document.getElementById(sectionId);
        if (selectedSection) selectedSection.style.display = "block";
    }

    document.querySelectorAll(".sidebar-nav .nav-link").forEach(link => {
        link.classList.toggle(
            "active",
            link.getAttribute("href") === "#" + sectionId
        );
    });

    const titles = {
        dashboard: "AutoXpress Management System",
        inventory: "Inventory Management",
        sales: "Sales Management",
        customers: "Customer Management",
        clinic: "Tire Clinic",
        suppliers: "Suppliers & Imports",
        reports: "Business Reports"
    };

    const pageTitle = document.querySelector(".topbar h2");
    if (pageTitle) {
        pageTitle.textContent =
            titles[sectionId] || "AutoXpress Management System";
    }

    if (updateUrl && window.location.hash !== "#" + sectionId) {
        history.replaceState(null, "", "#" + sectionId);
    }
    window.scrollTo({ top: 0, behavior: "smooth" });

    if (sectionId === "inventory") loadProducts();
    if (sectionId === "customers") loadCustomers();
    if (sectionId === "sales") loadSales();
    if (sectionId === "clinic") loadClinicServices();
    if (sectionId === "suppliers") loadSuppliersModule();
    if (sectionId === "reports") loadReportsModule();
}

function initializeNavigation() {
    // Use one delegated handler so every current and future module link uses
    // the same navigation behavior.
    document.addEventListener("click", function(event) {
        const link = event.target.closest(".sidebar-nav a, .module-card");
        if (!link) return;

        const href = link.getAttribute("href");
        if (!href || !href.startsWith("#")) return;

        event.preventDefault();
        showSection(href.substring(1));
    });

    window.addEventListener("hashchange", function() {
        showSection(window.location.hash.substring(1), false);
    });

    const initialSection = window.location.hash.substring(1);
    showSection(initialSection, false);
}

async function refreshCurrentModule() {
    const sectionId = window.location.hash.substring(1) || "dashboard";

    if (sectionId === "inventory") return loadProducts();
    if (sectionId === "customers") return loadCustomers();
    if (sectionId === "sales") return loadSales();
    if (sectionId === "clinic") return loadClinicServices();
    if (sectionId === "suppliers") return loadSuppliersModule();
    if (sectionId === "reports") return loadReportsModule();

    // Refresh the data used by the dashboard and keep the user on it.
    await Promise.all([
        loadProducts(),
        loadCustomers(),
        loadSales(),
        loadClinicServices(),
        loadSuppliersModule()
    ]);
}

function initializeTableActions() {
    document.addEventListener("click", async event => {
        const button = event.target.closest(".table-action");
        if (!button) return;
        const id = button.dataset.id;
        try {
            if (button.dataset.action === "edit-product" && can("product", "update")) startProductEdit(id);
            if (button.dataset.action === "delete-product" && can("product", "delete")) await deleteProduct(id);
            if (button.dataset.action === "edit-customer" && can("customer", "update")) startCustomerEdit(id);
            if (button.dataset.action === "delete-customer" && can("customer", "delete")) await deleteCustomer(id);
            if (button.dataset.action === "edit-supplier" && can("supplier", "update")) startSupplierEdit(id);
            if (button.dataset.action === "edit-sale" && can("sale", "update")) startSaleEdit(id);
            if (button.dataset.action === "edit-clinic" && can("clinic", "update")) startClinicEdit(id);
            if (button.dataset.action === "edit-importBatch" && can("importBatch", "update")) startImportBatchEdit(id);
            if (button.dataset.action === "edit-importItem" && can("importItem", "update")) startImportItemEdit(id);
            if (button.dataset.action === "delete-supplier" && can("supplier", "delete")) await deleteSupplier(id);
            if (button.dataset.action === "archive-product" && can("product", "archive")) await archiveRecord("products", id, "product");
            if (button.dataset.action === "archive-customer" && can("customer", "archive")) await archiveRecord("customers", id, "customer");
            if (button.dataset.action === "archive-supplier" && can("supplier", "archive")) await archiveRecord("suppliers", id, "supplier");
            if (button.dataset.action === "archive-sale" && can("sale", "archive")) await archiveRecord("sales", id, "sale");
            if (button.dataset.action === "archive-clinic" && can("clinic", "archive")) await archiveRecord("clinic-services", id, "clinic");
            if (button.dataset.action === "archive-importBatch" && can("importBatch", "archive")) await archiveRecord("import-batches", id, "importBatch");
            if (button.dataset.action === "archive-importItem" && can("importItem", "archive")) await archiveRecord("import-items", id, "importItem");
        } catch (error) {
            console.error(error);
            const section = button.closest(".module-section");
            const message = section?.querySelector("p[id$='Message'], p[id='message']");
            showMessage(message, error.message, false);
        }
    });
}

async function archiveRecord(resourcePath, id, resource) {
    if (!confirm("Archive this record? It will be preserved but removed from active lists.")) return;
    const response = await apiFetch(`/api/${resourcePath}/${id}/archive`, { method: "PATCH" });
    if (!response.ok) throw new Error(await response.text() || "Record could not be archived.");
    await refreshCurrentModule();
}

async function initializeRoleAccess() {
    try {
        const response = await fetch("/api/account/me", {
            credentials: "same-origin",
            headers: { "Accept": "application/json" }
        });

        if (!response.ok) return;

        const user = await response.json();
        currentUserRole = String(user.role || "").toUpperCase();
        const allowedModules = ROLE_MODULE_ACCESS[currentUserRole] || ["dashboard"];

        document.querySelectorAll(".sidebar-nav a, .module-card").forEach(link => {
            const href = link.getAttribute("href") || "";
            const moduleId = href.startsWith("#") ? href.substring(1) : null;
            const allowed = href === "/users.html"
                ? currentUserRole === "ADMIN"
                : !moduleId || allowedModules.includes(moduleId);
            link.hidden = !allowed;
            link.style.display = allowed ? "" : "none";
        });

        const userLabel = document.getElementById("currentUserLabel");
        if (userLabel) {
            const displayName = user.fullName || user.username;
            const displayRole = user.role ? ` — ${user.role}` : "";
            userLabel.textContent = displayName + displayRole;
        }

        applyBusinessPermissions();
        // Re-render the active module after the role is known so action cells
        // are built from the same permissions as the forms.
        await refreshCurrentModule();

        const currentModule = window.location.hash.substring(1);
        if (currentModule && !allowedModules.includes(currentModule)) {
            showSection("dashboard");
        }
    } catch (error) {
        console.error("Unable to load user access details:", error);
        // Fail closed if the role cannot be loaded.
        document.querySelectorAll(".sidebar-nav a, .module-card").forEach(link => {
            const href = link.getAttribute("href") || "";
            const allowed = href === "#dashboard" || href === "/";
            link.hidden = !allowed;
            link.style.display = allowed ? "" : "none";
        });
    }
}


// ==========================================
// 2. INVENTORY MANAGEMENT
// ==========================================

async function loadProducts() {
    const message = document.getElementById("message");
    const tableBody = document.getElementById("productTable");
    if (!tableBody) return;

    if (message) message.textContent = "Loading products...";

    try {
        const response = await fetch(API_URL);
        if (!response.ok) throw new Error("Unable to retrieve products.");

        allProducts = await response.json();

        displayProducts(allProducts);
        updateProductSummary(allProducts);
        populateProductDropdown();

        if (message) {
            message.textContent =
                `Successfully loaded ${allProducts.length} products.`;
        }
    } catch (error) {
        console.error("Error loading products:", error);
        if (message) message.textContent = "Failed to load products. Check your server connection.";
        tableBody.innerHTML = "";
    }
}

function displayProducts(products) {
    const tableBody = document.getElementById("productTable");
    if (!tableBody) return;

    tableBody.innerHTML = "";

    if (!products.length) {
        tableBody.innerHTML = '<tr><td colspan="7">No products found.</td></tr>';
        return;
    }

    products.forEach(product => {
        const conditionClass =
            product.conditionStatus === "Brand New" ? "brand-new" : "used";

        const row = document.createElement("tr");
        row.innerHTML = `
            <td>${product.productId}</td>
            <td>${escapeHTML(product.productName)}</td>
            <td>${product.categoryId}</td>
            <td>${escapeHTML(product.brand || "N/A")}</td>
            <td><span class="condition ${conditionClass}">
                ${escapeHTML(product.conditionStatus)}
            </span></td>
            <td>${escapeHTML(product.description || "N/A")}</td>
            <td class="table-actions">
                ${permissionButtons("product", product.productId)}
            </td>
        `;
        tableBody.appendChild(row);
    });
}

function initializeSalesForm() {
    const form = document.getElementById("salesForm");
    if (!form) return;

    form.addEventListener("submit", async function(event) {
        event.preventDefault();
        if (!can("sale", "create")) return;

        const message = document.getElementById("salesFormMessage");
        const button = this.querySelector("button[type='submit']");
        const totalAmount = Number(document.getElementById("saleTotalAmount").value);
        const paymentType = document.getElementById("salePaymentType").value;
        const amountPaidInput = document.getElementById("saleAmountPaid").value;
        const sale = {
            customerId: Number(document.getElementById("saleCustomerId").value),
            saleDate: document.getElementById("saleDate").value
                ? `${document.getElementById("saleDate").value}T00:00:00` : null,
            paymentType,
            totalAmount,
            amountPaid: amountPaidInput === ""
                ? (paymentType === "Cash" ? totalAmount : 0)
                : Number(amountPaidInput),
            saleStatus: document.getElementById("saleStatus").value
        };

        if (!sale.customerId || !sale.paymentType || sale.totalAmount < 0 ||
            sale.amountPaid < 0 || sale.amountPaid > sale.totalAmount || !sale.saleStatus ||
            (editingSaleId && !sale.saleDate)) {
            showMessage(message, "Amount paid must be between zero and the total amount.", false);
            return;
        }

        button.disabled = true;
        button.textContent = "Saving...";

        try {
            const response = await apiFetch(editingSaleId ? `${SALES_API_URL}/${editingSaleId}` : SALES_API_URL, {
                method: editingSaleId ? "PUT" : "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(sale)
            });

            const result = await response.text();
            if (!response.ok) throw new Error(result || "Could not save the sale.");

            this.reset();
            showMessage(message, editingSaleId ? "Sale updated successfully!" : "Sale added successfully!", true);
            editingSaleId = null;
            await loadSales();
        } catch (error) {
            console.error(error);
            showMessage(message, "Failed to add sale: " + error.message, false);
        } finally {
            button.disabled = false;
            button.textContent = "Add Sale";
        }
    });
}

function startSaleEdit(id) {
    const sale = allSales.find(item => String(item.saleId) === String(id));
    if (!sale) return;
    const saleDay = String(sale.saleDate).substring(0, 10);
    const today = new Date().toISOString().substring(0, 10);
    if (saleDay >= today) {
        showMessage(document.getElementById("salesMessage"), "Only sales dated before today can be edited.", false);
        return;
    }
    editingSaleId = sale.saleId;
    document.getElementById("saleCustomerId").value = sale.customerId;
    document.getElementById("saleDate").value = saleDay;
    document.getElementById("salePaymentType").value = sale.paymentType;
    document.getElementById("saleTotalAmount").value = sale.totalAmount;
    document.getElementById("saleAmountPaid").value = sale.amountPaid || 0;
    document.getElementById("saleStatus").value = sale.saleStatus;
    document.querySelector("#salesForm button[type='submit']").textContent = "Update Sale";
    document.getElementById("salesForm").scrollIntoView({ behavior: "smooth" });
}

function updateProductSummary(products) {
    setText("totalProducts", products.length);
    setText("newProducts", products.filter(p => p.conditionStatus === "Brand New").length);
    setText("usedProducts", products.filter(p => p.conditionStatus === "Used").length);
}

function initializeProductSearch() {
    const input = document.getElementById("searchInput");
    if (!input) return;

    input.addEventListener("input", function() {
        const value = this.value.toLowerCase();

        displayProducts(allProducts.filter(product =>
            String(product.productId).includes(value) ||
            (product.productName || "").toLowerCase().includes(value) ||
            String(product.categoryId).includes(value) ||
            (product.brand || "").toLowerCase().includes(value) ||
            (product.conditionStatus || "").toLowerCase().includes(value)
        ));
    });
}

function initializeProductForm() {
    const form = document.getElementById("productForm");
    if (!form) return;

    form.addEventListener("submit", async function(event) {
        event.preventDefault();
        if (editingProductId ? !can("product", "update") : !can("product", "create")) return;

        const message = document.getElementById("formMessage");
        const button = this.querySelector("button[type='submit']");

        const product = {
            productName: document.getElementById("productName").value.trim(),
            categoryId: Number(document.getElementById("categoryId").value),
            brand: document.getElementById("brand").value.trim(),
            conditionStatus: document.getElementById("conditionStatus").value,
            description: document.getElementById("description").value.trim()
        };

        if (!product.productName || !product.categoryId || !product.conditionStatus) {
            showMessage(message, "Please complete all required fields.", false);
            return;
        }

        button.disabled = true;
        button.textContent = "Saving...";

        try {
            const response = await apiFetch(editingProductId ? `${API_URL}/${editingProductId}` : API_URL, {
                method: editingProductId ? "PUT" : "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(product)
            });

            const result = await response.text();
            if (!response.ok) throw new Error(result || "Could not save the product.");

            showMessage(message, editingProductId ? "Product updated successfully!" : "Product added successfully!", true);
            this.reset();
            editingProductId = null;
            button.textContent = "Add Product";
            await loadProducts();
        } catch (error) {
            console.error(error);
            showMessage(message, "Failed to add product: " + error.message, false);
        } finally {
            button.disabled = false;
            button.textContent = "Add Product";
        }
    });

    form.addEventListener("reset", () => {
        editingProductId = null;
        form.querySelector("button[type='submit']").textContent = "Add Product";
    });
}

function startProductEdit(productId) {
    const product = allProducts.find(item => Number(item.productId) === Number(productId));
    if (!product) return;
    editingProductId = product.productId;
    document.getElementById("productName").value = product.productName || "";
    document.getElementById("categoryId").value = product.categoryId || "";
    document.getElementById("brand").value = product.brand || "";
    document.getElementById("conditionStatus").value = product.conditionStatus || "";
    document.getElementById("description").value = product.description || "";
    document.querySelector("#productForm button[type='submit']").textContent = "Update Product";
    document.getElementById("productForm").scrollIntoView({ behavior: "smooth" });
}

async function deleteProduct(productId) {
    if (!confirm("Delete this product? This cannot be undone.")) return;
    const response = await apiFetch(`${API_URL}/${productId}`, { method: "DELETE" });
    if (!response.ok) throw new Error(await response.text() || "Product could not be deleted.");
    await loadProducts();
}


// ==========================================
// 3. CUSTOMER MANAGEMENT
// ==========================================

async function loadCustomers() {
    const message = document.getElementById("customerMessage");
    const tableBody = document.getElementById("customerTable");
    if (!tableBody) return;

    if (message) message.textContent = "Loading customers...";

    try {
        const response = await fetch(CUSTOMER_API_URL, { cache: "no-store" });
        if (!response.ok) throw new Error("Unable to retrieve customers.");

        allCustomers = await response.json();
        displayCustomers(allCustomers);
        updateCustomerSummary(allCustomers);

        if (message) message.textContent = `Successfully loaded ${allCustomers.length} customers.`;
    } catch (error) {
        console.error(error);
        if (message) message.textContent = "Failed to load customers. Check your server connection.";
        tableBody.innerHTML = '<tr><td colspan="8">Unable to load customers.</td></tr>';
    }
}

function displayCustomers(customers) {
    const tableBody = document.getElementById("customerTable");
    if (!tableBody) return;

    tableBody.innerHTML = "";

    if (!customers.length) {
        tableBody.innerHTML = '<tr><td colspan="8">No customers found.</td></tr>';
        return;
    }

    customers.forEach(customer => {
        const typeClass =
            customer.customerType === "Organization" ? "organization" : "individual";

        const row = document.createElement("tr");
        row.innerHTML = `
            <td>${customer.customerId}</td>
            <td>${escapeHTML(customer.customerName)}</td>
            <td><span class="condition ${typeClass}">
                ${escapeHTML(customer.customerType)}
            </span></td>
            <td>${escapeHTML(customer.phone || "N/A")}</td>
            <td>${escapeHTML(customer.email || "N/A")}</td>
            <td>${escapeHTML(customer.address || "N/A")}</td>
            <td>${escapeHTML(customer.recordedBy || customer.recorded_by || "Unknown")}</td>
            <td class="table-actions">
                ${permissionButtons("customer", customer.customerId)}
            </td>
        `;
        tableBody.appendChild(row);
    });
}

function updateCustomerSummary(customers) {
    setText("totalCustomers", customers.length);
    setText("individualCustomers", customers.filter(c => c.customerType === "Individual").length);
    setText("organizationCustomers", customers.filter(c => c.customerType === "Organization").length);
}

function initializeCustomerSearch() {
    const input = document.getElementById("customerSearchInput");
    if (!input) return;

    input.addEventListener("input", function() {
        const value = this.value.toLowerCase();

        displayCustomers(allCustomers.filter(customer =>
            String(customer.customerId).includes(value) ||
            (customer.customerName || "").toLowerCase().includes(value) ||
            (customer.customerType || "").toLowerCase().includes(value) ||
            (customer.phone || "").toLowerCase().includes(value) ||
            (customer.email || "").toLowerCase().includes(value) ||
            (customer.address || "").toLowerCase().includes(value) ||
            (customer.recordedBy || customer.recorded_by || "").toLowerCase().includes(value)
        ));
    });
}

function initializeCustomerForm() {
    const form = document.getElementById("customerForm");
    if (!form) return;

    form.addEventListener("submit", async function(event) {
        event.preventDefault();
        if (editingCustomerId ? !can("customer", "update") : !can("customer", "create")) return;

        const message = document.getElementById("customerFormMessage");
        const button = this.querySelector("button[type='submit']");

        const customer = {
            customerName: document.getElementById("customerName").value.trim(),
            customerType: document.getElementById("customerType").value,
            phone: document.getElementById("customerPhone").value.trim(),
            email: document.getElementById("customerEmail").value.trim(),
            address: document.getElementById("customerAddress").value.trim()
        };

        if (!customer.customerName || !customer.customerType) {
            showMessage(message, "Please enter the customer name and type.", false);
            return;
        }

        button.disabled = true;
        button.textContent = "Saving...";

        try {
            const response = await apiFetch(editingCustomerId ? `${CUSTOMER_API_URL}/${editingCustomerId}` : CUSTOMER_API_URL, {
                method: editingCustomerId ? "PUT" : "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(customer)
            });

            const result = await response.text();
            if (!response.ok) throw new Error(result || "Could not register customer.");

            showMessage(message, editingCustomerId ? "Customer updated successfully!" : "Customer registered successfully!", true);
            this.reset();
            editingCustomerId = null;
            button.textContent = "Register Customer";
            await loadCustomers();
        } catch (error) {
            console.error(error);
            showMessage(message, "Failed to register customer: " + error.message, false);
        } finally {
            button.disabled = false;
            button.textContent = "Register Customer";
        }
    });

    form.addEventListener("reset", () => {
        editingCustomerId = null;
        form.querySelector("button[type='submit']").textContent = "Register Customer";
    });
}

function startCustomerEdit(customerId) {
    const customer = allCustomers.find(item => Number(item.customerId) === Number(customerId));
    if (!customer) return;
    editingCustomerId = customer.customerId;
    document.getElementById("customerName").value = customer.customerName || "";
    document.getElementById("customerType").value = customer.customerType || "";
    document.getElementById("customerPhone").value = customer.phone || "";
    document.getElementById("customerEmail").value = customer.email || "";
    document.getElementById("customerAddress").value = customer.address || "";
    document.querySelector("#customerForm button[type='submit']").textContent = "Update Customer";
    document.getElementById("customerForm").scrollIntoView({ behavior: "smooth" });
}

async function deleteCustomer(customerId) {
    if (!confirm("Delete this customer? Customers with transactions cannot be deleted.")) return;
    const response = await apiFetch(`${CUSTOMER_API_URL}/${customerId}`, { method: "DELETE" });
    if (!response.ok) throw new Error(await response.text() || "Customer could not be deleted.");
    await loadCustomers();
}


// ==========================================
// 4. SALES MANAGEMENT
// ==========================================

async function loadSales() {
    const message = document.getElementById("salesMessage");
    const tableBody = document.getElementById("salesTable");
    if (!tableBody) return;

    if (message) message.textContent = "Loading sales...";

    try {
        const response = await fetch(SALES_API_URL, { cache: "no-store" });
        if (!response.ok) throw new Error("Unable to retrieve sales.");

        allSales = await response.json();
        displaySales(allSales);
        updateSalesSummary(allSales);

        if (message) message.textContent = `Successfully loaded ${allSales.length} sales.`;
    } catch (error) {
        console.error(error);
        if (message) message.textContent = "Failed to load sales. Check your server connection.";
        tableBody.innerHTML = "";
    }
}

function displaySales(sales) {
    const tableBody = document.getElementById("salesTable");
    if (!tableBody) return;

    tableBody.innerHTML = "";

    if (!sales.length) {
        tableBody.innerHTML = '<tr><td colspan="10">No sales found.</td></tr>';
        return;
    }

    sales.forEach(sale => {
        const saleDate = sale.saleDate ? new Date(sale.saleDate).toLocaleString() : "N/A";
        const paymentClass = sale.paymentType === "Cash" ? "brand-new" : "used";
        const statusClass = sale.saleStatus === "Completed"
            ? "brand-new"
            : sale.saleStatus === "Pending" ? "used" : "";

        const amount = Number(sale.totalAmount || 0).toLocaleString("en-UG", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });
        const amountPaid = Number(sale.amountPaid || 0);
        const totalAmount = Number(sale.totalAmount || 0);
        const amountDue = Math.max(0, totalAmount - amountPaid).toLocaleString("en-UG", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });
        const paymentStatus = sale.paymentType === "Cash" || amountPaid >= totalAmount
            ? "Paid" : amountPaid > 0 ? "Partially" : "Pending";
        const paymentStatusClass = paymentStatus === "Paid"
            ? "brand-new" : paymentStatus === "Partially" ? "used" : "";

        const row = document.createElement("tr");
        row.innerHTML = `
            <td>${sale.saleId}</td>
            <td>${sale.customerId}</td>
            <td>${escapeHTML(saleDate)}</td>
            <td><span class="condition ${paymentClass}">${escapeHTML(sale.paymentType)}</span></td>
            <td>UGX ${amount}</td>
            <td>UGX ${amountDue}</td>
            <td><span class="condition ${paymentStatusClass}">${paymentStatus}</span></td>
            <td><span class="condition ${statusClass}">${escapeHTML(sale.saleStatus)}</span></td>
            <td>${escapeHTML(sale.recordedBy || sale.recorded_by || "Unknown")}</td>
            <td class="table-actions">${permissionButtons("sale", sale.saleId)}</td>
        `;
        tableBody.appendChild(row);
    });
}

function updateSalesSummary(sales) {
    const totalValue = sales.reduce((sum, sale) => sum + Number(sale.totalAmount || 0), 0);

    setText("totalSales", sales.length);
    setText("cashSales", sales.filter(s => s.paymentType === "Cash").length);
    setText("creditSales", sales.filter(s => s.paymentType === "Credit").length);
    setText("totalRevenue", "UGX " + totalValue.toLocaleString("en-UG"));
}

function initializeSalesSearch() {
    const input = document.getElementById("salesSearchInput");
    if (!input) return;

    input.addEventListener("input", function() {
        const value = this.value.toLowerCase();

        displaySales(allSales.filter(sale =>
            String(sale.saleId).includes(value) ||
            String(sale.customerId).includes(value) ||
            (sale.paymentType || "").toLowerCase().includes(value) ||
            (sale.saleStatus || "").toLowerCase().includes(value) ||
            (sale.recordedBy || "").toLowerCase().includes(value) ||
            String(sale.totalAmount).includes(value)
        ));
    });
}


// ==========================================
// 5. TIRE CLINIC MANAGEMENT
// ==========================================

async function loadClinicServices() {
    const message = document.getElementById("clinicMessage");
    const tableBody = document.getElementById("clinicTable");
    if (!tableBody) return;

    if (message) message.textContent = "Loading clinic services...";

    try {
        const response = await fetch(CLINIC_API_URL);
        if (!response.ok) throw new Error("Unable to retrieve clinic services.");

        allClinicServices = await response.json();
        displayClinicServices(allClinicServices);
        updateClinicSummary(allClinicServices);

        if (message) message.textContent = `Successfully loaded ${allClinicServices.length} clinic services.`;
    } catch (error) {
        console.error(error);
        if (message) message.textContent = "Failed to load clinic services. Check your server connection.";
        tableBody.innerHTML = '<tr><td colspan="10">Unable to load clinic services.</td></tr>';
    }
}

function displayClinicServices(services) {
    const tableBody = document.getElementById("clinicTable");
    if (!tableBody) return;

    tableBody.innerHTML = "";

    if (!services.length) {
        tableBody.innerHTML = '<tr><td colspan="10">No clinic services found.</td></tr>';
        return;
    }

    services.forEach(service => {
        const serviceDate = service.serviceDate
            ? new Date(service.serviceDate).toLocaleString("en-UG")
            : "N/A";

        const charge = Number(service.serviceCharge || 0).toLocaleString("en-UG", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });

        const statusClass = service.serviceStatus === "Completed" ? "brand-new" : "used";

        const row = document.createElement("tr");
        row.innerHTML = `
            <td>${service.serviceId}</td>
            <td>${service.customerId}</td>
            <td>${escapeHTML(service.vehicleRegistration || "N/A")}</td>
            <td>${escapeHTML(service.tireDescription || "N/A")}</td>
            <td>${escapeHTML(service.serviceDescription || "N/A")}</td>
            <td>${escapeHTML(serviceDate)}</td>
            <td>UGX ${charge}</td>
            <td>UGX ${Number(service.serviceChargeDue ?? service.serviceCharge ?? 0).toLocaleString("en-UG", {minimumFractionDigits: 2, maximumFractionDigits: 2})}</td>
            <td><span class="condition ${statusClass}">${escapeHTML(service.serviceStatus || "N/A")}</span></td>
            <td class="table-actions">${permissionButtons("clinic", service.serviceId)}</td>
        `;
        tableBody.appendChild(row);
    });
}

function startClinicEdit(id) {
    const service = allClinicServices.find(item => String(item.serviceId) === String(id));
    if (!service) return;
    editingClinicServiceId = service.serviceId;
    document.getElementById("clinicCustomerId").value = service.customerId || "";
    document.getElementById("clinicVehicleRegistration").value = service.vehicleRegistration || "";
    document.getElementById("clinicTireDescription").value = service.tireDescription || "";
    document.getElementById("clinicServiceDescription").value = service.serviceDescription || "";
    document.getElementById("clinicServiceDate").value = (service.serviceDate || "").slice(0, 16);
    document.getElementById("clinicServiceCharge").value = service.serviceCharge || 0;
    document.getElementById("clinicAmountPaid").value = service.amountPaid ?? 0;
    document.getElementById("clinicServiceStatus").value = service.serviceStatus || "Pending";
    document.querySelector("#clinicForm button[type='submit']").textContent = "Update Service";
    document.getElementById("clinicForm").scrollIntoView({ behavior: "smooth" });
}

function updateClinicSummary(services) {
    const charges = services.reduce((sum, service) => sum + Number(service.serviceCharge || 0), 0);

    setText("totalClinicServices", services.length);
    setText("pendingClinicServices", services.filter(s => s.serviceStatus === "Pending").length);
    setText("completedClinicServices", services.filter(s => s.serviceStatus === "Completed").length);
    setText("totalClinicCharges", "UGX " + charges.toLocaleString("en-UG"));
}

function initializeClinicSearch() {
    const input = document.getElementById("clinicSearchInput");
    if (!input) return;

    input.addEventListener("input", function() {
        const value = this.value.toLowerCase();

        displayClinicServices(allClinicServices.filter(service =>
            String(service.serviceId).includes(value) ||
            String(service.customerId).includes(value) ||
            (service.vehicleRegistration || "").toLowerCase().includes(value) ||
            (service.tireDescription || "").toLowerCase().includes(value) ||
            (service.serviceDescription || "").toLowerCase().includes(value) ||
            (service.serviceStatus || "").toLowerCase().includes(value)
        ));
    });
}

function initializeClinicForm() {
    const form = document.getElementById("clinicForm");
    if (!form) return;

    loadClinicCustomerOptions();

    const dateInput = document.getElementById("clinicServiceDate");
    const clinicDateTime = () => dateInput.value.length === 16
        ? dateInput.value + ":00"
        : dateInput.value;
    if (dateInput && !dateInput.value) {
        const now = new Date();
        now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
        dateInput.value = now.toISOString().slice(0, 16);
    }

    form.addEventListener("submit", async function(event) {
        event.preventDefault();
        if (!can("clinic", "create")) return;

        const message = document.getElementById("clinicFormMessage");
        const button = this.querySelector("button[type='submit']");
        const service = {
            customerId: Number(document.getElementById("clinicCustomerId").value),
            vehicleRegistration: document.getElementById("clinicVehicleRegistration").value.trim(),
            tireDescription: document.getElementById("clinicTireDescription").value.trim(),
            serviceDescription: document.getElementById("clinicServiceDescription").value.trim(),
            serviceDate: clinicDateTime(),
            serviceCharge: Number(document.getElementById("clinicServiceCharge").value),
            amountPaid: Number(document.getElementById("clinicAmountPaid").value),
            serviceStatus: document.getElementById("clinicServiceStatus").value
        };

        if (!service.customerId || !service.vehicleRegistration || !service.tireDescription ||
            !service.serviceDescription || !service.serviceDate || service.serviceCharge < 0 || service.amountPaid < 0 || service.amountPaid > service.serviceCharge) {
            showMessage(message, "Please complete all required fields.", false);
            return;
        }

        button.disabled = true;
        button.textContent = "Recording...";
        try {
            const response = await apiFetch(editingClinicServiceId ? `${CLINIC_API_URL}/${editingClinicServiceId}` : CLINIC_API_URL, {
                method: editingClinicServiceId ? "PUT" : "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(service)
            });
            const result = await response.text();
            if (!response.ok) throw new Error(result || "Clinic service could not be recorded.");
            showMessage(message, editingClinicServiceId ? "Tire clinic service updated successfully!" : "Tire clinic service recorded successfully!", true);
            this.reset();
            editingClinicServiceId = null;
            const now = new Date();
            now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
            dateInput.value = now.toISOString().slice(0, 16);
            await loadClinicServices();
        } catch (error) {
            console.error(error);
            showMessage(message, (editingClinicServiceId ? "Failed to update clinic service: " : "Failed to record clinic service: ") + error.message, false);
        } finally {
            button.disabled = false;
            button.textContent = editingClinicServiceId ? "Update Service" : "Record Service";
        }
    });

    form.addEventListener("reset", () => {
        editingClinicServiceId = null;
        form.querySelector("button[type='submit']").textContent = "Record Service";
    });
}

async function loadClinicCustomerOptions() {
    const select = document.getElementById("clinicCustomerId");
    if (!select) return;
    try {
        const response = await fetch(CUSTOMER_API_URL, { cache: "no-store" });
        if (!response.ok) throw new Error("Unable to load customers.");
        const customers = await response.json();
        select.innerHTML = '<option value="">Select customer</option>' + customers.map(customer =>
            `<option value="${customer.customerId}">${escapeHTML(customer.customerName)} (ID: ${customer.customerId})</option>`
        ).join("");
    } catch (error) {
        console.error(error);
    }
}


// ==========================================
// 6. SUPPLIERS & IMPORTS MANAGEMENT
// ==========================================

async function loadSuppliersModule() {
    await Promise.all([
        loadSuppliers(),
        loadImportBatches(),
        loadImportItems(),
        loadProducts()
    ]);
}

// 6.1 SUPPLIERS

async function loadSuppliers() {
    const message = document.getElementById("supplierMessage");
    const tableBody = document.getElementById("supplierTable");
    if (!tableBody) return;

    if (message) message.textContent = "Loading suppliers...";

    try {
        const response = await fetch(SUPPLIER_API_URL);
        if (!response.ok) throw new Error("Unable to retrieve suppliers.");

        allSuppliers = await response.json();
        displaySuppliers(allSuppliers);
        updateSupplierSummary();
        populateSupplierDropdown();

        if (message) message.textContent = `Successfully loaded ${allSuppliers.length} suppliers.`;
    } catch (error) {
        console.error(error);
        if (message) message.textContent = "Failed to load suppliers.";
        tableBody.innerHTML = '<tr><td colspan="7">Unable to load suppliers.</td></tr>';
    }
}

function displaySuppliers(suppliers) {
    const tableBody = document.getElementById("supplierTable");
    if (!tableBody) return;

    tableBody.innerHTML = "";

    if (!suppliers.length) {
        tableBody.innerHTML = '<tr><td colspan="7">No suppliers found.</td></tr>';
        return;
    }

    suppliers.forEach(supplier => {
        const row = document.createElement("tr");
        row.innerHTML = `
            <td>${supplier.supplierId}</td>
            <td>${escapeHTML(supplier.supplierName)}</td>
            <td>${escapeHTML(supplier.country || "N/A")}</td>
            <td>${escapeHTML(supplier.phone || "N/A")}</td>
            <td>${escapeHTML(supplier.email || "N/A")}</td>
            <td>${escapeHTML(supplier.address || "N/A")}</td>
            <td class="table-actions">
                ${permissionButtons("supplier", supplier.supplierId)}
            </td>
        `;
        tableBody.appendChild(row);
    });
}

function updateSupplierSummary() {
    setText("supplierCount", allSuppliers.length);
}

function populateSupplierDropdown() {
    const dropdown = document.getElementById("batchSupplierId");
    if (!dropdown) return;

    dropdown.innerHTML = '<option value="">Select Supplier</option>';

    allSuppliers.forEach(supplier => {
        const option = document.createElement("option");
        option.value = supplier.supplierId;
        option.textContent = supplier.supplierName + " - " + (supplier.country || "Unknown country");
        dropdown.appendChild(option);
    });
}

function initializeSupplierSearch() {
    const input = document.getElementById("supplierSearchInput");
    if (!input) return;

    input.addEventListener("input", function() {
        const value = this.value.toLowerCase();

        displaySuppliers(allSuppliers.filter(supplier =>
            String(supplier.supplierId).includes(value) ||
            (supplier.supplierName || "").toLowerCase().includes(value) ||
            (supplier.country || "").toLowerCase().includes(value) ||
            (supplier.phone || "").toLowerCase().includes(value) ||
            (supplier.email || "").toLowerCase().includes(value)
        ));
    });
}

function initializeSupplierForm() {
    const form = document.getElementById("supplierForm");
    if (!form) return;

    form.addEventListener("submit", async function(event) {
        event.preventDefault();
        if (editingSupplierId ? !can("supplier", "update") : !can("supplier", "create")) return;

        const message = document.getElementById("supplierFormMessage");
        const button = this.querySelector("button[type='submit']");

        const supplier = {
            supplierName: document.getElementById("supplierName").value.trim(),
            country: document.getElementById("supplierCountry").value.trim(),
            phone: document.getElementById("supplierPhone").value.trim(),
            email: document.getElementById("supplierEmail").value.trim(),
            address: document.getElementById("supplierAddress").value.trim()
        };

        if (!supplier.supplierName) {
            showMessage(message, "Supplier name is required.", false);
            return;
        }

        button.disabled = true;
        button.textContent = "Saving...";

        try {
            const response = await apiFetch(editingSupplierId ? `${SUPPLIER_API_URL}/${editingSupplierId}` : SUPPLIER_API_URL, {
                method: editingSupplierId ? "PUT" : "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(supplier)
            });

            const result = await response.text();
            if (!response.ok) throw new Error(result || "Could not register supplier.");

            showMessage(message, editingSupplierId ? "Supplier updated successfully!" : "Supplier registered successfully!", true);
            this.reset();
            editingSupplierId = null;
            button.textContent = "Register Supplier";
            await loadSuppliers();
        } catch (error) {
            console.error(error);
            showMessage(message, (editingSupplierId ? "Failed to update supplier: " : "Failed to register supplier: ") + error.message, false);
        } finally {
            button.disabled = false;
            button.textContent = "Register Supplier";
        }
    });

    form.addEventListener("reset", () => {
        editingSupplierId = null;
        form.querySelector("button[type='submit']").textContent = "Register Supplier";
    });
}

function startSupplierEdit(supplierId) {
    const supplier = allSuppliers.find(item => Number(item.supplierId) === Number(supplierId));
    if (!supplier) return;
    editingSupplierId = supplier.supplierId;
    document.getElementById("supplierName").value = supplier.supplierName || "";
    document.getElementById("supplierCountry").value = supplier.country || "";
    document.getElementById("supplierPhone").value = supplier.phone || "";
    document.getElementById("supplierEmail").value = supplier.email || "";
    document.getElementById("supplierAddress").value = supplier.address || "";
    document.querySelector("#supplierForm button[type='submit']").textContent = "Update Supplier";
    document.getElementById("supplierForm").scrollIntoView({ behavior: "smooth" });
}

async function deleteSupplier(supplierId) {
    if (!confirm("Delete this supplier? Suppliers with imports cannot be deleted.")) return;
    const response = await apiFetch(`${SUPPLIER_API_URL}/${supplierId}`, { method: "DELETE" });
    if (!response.ok) throw new Error(await response.text() || "Supplier could not be deleted.");
    await loadSuppliers();
}


// 6.2 IMPORT BATCHES

async function loadImportBatches() {
    const message = document.getElementById("batchMessage");
    const tableBody = document.getElementById("importBatchTable");
    if (!tableBody) return;

    if (message) message.textContent = "Loading import batches...";

    try {
        const response = await fetch(IMPORT_BATCH_API_URL);
        if (!response.ok) throw new Error("Unable to retrieve import batches.");

        allImportBatches = await response.json();
        displayImportBatches(allImportBatches);
        updateImportBatchSummary();
        populateBatchDropdown();

        if (message) message.textContent = `Successfully loaded ${allImportBatches.length} import batches.`;
    } catch (error) {
        console.error(error);
        if (message) message.textContent = "Failed to load import batches.";
        tableBody.innerHTML = '<tr><td colspan="5">Unable to load import batches.</td></tr>';
    }
}

function displayImportBatches(batches) {
    const tableBody = document.getElementById("importBatchTable");
    if (!tableBody) return;

    tableBody.innerHTML = "";

    if (!batches.length) {
        tableBody.innerHTML = '<tr><td colspan="6">No import batches found.</td></tr>';
        return;
    }

    batches.forEach(batch => {
        const row = document.createElement("tr");
        row.innerHTML = `
            <td>${batch.batchId}</td>
            <td>${batch.supplierId}</td>
            <td>${escapeHTML(batch.batchReference)}</td>
            <td>${escapeHTML(batch.importDate || "N/A")}</td>
            <td>${escapeHTML(batch.notes || "N/A")}</td>
            <td class="table-actions">${permissionButtons("importBatch", batch.batchId)}</td>
        `;
        tableBody.appendChild(row);
    });
}

function updateImportBatchSummary() {
    setText("importBatchCount", allImportBatches.length);
}

function populateBatchDropdown() {
    const dropdown = document.getElementById("itemBatchId");
    if (!dropdown) return;

    dropdown.innerHTML = '<option value="">Select Import Batch</option>';

    allImportBatches.forEach(batch => {
        const option = document.createElement("option");
        option.value = batch.batchId;
        option.textContent = `${batch.batchReference} (Batch ID: ${batch.batchId})`;
        dropdown.appendChild(option);
    });
}

function initializeBatchSearch() {
    const input = document.getElementById("batchSearchInput");
    if (!input) return;

    input.addEventListener("input", function() {
        const value = this.value.toLowerCase();

        displayImportBatches(allImportBatches.filter(batch =>
            String(batch.batchId).includes(value) ||
            String(batch.supplierId).includes(value) ||
            (batch.batchReference || "").toLowerCase().includes(value) ||
            (batch.importDate || "").toLowerCase().includes(value) ||
            (batch.notes || "").toLowerCase().includes(value)
        ));
    });
}

function initializeImportBatchForm() {
    const form = document.getElementById("importBatchForm");
    if (!form) return;

    form.addEventListener("submit", async function(event) {
        event.preventDefault();
        if (!can("importBatch", "create")) return;

        const message = document.getElementById("importBatchFormMessage");
        const button = this.querySelector("button[type='submit']");

        const batch = {
            supplierId: Number(document.getElementById("batchSupplierId").value),
            batchReference: document.getElementById("batchReference").value.trim(),
            importDate: document.getElementById("importDate").value,
            notes: document.getElementById("batchNotes").value.trim()
        };

        if (!batch.supplierId || !batch.batchReference || !batch.importDate) {
            showMessage(message, "Please complete all required import batch fields.", false);
            return;
        }

        button.disabled = true;
        button.textContent = "Saving...";

        try {
            const response = await apiFetch(editingImportBatchId ? `${IMPORT_BATCH_API_URL}/${editingImportBatchId}` : IMPORT_BATCH_API_URL, {
                method: editingImportBatchId ? "PUT" : "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(batch)
            });

            const result = await response.text();
            if (!response.ok) throw new Error(result || "Could not register import batch.");

            showMessage(message, editingImportBatchId ? "Import batch updated successfully!" : "Import batch registered successfully!", true);
            this.reset();
            editingImportBatchId = null;
            await loadImportBatches();
        } catch (error) {
            console.error(error);
            showMessage(message, "Failed to register import batch: " + error.message, false);
        } finally {
            button.disabled = false;
            button.textContent = "Register Import Batch";
        }
    });
}

function startImportBatchEdit(id) {
    const batch = allImportBatches.find(item => Number(item.batchId) === Number(id));
    if (!batch) return;
    editingImportBatchId = batch.batchId;
    document.getElementById("batchSupplierId").value = batch.supplierId || "";
    document.getElementById("batchReference").value = batch.batchReference || "";
    document.getElementById("importDate").value = batch.importDate || "";
    document.getElementById("batchNotes").value = batch.notes || "";
    document.querySelector("#importBatchForm button[type='submit']").textContent = "Update Import Batch";
    document.getElementById("importBatchForm").scrollIntoView({ behavior: "smooth" });
}


// 6.3 IMPORT ITEMS

async function loadImportItems() {
    const message = document.getElementById("importItemMessage");
    const tableBody = document.getElementById("importItemTable");
    if (!tableBody) return;

    if (message) message.textContent = "Loading imported products...";

    try {
        const response = await fetch(IMPORT_ITEM_API_URL);
        if (!response.ok) throw new Error("Unable to retrieve imported products.");

        allImportItems = await response.json();
        displayImportItems(allImportItems);
        updateImportItemSummary();

        if (message) message.textContent = `Successfully loaded ${allImportItems.length} imported products.`;
    } catch (error) {
        console.error(error);
        if (message) message.textContent = "Failed to load imported products.";
        tableBody.innerHTML = '<tr><td colspan="9">Unable to load imported products.</td></tr>';
    }
}

function displayImportItems(items) {
    const tableBody = document.getElementById("importItemTable");
    if (!tableBody) return;

    tableBody.innerHTML = "";

    if (!items.length) {
        tableBody.innerHTML = '<tr><td colspan="9">No imported products found.</td></tr>';
        return;
    }

    items.forEach(item => {
        const unitCost = Number(item.unitCost || 0).toLocaleString("en-UG", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });

        const sellingPrice = Number(item.sellingPrice || 0).toLocaleString("en-UG", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });

        const row = document.createElement("tr");
        row.innerHTML = `
            <td>${item.importItemId}</td>
            <td>${item.batchId}</td>
            <td>${item.productId}</td>
            <td>${item.quantityReceived}</td>
            <td>${item.quantityAvailable}</td>
            <td>${item.quantityUsed ?? (item.quantityReceived - item.quantityAvailable)}</td>
            <td>UGX ${unitCost}</td>
            <td>UGX ${sellingPrice}</td>
            <td class="table-actions">${permissionButtons("importItem", item.importItemId)}</td>
        `;
        tableBody.appendChild(row);
    });
}

function updateImportItemSummary() {
    const availableQuantity = allImportItems.reduce(
        (sum, item) => sum + Number(item.quantityAvailable || 0), 0
    );

    setText("importedItemCount", allImportItems.length);
    setText("availableImportedQuantity", availableQuantity.toLocaleString("en-UG"));
}

function populateProductDropdown() {
    const dropdown = document.getElementById("itemProductId");
    if (!dropdown) return;

    dropdown.innerHTML = '<option value="">Select Product</option>';

    allProducts.forEach(product => {
        const option = document.createElement("option");
        option.value = product.productId;
        option.textContent = `${product.productName} (Product ID: ${product.productId})`;
        dropdown.appendChild(option);
    });
}

function initializeImportItemSearch() {
    const input = document.getElementById("importItemSearchInput");
    if (!input) return;

    input.addEventListener("input", function() {
        const value = this.value.toLowerCase();

        displayImportItems(allImportItems.filter(item =>
            String(item.importItemId).includes(value) ||
            String(item.batchId).includes(value) ||
            String(item.productId).includes(value) ||
            String(item.quantityReceived).includes(value) ||
            String(item.quantityAvailable).includes(value) ||
            String(item.unitCost).includes(value) ||
            String(item.sellingPrice).includes(value)
        ));
    });
}

function initializeImportItemForm() {
    const form = document.getElementById("importItemForm");
    if (!form) return;

    const receivedInput = document.getElementById("quantityReceived");
    const availableInput = document.getElementById("quantityAvailable");
    const usedInput = document.getElementById("quantityUsed");
    const syncAvailableQuantity = () => {
        const received = Number(receivedInput.value);
        if (Number.isInteger(received) && received > 0) {
            availableInput.max = received;
            const used = Number(usedInput.value) || 0;
            availableInput.value = Math.max(0, received - used);
        }
    };
    receivedInput.addEventListener("input", syncAvailableQuantity);
    usedInput.addEventListener("input", syncAvailableQuantity);

    form.addEventListener("submit", async function(event) {
        event.preventDefault();
        if (!can("importItem", "create")) return;

        const message = document.getElementById("importItemFormMessage");
        const button = this.querySelector("button[type='submit']");

        const item = {
            batchId: Number(document.getElementById("itemBatchId").value),
            productId: Number(document.getElementById("itemProductId").value),
            quantityReceived: Number(document.getElementById("quantityReceived").value),
            quantityAvailable: Number(document.getElementById("quantityAvailable").value),
            quantityUsed: Number(document.getElementById("quantityUsed").value),
            unitCost: Number(document.getElementById("unitCost").value),
            sellingPrice: Number(document.getElementById("sellingPrice").value)
        };

        if (
            !item.batchId ||
            !item.productId ||
            !Number.isInteger(item.quantityReceived) ||
            item.quantityReceived <= 0 ||
            item.quantityUsed < 0 ||
            item.quantityUsed > item.quantityReceived ||
            !Number.isInteger(item.quantityAvailable) ||
            item.quantityAvailable < 0 ||
            item.quantityAvailable > item.quantityReceived ||
            !Number.isFinite(item.unitCost) ||
            item.unitCost < 0 ||
            !Number.isFinite(item.sellingPrice) ||
            item.sellingPrice < 0
        ) {
            showMessage(
                message,
                `Check quantities: available (${item.quantityAvailable}) cannot exceed received (${item.quantityReceived}). Prices must be zero or greater.`,
                false
            );
            return;
        }

        button.disabled = true;
        button.textContent = "Saving...";

        try {
            const response = await apiFetch(editingImportItemId ? `${IMPORT_ITEM_API_URL}/${editingImportItemId}` : IMPORT_ITEM_API_URL, {
                method: editingImportItemId ? "PUT" : "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(item)
            });

            const result = await response.text();
            if (!response.ok) throw new Error(result || "Could not record imported product.");

            showMessage(message, editingImportItemId ? "Imported product updated successfully!" : "Imported product recorded successfully!", true);
            this.reset();
            editingImportItemId = null;
            await loadImportItems();
        } catch (error) {
            console.error(error);
            showMessage(message, "Failed to record imported product: " + error.message, false);
        } finally {
            button.disabled = false;
            button.textContent = "Record Imported Product";
        }
    });
}

function startImportItemEdit(id) {
    const item = allImportItems.find(entry => Number(entry.importItemId) === Number(id));
    if (!item) return;
    editingImportItemId = item.importItemId;
    document.getElementById("itemBatchId").value = item.batchId || "";
    document.getElementById("itemProductId").value = item.productId || "";
    document.getElementById("quantityReceived").value = item.quantityReceived || 0;
    document.getElementById("quantityAvailable").value = item.quantityAvailable || 0;
    document.getElementById("quantityUsed").value = item.quantityUsed ?? (item.quantityReceived - item.quantityAvailable);
    document.getElementById("unitCost").value = item.unitCost || 0;
    document.getElementById("sellingPrice").value = item.sellingPrice || 0;
    document.querySelector("#importItemForm button[type='submit']").textContent = "Update Imported Product";
    document.getElementById("importItemForm").scrollIntoView({ behavior: "smooth" });
}


// ==========================================
// 7. BUSINESS REPORTS
// ==========================================

// Reports are generated inside the existing element with id="reports".
// The report data comes from the existing API endpoints.

async function loadReportsModule() {
    const reportSection = document.getElementById("reports");
    if (!reportSection) return;
    if (currentUserRole && currentUserRole !== "ADMIN") {
        reportSection.innerHTML = "<div class=\"module-section\"><h3>Reports restricted</h3><p>Only Admin users can view system reports.</p></div>";
        return;
    }

    renderReportsLoading();

    try {
        const results = await Promise.all([
            fetch(API_URL),
            fetch(CUSTOMER_API_URL),
            fetch(SALES_API_URL),
            fetch(CLINIC_API_URL),
            fetch(SUPPLIER_API_URL),
            fetch(IMPORT_BATCH_API_URL),
            fetch(IMPORT_ITEM_API_URL)
        ]);

        const failedResponse = results.find(response => !response.ok);
        if (failedResponse) {
            throw new Error("One or more report data sources could not be loaded.");
        }

        const data = await Promise.all(results.map(response => response.json()));

        allProducts = data[0];
        allCustomers = data[1];
        allSales = data[2];
        allClinicServices = data[3];
        allSuppliers = data[4];
        allImportBatches = data[5];
        allImportItems = data[6];

        renderReports();
    } catch (error) {
        console.error("Error loading reports:", error);

        reportSection.innerHTML = `
            <div class="module-section">
                <h3>Business Reports</h3>
                <p style="color:#dc2626;">
                    Unable to load reports. Please check that the application
                    server is running and all API endpoints are available.
                </p>
                <button type="button" onclick="loadReportsModule()">Try Again</button>
            </div>
        `;
    }
}

function renderReportsLoading() {
    const section = document.getElementById("reports");
    if (!section) return;

    section.innerHTML = `
        <div class="module-section">
            <h3>Business Reports</h3>
            <p>Loading business data and preparing reports...</p>
        </div>
    `;
}

function renderReports() {
    const section = document.getElementById("reports");
    if (!section) return;

    section.innerHTML = `
        <div class="module-section">
            <div class="section-header">
                <div>
                    <h3>Business Reports</h3>
                    <p>Overview of AutoXpress business activities.</p>
                </div>
                <button type="button" id="printReportsButton">Print Reports</button>
            </div>

            <div class="form-section">
                <h3>Filter Reports by Date</h3>
                <div class="form-grid">
                    <div class="form-group">
                        <label for="reportStartDate">Start Date</label>
                        <input type="date" id="reportStartDate">
                    </div>
                    <div class="form-group">
                        <label for="reportEndDate">End Date</label>
                        <input type="date" id="reportEndDate">
                    </div>
                    <div class="form-group">
                        <label>&nbsp;</label>
                        <button type="button" id="applyReportFilter">Apply Filter</button>
                    </div>
                    <div class="form-group">
                        <label>&nbsp;</label>
                        <button type="button" id="clearReportFilter">Show All Dates</button>
                    </div>
                </div>
                <p id="reportFilterMessage"></p>
            </div>

            <div id="reportResults">
                ${buildReportContent(
        allProducts,
        allCustomers,
        allSales,
        allClinicServices,
        allSuppliers,
        allImportBatches,
        allImportItems
    )}
            </div>
        </div>
    `;

    document.getElementById("printReportsButton")
        .addEventListener("click", printReports);

    document.getElementById("applyReportFilter")
        .addEventListener("click", applyReportDateFilter);

    document.getElementById("clearReportFilter")
        .addEventListener("click", clearReportDateFilter);
}

function buildReportContent(
    products,
    customers,
    sales,
    clinicServices,
    suppliers,
    batches,
    importItems
) {
    const totalSalesValue = sales.reduce(
        (sum, sale) => sum + Number(sale.totalAmount || 0), 0
    );

    const completedSales = sales.filter(s => s.saleStatus === "Completed");
    const pendingSales = sales.filter(s => s.saleStatus === "Pending");
    const cancelledSales = sales.filter(s => s.saleStatus === "Cancelled");

    const completedSalesValue = completedSales.reduce(
        (sum, sale) => sum + Number(sale.totalAmount || 0), 0
    );

    const clinicCharges = clinicServices.reduce(
        (sum, service) => sum + Number(service.serviceCharge || 0), 0
    );

    const receivedQuantity = importItems.reduce(
        (sum, item) => sum + Number(item.quantityReceived || 0), 0
    );

    const availableQuantity = importItems.reduce(
        (sum, item) => sum + Number(item.quantityAvailable || 0), 0
    );

    const usedQuantity = receivedQuantity - availableQuantity;

    return `
        <div class="summary-cards">
            ${reportCard("Total Products", products.length)}
            ${reportCard("Total Customers", customers.length)}
            ${reportCard("Total Sales", sales.length)}
            ${reportCard("Total Suppliers", suppliers.length)}
            ${reportCard("Import Batches", batches.length)}
            ${reportCard("Clinic Services", clinicServices.length)}
        </div>

        <div class="form-section">
            <h3>Inventory Report</h3>
            <div class="summary-cards">
                ${reportCard("Total Products", products.length)}
                ${reportCard("Brand New Products", products.filter(p => p.conditionStatus === "Brand New").length)}
                ${reportCard("Used Products", products.filter(p => p.conditionStatus === "Used").length)}
                ${reportCard("Imported Product Records", importItems.length)}
            </div>
            <p><strong>Quantity received:</strong> ${formatNumber(receivedQuantity)}</p>
            <p><strong>Quantity currently available:</strong> ${formatNumber(availableQuantity)}</p>
            <p><strong>Quantity no longer available:</strong> ${formatNumber(usedQuantity)}</p>
        </div>

        <div class="form-section">
            <h3>Sales Report</h3>
            <div class="summary-cards">
                ${reportCard("All Sales Value", formatCurrency(totalSalesValue))}
                ${reportCard("Completed Sales Value", formatCurrency(completedSalesValue))}
                ${reportCard("Completed Sales", completedSales.length)}
                ${reportCard("Pending Sales", pendingSales.length)}
                ${reportCard("Cancelled Sales", cancelledSales.length)}
            </div>
            <p><strong>Cash transactions:</strong> ${sales.filter(s => s.paymentType === "Cash").length}</p>
            <p><strong>Credit transactions:</strong> ${sales.filter(s => s.paymentType === "Credit").length}</p>
            <p><strong>Note:</strong> All Sales Value includes every sales record, while Completed Sales Value includes only completed sales.</p>
        </div>

        <div class="form-section">
            <h3>Customer Report</h3>
            <div class="summary-cards">
                ${reportCard("Total Customers", customers.length)}
                ${reportCard("Individual Customers", customers.filter(c => c.customerType === "Individual").length)}
                ${reportCard("Organizations", customers.filter(c => c.customerType === "Organization").length)}
            </div>
        </div>

        <div class="form-section">
            <h3>Tire Clinic Report</h3>
            <div class="summary-cards">
                ${reportCard("Total Services", clinicServices.length)}
                ${reportCard("Pending Services", clinicServices.filter(s => s.serviceStatus === "Pending").length)}
                ${reportCard("In Progress", clinicServices.filter(s => s.serviceStatus === "In Progress").length)}
                ${reportCard("Completed Services", clinicServices.filter(s => s.serviceStatus === "Completed").length)}
                ${reportCard("Total Service Charges", formatCurrency(clinicCharges))}
            </div>
            <p><strong>Note:</strong> Service charges represent recorded charges, not necessarily payments received.</p>
        </div>

        <div class="form-section">
            <h3>Suppliers and Imports Report</h3>
            <div class="summary-cards">
                ${reportCard("Total Suppliers", suppliers.length)}
                ${reportCard("Import Batches", batches.length)}
                ${reportCard("Imported Product Records", importItems.length)}
                ${reportCard("Quantity Received", formatNumber(receivedQuantity))}
                ${reportCard("Quantity Available", formatNumber(availableQuantity))}
            </div>
        </div>

        <div class="form-section">
            <h3>Sales Status Breakdown</h3>
            ${buildBreakdownTable(
        ["Status", "Number of Sales"],
        [
            ["Completed", completedSales.length],
            ["Pending", pendingSales.length],
            ["Cancelled", cancelledSales.length]
        ]
    )}
        </div>

        <div class="form-section">
            <h3>Customer Type Breakdown</h3>
            ${buildBreakdownTable(
        ["Customer Type", "Number of Customers"],
        [
            ["Individual", customers.filter(c => c.customerType === "Individual").length],
            ["Organization", customers.filter(c => c.customerType === "Organization").length]
        ]
    )}
        </div>

        <p class="report-generated">
            Report generated: ${new Date().toLocaleString("en-UG")}
        </p>
    `;
}

function reportCard(label, value) {
    return `
        <div class="summary-card">
            <h4>${escapeHTML(label)}</h4>
            <p>${escapeHTML(value)}</p>
        </div>
    `;
}

function buildBreakdownTable(headers, rows) {
    return `
        <div class="table-container">
            <table>
                <thead>
                    <tr>${headers.map(header => `<th>${escapeHTML(header)}</th>`).join("")}</tr>
                </thead>
                <tbody>
                    ${rows.map(row => `
                        <tr>
                            ${row.map(value => `<td>${escapeHTML(value)}</td>`).join("")}
                        </tr>
                    `).join("")}
                </tbody>
            </table>
        </div>
    `;
}

function applyReportDateFilter() {
    const startValue = document.getElementById("reportStartDate").value;
    const endValue = document.getElementById("reportEndDate").value;
    const message = document.getElementById("reportFilterMessage");

    if (startValue && endValue && startValue > endValue) {
        showMessage(message, "Start date cannot be later than end date.", false);
        return;
    }

    const isWithinRange = dateValue => {
        if (!dateValue) return false;

        const date = String(dateValue).substring(0, 10);

        if (startValue && date < startValue) return false;
        if (endValue && date > endValue) return false;

        return true;
    };

    const filteredSales = allSales.filter(sale =>
        isWithinRange(sale.saleDate)
    );

    const filteredClinic = allClinicServices.filter(service =>
        isWithinRange(service.serviceDate)
    );

    const filteredBatches = allImportBatches.filter(batch =>
        isWithinRange(batch.importDate)
    );

    const batchIds = new Set(filteredBatches.map(batch => Number(batch.batchId)));

    const filteredImportItems = allImportItems.filter(item =>
        batchIds.has(Number(item.batchId))
    );

    const reportResults = document.getElementById("reportResults");

    if (reportResults) {
        reportResults.innerHTML = buildReportContent(
            allProducts,
            allCustomers,
            filteredSales,
            filteredClinic,
            allSuppliers,
            filteredBatches,
            filteredImportItems
        );
    }

    if (message) {
        const rangeText = startValue || endValue
            ? `${startValue || "Beginning"} to ${endValue || "Today"}`
            : "All dates";

        showMessage(message, `Report filter applied: ${rangeText}.`, true);
    }
}

function clearReportDateFilter() {
    document.getElementById("reportStartDate").value = "";
    document.getElementById("reportEndDate").value = "";

    const reportResults = document.getElementById("reportResults");

    if (reportResults) {
        reportResults.innerHTML = buildReportContent(
            allProducts,
            allCustomers,
            allSales,
            allClinicServices,
            allSuppliers,
            allImportBatches,
            allImportItems
        );
    }

    const message = document.getElementById("reportFilterMessage");
    if (message) {
        showMessage(message, "Showing all available records.", true);
    }
}

function printReports() {
    const reportResults = document.getElementById("reportResults");
    if (!reportResults) return;

    const printWindow = window.open("", "_blank");

    if (!printWindow) {
        alert("Please allow pop-ups to print the reports.");
        return;
    }

    printWindow.document.write(`
        <!DOCTYPE html>
        <html>
        <head>
            <title>AutoXpress Business Reports</title>
            <style>
                body {
                    font-family: Arial, sans-serif;
                    margin: 25px;
                    color: #222;
                }
                h2, h3 {
                    color: #172b4d;
                }
                .summary-cards {
                    display: grid;
                    grid-template-columns: repeat(3, 1fr);
                    gap: 12px;
                    margin: 15px 0;
                }
                .summary-card {
                    border: 1px solid #ccc;
                    padding: 12px;
                    border-radius: 5px;
                }
                .summary-card h4 {
                    margin: 0 0 8px;
                    font-size: 13px;
                }
                .summary-card p {
                    margin: 0;
                    font-weight: bold;
                }
                .form-section {
                    margin: 25px 0;
                    page-break-inside: avoid;
                }
                table {
                    width: 100%;
                    border-collapse: collapse;
                }
                th, td {
                    border: 1px solid #ccc;
                    padding: 8px;
                    text-align: left;
                }
                th {
                    background: #eee;
                }
                @media print {
                    body { margin: 10mm; }
                }
            </style>
        </head>
        <body>
            <h2>AutoXpress Management System</h2>
            <h3>Business Reports</h3>
            ${reportResults.innerHTML}
        </body>
        </html>
    `);

    printWindow.document.close();
    printWindow.focus();

    setTimeout(() => {
        printWindow.print();
    }, 300);
}


// ==========================================
// 8. GENERAL HELPER FUNCTIONS
// ==========================================

function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    })[character]);
}

function setText(elementId, value) {
    const element = document.getElementById(elementId);
    if (element) element.textContent = value;
}

function showMessage(element, message, success) {
    if (!element) return;

    element.textContent = message;
    element.style.color = success ? "#047857" : "#dc2626";
}

function formatNumber(value) {
    return Number(value || 0).toLocaleString("en-UG");
}

function formatCurrency(value) {
    return "UGX " + Number(value || 0).toLocaleString("en-UG", {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });
}


// ==========================================
// 9. START APPLICATION
// ==========================================

document.addEventListener("DOMContentLoaded", function() {

    // Navigation
    initializeNavigation();
    initializeTableActions();
    initializeRoleAccess();

    const refreshButton = document.getElementById("refreshModuleButton");
    if (refreshButton) {
        refreshButton.addEventListener("click", async () => {
            refreshButton.disabled = true;
            const originalText = refreshButton.textContent;
            refreshButton.textContent = "Refreshing...";

            try {
                await refreshCurrentModule();
            } finally {
                refreshButton.disabled = false;
                refreshButton.textContent = originalText;
            }
        });
    }

    const logoutButton = document.getElementById("logoutButton");
    if (logoutButton) {
        logoutButton.addEventListener("click", async () => {
            logoutButton.disabled = true;
            logoutButton.textContent = "Logging out...";
            try {
                await apiFetch("/logout", { method: "POST" });
            } finally {
                window.location.href = "/login.html?logout=true";
            }
        });
    }

    // Inventory
    initializeProductSearch();
    initializeProductForm();

    // Customers
    initializeCustomerSearch();
    initializeCustomerForm();

    // Sales
    initializeSalesSearch();
    initializeSalesForm();

    // Tire Clinic
    initializeClinicSearch();
    initializeClinicForm();

    // Suppliers
    initializeSupplierSearch();
    initializeSupplierForm();

    // Import Batches
    initializeBatchSearch();
    initializeImportBatchForm();

    // Imported Products
    initializeImportItemSearch();
    initializeImportItemForm();

    // Load inventory initially
    loadProducts();

});
