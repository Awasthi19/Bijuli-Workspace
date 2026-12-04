(function () {
    const TOKEN_KEY = "bijuli.platform.token";
    const USER_KEY = "bijuli.platform.user";
    const page = document.body.dataset.page;

    if (page === "login") {
        setupLoginPage();
        return;
    }

    if (page === "dashboard") {
        setupDashboardPage();
    }

    function setupLoginPage() {
        const token = localStorage.getItem(TOKEN_KEY);
        if (token) {
            window.location.replace("/platform/index.html");
            return;
        }

        const form = document.getElementById("platformLoginForm");
        const message = document.getElementById("loginMessage");

        form.addEventListener("submit", async function (event) {
            event.preventDefault();
            setMessage(message, "Signing in...", false);

            const formData = new FormData(form);
            const payload = {
                username: String(formData.get("username") || "").trim(),
                password: String(formData.get("password") || "")
            };

            try {
                const response = await fetch("/api/platform/auth/login", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify(payload)
                });

                if (!response.ok) {
                    throw new Error(await readError(response, "Login failed"));
                }

                const data = await response.json();
                localStorage.setItem(TOKEN_KEY, data.token);
                localStorage.setItem(USER_KEY, data.username || payload.username);
                window.location.replace("/platform/index.html");
            } catch (error) {
                setMessage(message, error.message || "Login failed", true);
            }
        });
    }

    function setupDashboardPage() {
        const token = localStorage.getItem(TOKEN_KEY);
        if (!token) {
            window.location.replace("/platform/login.html");
            return;
        }

        const currentUser = document.getElementById("currentUser");
        const registryCount = document.getElementById("registryCount");
        const onlinePaymentCount = document.getElementById("onlinePaymentCount");
        const globalMessage = document.getElementById("globalMessage");
        const tenantList = document.getElementById("tenantList");
        const onlinePaymentList = document.getElementById("onlinePaymentList");
        const billingTenantSelect = document.getElementById("billingTenantSelect");
        const billingEmpty = document.getElementById("billingEmpty");
        const billingContent = document.getElementById("billingContent");
        const billingBalance = document.getElementById("billingBalance");
        const billingDueStatus = document.getElementById("billingDueStatus");
        const billingTotalCharges = document.getElementById("billingTotalCharges");
        const billingTotalPayments = document.getElementById("billingTotalPayments");
        const billingAlertStatus = document.getElementById("billingAlertStatus");
        const billingAlertHelp = document.getElementById("billingAlertHelp");
        const billingAlertForm = document.getElementById("billingAlertForm");
        const analyticsRefreshButton = document.getElementById("analyticsRefreshButton");
        const sidebarUser = document.getElementById("sidebarUser");
        const userAvatar = document.getElementById("userAvatar");
        const pageLabel = document.getElementById("pageLabel");
        const pageTitle = document.getElementById("pageTitle");
        const viewTitles = {
            overview: { label: "Overview", title: "Good to see you." },
            tenants: { label: "Tenants", title: "Tenant directory." },
            billing: { label: "Billing & alerts", title: "Keep accounts on track." },
            analytics: { label: "Reports", title: "Billing reports." }
        };

        const tenantSearch = document.getElementById("tenantSearch");
        const tenantOptions = document.getElementById("tenantOptions");
        let activeOption = -1;

        function comboItems() {
            return Array.from(billingTenantSelect.options).filter(function (option) { return option.value; });
        }

        function syncCombo() {
            const selected = billingTenantSelect.selectedOptions[0];
            tenantSearch.value = selected && selected.value ? selected.textContent : "";
            tenantSearch.disabled = !comboItems().length;
            tenantSearch.placeholder = comboItems().length ? "Search tenants" : "No tenants available";
        }

        function closeCombo() {
            tenantOptions.hidden = true;
            tenantSearch.setAttribute("aria-expanded", "false");
            tenantSearch.removeAttribute("aria-activedescendant");
            activeOption = -1;
        }

        function openCombo(query) {
            const q = (query || "").trim().toLowerCase();
            const items = comboItems().filter(function (option) { return option.textContent.toLowerCase().includes(q); });
            tenantOptions.innerHTML = items.length
                ? items.map(function (option, i) {
                    return '<li role="option" id="tenantOpt' + i + '" data-value="' + escapeAttribute(option.value) + '"' +
                        (option.value === billingTenantSelect.value ? ' aria-selected="true"' : "") + ">" + escapeHtml(option.textContent) + "</li>";
                }).join("")
                : '<li class="combo-empty">No tenants match "' + escapeHtml((query || "").trim()) + '"</li>';
            tenantOptions.hidden = false;
            tenantSearch.setAttribute("aria-expanded", "true");
            markOption(items.length ? 0 : -1);
        }

        function markOption(index) {
            const options = tenantOptions.querySelectorAll('[role="option"]');
            activeOption = options.length ? (index + options.length) % options.length : -1;
            options.forEach(function (option, i) { option.classList.toggle("is-active", i === activeOption); });
            if (activeOption >= 0) {
                tenantSearch.setAttribute("aria-activedescendant", options[activeOption].id);
                options[activeOption].scrollIntoView({ block: "nearest" });
            }
        }

        function pickTenant(value) {
            if (billingWorkspace.hasDraft() && !window.confirm("Discard the unsaved ledger row?")) return;
            const changed = billingTenantSelect.value !== value;
            billingTenantSelect.value = value;
            syncCombo();
            closeCombo();
            if (changed) {
                billingTenantSelect.dispatchEvent(new Event("change"));
            }
        }

        tenantSearch.addEventListener("focus", function () { tenantSearch.select(); openCombo(""); });
        tenantSearch.addEventListener("click", function () { if (tenantOptions.hidden) { openCombo(""); } });
        tenantSearch.addEventListener("input", function () { openCombo(tenantSearch.value); });
        tenantSearch.addEventListener("blur", function () { closeCombo(); syncCombo(); });
        tenantSearch.addEventListener("keydown", function (event) {
            if (event.key === "ArrowDown" || event.key === "ArrowUp") {
                event.preventDefault();
                if (tenantOptions.hidden) { openCombo(""); return; }
                markOption(activeOption + (event.key === "ArrowDown" ? 1 : -1));
            } else if (event.key === "Enter") {
                const option = tenantOptions.querySelectorAll('[role="option"]')[activeOption];
                if (!tenantOptions.hidden && option) { event.preventDefault(); pickTenant(option.dataset.value); }
            } else if (event.key === "Escape") {
                closeCombo(); syncCombo();
            }
        });
        tenantOptions.addEventListener("mousedown", function (event) {
            event.preventDefault();
            const option = event.target.closest('[role="option"]');
            if (option) { pickTenant(option.dataset.value); tenantSearch.blur(); }
        });

        const signedInUser = localStorage.getItem(USER_KEY) || "Platform Admin";
        currentUser.textContent = signedInUser;
        sidebarUser.textContent = signedInUser;
        userAvatar.textContent = signedInUser.slice(0, 1).toUpperCase();

        document.querySelectorAll("[data-view]").forEach(function (control) {
            control.addEventListener("click", function () {
                setView(control.dataset.view);
            });
        });

        function setView(viewName) {
            const view = viewTitles[viewName] ? viewName : "overview";
            document.querySelectorAll("[data-view-panel]").forEach(function (panel) {
                const isActive = panel.dataset.viewPanel === view;
                panel.hidden = !isActive;
                panel.classList.toggle("active-view", isActive);
            });
            document.querySelectorAll(".nav-item[data-view]").forEach(function (item) {
                item.classList.toggle("active", item.dataset.view === view);
            });
            pageLabel.textContent = viewTitles[view].label;
            pageTitle.textContent = viewTitles[view].title;
        }

        document.getElementById("logoutButton").addEventListener("click", function () {
            localStorage.removeItem(TOKEN_KEY);
            localStorage.removeItem(USER_KEY);
            window.location.replace("/platform/login.html");
        });

        const createTenantForm = document.getElementById("createTenantForm");
        const createDummyTenantForm = document.getElementById("createDummyTenantForm");
        const dummyTenantJson = document.getElementById("dummyTenantJson");
        const dummyTenantList = document.getElementById("dummyTenantList");
        const dummyBulkEditForm = document.getElementById("dummyBulkEditForm");
        let currentDummyTenants = [];
        let editingDummyTenantId = null;

        function selectedDummyTenantIds() {
            return Array.from(dummyTenantList.querySelectorAll('[data-dummy-select]:checked'))
                .map(function (checkbox) { return Number(checkbox.value); });
        }

        function syncDummySelection() {
            const count = selectedDummyTenantIds().length;
            document.getElementById("dummySelectionCount").textContent = count + " selected";
            document.getElementById("dummyBulkEditButton").disabled = count === 0;
            document.getElementById("dummyBulkDeleteButton").disabled = count === 0;
            const selectAll = document.getElementById("dummySelectAll");
            if (selectAll) {
                const total = dummyTenantList.querySelectorAll('[data-dummy-select]').length;
                selectAll.checked = total > 0 && count === total;
                selectAll.indeterminate = count > 0 && count < total;
            }
        }

        function openDummyEditor(tenant) {
            editingDummyTenantId = tenant ? tenant.id : null;
            createDummyTenantForm.reset();
            createDummyTenantForm.elements.utilityType.value = tenant && tenant.utilityType
                ? String(tenant.utilityType).toUpperCase() : "BIDDHUT";
            if (tenant) {
                createDummyTenantForm.elements.name.value = tenant.name || "";
                createDummyTenantForm.elements.onlinePaymentEnabled.checked = !!tenant.onlinePaymentEnabled;
            }
            document.getElementById("dummyTenantModalTitle").textContent = tenant
                ? "Edit dummy tenant" : "Add dummy tenant";
            createDummyTenantForm.querySelector('button[type="submit"]').textContent = tenant
                ? "Save dummy tenant" : "Add dummy tenant";
            syncDummyTenantJson();
        }

        document.querySelectorAll("[data-open-modal]").forEach(function (button) {
            button.addEventListener("click", function () {
                if (button.dataset.dummyMode === "create") {
                    openDummyEditor(null);
                }
                const modal = document.getElementById(button.dataset.openModal);
                modal.hidden = false;
                document.body.classList.add("modal-open");
                const firstField = modal.querySelector("input:not([readonly]), select");
                if (firstField) firstField.focus();
            });
        });
        document.querySelectorAll("[data-close-modal]").forEach(function (button) {
            button.addEventListener("click", function () {
                const modal = document.getElementById(button.dataset.closeModal);
                modal.hidden = true;
                document.body.classList.remove("modal-open");
            });
        });
        document.addEventListener("keydown", function (event) {
            if (event.key !== "Escape") return;
            const modal = document.querySelector(".modal:not([hidden])");
            if (modal) {
                modal.hidden = true;
                document.body.classList.remove("modal-open");
            }
        });

        function dummyTenantPayload() {
            return {
                identifier: "dummyN",
                name: String(createDummyTenantForm.elements.name.value || "").trim(),
                utilityType: String(createDummyTenantForm.elements.utilityType.value || "BIDDHUT").trim(),
                onlinePaymentEnabled: createDummyTenantForm.elements.onlinePaymentEnabled.checked
            };
        }

        function syncDummyTenantJson() {
            dummyTenantJson.textContent = JSON.stringify(dummyTenantPayload(), null, 2);
        }

        createDummyTenantForm.addEventListener("input", syncDummyTenantJson);
        createDummyTenantForm.addEventListener("change", syncDummyTenantJson);
        syncDummyTenantJson();

        createTenantForm.addEventListener("submit", async function (event) {
            event.preventDefault();
            const form = event.currentTarget;
            const formData = new FormData(form);
            const payload = {
                name: String(formData.get("name") || "").trim(),
                utilityType: String(formData.get("utilityType") || "BIDDHUT").trim(),
                onlinePaymentEnabled: formData.get("onlinePaymentEnabled") === "on",
                active: formData.get("active") === "on"
            };
            payload.identifier = String(formData.get("identifier") || "").trim();

            try {
                await authorizedFetch("/api/platform/tenants", {
                    method: "POST",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify(payload)
                });
                form.reset();
                form.querySelector('input[name="active"]').checked = true;
                document.getElementById("realTenantModal").hidden = true;
                document.body.classList.remove("modal-open");
                setMessage(globalMessage, "Tenant created successfully.", false);
                await loadDashboardData();
            } catch (error) {
                setMessage(globalMessage, error.message || "Unable to create tenant", true);
            }
        });

        createDummyTenantForm.addEventListener("submit", async function (event) {
            event.preventDefault();
            const editingId = editingDummyTenantId;
            try {
                await authorizedFetch(editingId
                    ? "/api/platform/dummy-tenants/" + encodeURIComponent(editingId)
                    : "/api/platform/tenants/dummy", {
                    method: editingId ? "PUT" : "POST",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify(dummyTenantPayload())
                });
                editingDummyTenantId = null;
                createDummyTenantForm.reset();
                syncDummyTenantJson();
                document.getElementById("dummyTenantModal").hidden = true;
                document.body.classList.remove("modal-open");
                setMessage(globalMessage, editingId
                    ? "Dummy tenant updated in the JSON demo store."
                    : "Dummy tenant added to the JSON demo store.", false);
                await loadDashboardData();
                if (editingId) {
                    document.querySelector(".dummy-management").open = true;
                }
            } catch (error) {
                setMessage(globalMessage, error.message || "Unable to create dummy tenant", true);
            }
        });

        billingTenantSelect.addEventListener("change", function () {
            loadBilling(billingTenantSelect.value);
        });

        document.getElementById("billingRefreshButton").addEventListener("click", function () {
            if (billingWorkspace.hasDraft() && !window.confirm("Discard the unsaved ledger row?")) return;
            loadBilling(billingTenantSelect.value);
        });

        document.getElementById("dummyBulkEditButton").addEventListener("click", function () {
            const count = selectedDummyTenantIds().length;
            if (!count) return;
            document.getElementById("dummyBulkEditDescription").textContent =
                "Apply changes to " + count + (count === 1 ? " selected demo tenant." : " selected demo tenants.");
            dummyBulkEditForm.reset();
            document.getElementById("dummyBulkEditModal").hidden = false;
            document.body.classList.add("modal-open");
        });

        dummyBulkEditForm.addEventListener("submit", async function (event) {
            event.preventDefault();
            const ids = selectedDummyTenantIds();
            if (!ids.length) return;
            const utilityType = dummyBulkEditForm.elements.utilityType.value;
            const onlinePaymentEnabled = dummyBulkEditForm.elements.onlinePaymentEnabled.value;
            if (!utilityType && !onlinePaymentEnabled) {
                setMessage(globalMessage, "Choose at least one field to change.", true);
                return;
            }
            const payload = ids.map(function (id) {
                const tenant = currentDummyTenants.find(function (item) { return Number(item.id) === id; });
                return {
                    id: id,
                    name: tenant.name,
                    utilityType: utilityType || tenant.utilityType || "BIDDHUT",
                    onlinePaymentEnabled: onlinePaymentEnabled === ""
                        ? !!tenant.onlinePaymentEnabled : onlinePaymentEnabled === "true"
                };
            });
            try {
                await authorizedFetch("/api/platform/dummy-tenants/bulk", {
                    method: "PUT",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify(payload)
                });
                document.getElementById("dummyBulkEditModal").hidden = true;
                document.body.classList.remove("modal-open");
                setMessage(globalMessage, "Updated " + ids.length + " dummy tenant" + (ids.length === 1 ? "." : "s."), false);
                await loadDashboardData();
            } catch (error) {
                setMessage(globalMessage, error.message || "Unable to update selected dummy tenants", true);
            }
        });

        document.getElementById("dummyBulkDeleteButton").addEventListener("click", async function () {
            const ids = selectedDummyTenantIds();
            if (!ids.length || !window.confirm("Delete " + ids.length + " selected dummy tenant" + (ids.length === 1 ? "?" : "s?"))) return;
            try {
                await authorizedFetch("/api/platform/dummy-tenants/bulk", {
                    method: "DELETE",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify(ids)
                });
                setMessage(globalMessage, "Deleted " + ids.length + " dummy tenant" + (ids.length === 1 ? "." : "s."), false);
                await loadDashboardData();
            } catch (error) {
                setMessage(globalMessage, error.message || "Unable to delete selected dummy tenants", true);
            }
        });

        dummyTenantList.addEventListener("change", function (event) {
            if (event.target.id === "dummySelectAll") {
                dummyTenantList.querySelectorAll('[data-dummy-select]').forEach(function (checkbox) {
                    checkbox.checked = event.target.checked;
                });
            }
            if (event.target.matches("[data-dummy-select], #dummySelectAll")) syncDummySelection();
        });

        const dummyBulkAddForm = document.getElementById("dummyBulkAddForm");
        const dummyReplaceAll = document.getElementById("dummyReplaceAll");
        const dummyBulkAddSubmit = document.getElementById("dummyBulkAddSubmit");
        dummyReplaceAll.addEventListener("change", function () {
            dummyBulkAddSubmit.textContent = dummyReplaceAll.checked
                ? "Replace all from JSON" : "Add tenants from JSON";
        });

        dummyBulkAddForm.addEventListener("submit", async function (event) {
            event.preventDefault();
            let tenants;
            try {
                tenants = JSON.parse(document.getElementById("dummyBulkJson").value);
            } catch (error) {
                setMessage(globalMessage, "Enter valid JSON before importing dummy tenants.", true);
                return;
            }
            if (!Array.isArray(tenants) || tenants.length === 0) {
                setMessage(globalMessage, "The JSON must be a non-empty array of dummy tenant objects.", true);
                return;
            }
            if (dummyReplaceAll.checked && !window.confirm(
                "Replace every existing dummy tenant with these " + tenants.length + " records? This cannot be undone.")) return;
            try {
                await authorizedFetch(dummyReplaceAll.checked
                    ? "/api/platform/dummy-tenants/bulk/replace"
                    : "/api/platform/dummy-tenants/bulk", {
                    method: dummyReplaceAll.checked ? "PUT" : "POST",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify(tenants)
                });
                setMessage(globalMessage, (dummyReplaceAll.checked ? "Replaced dummy tenants with " : "Added ") +
                    tenants.length + " JSON record" + (tenants.length === 1 ? "." : "s."), false);
                dummyReplaceAll.checked = false;
                dummyBulkAddSubmit.textContent = "Add tenants from JSON";
                await loadDashboardData();
            } catch (error) {
                setMessage(globalMessage, error.message || "Unable to import dummy tenants", true);
            }
        });

        analyticsRefreshButton.addEventListener("click", function () {
            loadAnalytics(lastLoadedTenants);
        });

        billingAlertForm.addEventListener("submit", async function (event) {
            event.preventDefault();
            const identifier = billingTenantSelect.value;
            if (!identifier) {
                return;
            }

            const formData = new FormData(billingAlertForm);
            const payload = {
                enabled: formData.get("enabled") === "on",
                message: optionalValue(formData.get("message"))
            };

            try {
                await authorizedFetch("/api/platform/tenants/" + encodeURIComponent(identifier) + "/billing/alert", {
                    method: "PUT",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify(payload)
                });
                setMessage(globalMessage, "Billing alert settings saved for " + identifier + ".", false);
                await loadBilling(identifier);
                await loadAnalytics(lastLoadedTenants);
            } catch (error) {
                setMessage(globalMessage, error.message || "Unable to save billing alert", true);
            }
        });

        let lastLoadedTenants = [];
        let billingRequest = 0;
        const billingWorkspace = window.createPlatformBilling({
            api: authorizedFetch,
            message: function (text, error) { setMessage(globalMessage, text, error); },
            changed: async function (identifier) {
                await loadBilling(identifier);
                await loadAnalytics(lastLoadedTenants);
            }
        });
        loadDashboardData();

        async function loadDashboardData() {
            try {
                const [tenants, dummyTenants, onlinePaymentTenants] = await Promise.all([
                    authorizedFetch("/api/platform/tenants"),
                    authorizedFetch("/api/platform/dummy-tenants"),
                    fetchJson("/api/platform/public/tenants/online-payment-enabled")
                ]);
                lastLoadedTenants = tenants || [];
                renderTenants(tenants || []);
                renderDummyTenants(dummyTenants || []);
                renderOnlinePaymentTenants(onlinePaymentTenants || []);
                await Promise.all([
                    updateBillingTenantSelect(tenants || []),
                    loadAnalytics(tenants || [])
                ]);
                renderRegister(registryCount, (tenants || []).length, 0, 3);
                onlinePaymentCount.textContent = (onlinePaymentTenants || []).length;
            } catch (error) {
                setMessage(globalMessage, error.message || "Unable to load dashboard data", true);
            }
        }

        async function updateBillingTenantSelect(tenants) {
            const previousIdentifier = billingTenantSelect.value;
            billingTenantSelect.innerHTML = tenants.length
                ? tenants.map(function (tenant) {
                    return '<option value="' + escapeAttribute(tenant.identifier) + '">' +
                        escapeHtml(utilityTypeLabel(tenant.utilityType) + " · " + (tenant.name || tenant.identifier)) + " (" + escapeHtml(tenant.identifier) + ")</option>";
                }).join("")
                : '<option value="">No tenants available</option>';

            const selectedTenant = tenants.find(function (tenant) {
                return tenant.identifier === previousIdentifier;
            }) || tenants[0];

            if (!selectedTenant) {
                syncCombo();
                billingEmpty.hidden = false;
                billingContent.hidden = true;
                return;
            }

            billingTenantSelect.value = selectedTenant.identifier;
            syncCombo();
            await loadBilling(selectedTenant.identifier);
        }

        async function loadBilling(identifier) {
            const request = ++billingRequest;
            billingContent.hidden = true;
            billingEmpty.hidden = false;
            billingEmpty.textContent = "Loading billing…";
            billingWorkspace.clearDraft();
            if (!identifier) {
                billingEmpty.hidden = false;
                billingContent.hidden = true;
                return;
            }

            try {
                const baseUrl = "/api/platform/tenants/" + encodeURIComponent(identifier) + "/billing";
                const results = await Promise.all([
                    authorizedFetch(baseUrl),
                    authorizedFetch(baseUrl + "/charges"),
                    authorizedFetch(baseUrl + "/payments"),
                    billingWorkspace.loadSettings(identifier)
                ]);
                if (request !== billingRequest || identifier !== billingTenantSelect.value) return;
                renderBilling(identifier, results[0], results[1] || [], results[2] || []);
            } catch (error) {
                billingEmpty.hidden = false;
                if (request !== billingRequest) return;
                billingEmpty.textContent = error.message || "Unable to load billing data";
                billingContent.hidden = true;
            }
        }

        async function loadAnalytics(tenants) {
            return billingWorkspace.loadReports(tenants);
        }

        function renderBilling(identifier, summary, charges, payments) {
            billingEmpty.hidden = true;
            billingContent.hidden = false;
            renderRegister(billingBalance, Math.abs(Number(summary.balance || 0)), 2, 6);
            billingTotalCharges.textContent = formatAmount(summary.totalCharges);
            billingTotalPayments.textContent = formatAmount(summary.totalPayments);

            if (summary.due) {
                billingDueStatus.textContent = "Due: " + formatAmount(summary.dueAmount);
                billingDueStatus.className = "due-text";
            } else if (Number(summary.balance || 0) < 0) {
                billingDueStatus.textContent = "Credit: " + formatAmount(Math.abs(Number(summary.balance)));
                billingDueStatus.className = "credit-text";
            } else {
                billingDueStatus.textContent = "No amount due";
                billingDueStatus.className = "credit-text";
            }

            const alert = summary.alert;
            billingAlertStatus.textContent = alert && alert.active
                ? "Active"
                : alert && !alert.enabled ? "Disabled" : "Inactive";
            billingAlertStatus.className = alert && alert.active ? "due-text" : "";
            billingAlertForm.classList.toggle("is-active", !!(alert && alert.active));
            billingAlertHelp.textContent = alert && alert.active
                ? "The tenant admin will see this message when they check billing alerts."
                : "The alert becomes active automatically when the balance is due.";
            billingAlertForm.querySelector('input[name="enabled"]').checked = !alert || alert.enabled;
            billingAlertForm.querySelector('textarea[name="message"]').value = alert && alert.message ? alert.message : "";

            billingWorkspace.renderLedger(identifier, charges, payments);
        }

        function optionalValue(value) {
            const normalized = String(value || "").trim();
            return normalized || null;
        }

        function formatAmount(value) {
            const amount = Number(value || 0);
            return "NPR " + amount.toLocaleString(undefined, {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            });
        }

        function utilityTypeLabel(value) {
            return String(value || "BIDDHUT").toUpperCase() === "KHANEPANI" ? "Khanepani" : "Biddhut";
        }

        function renderTenants(tenants) {
            if (!tenants.length) {
                tenantList.innerHTML = '<div class="mini-item">No tenants found in platform registry.</div>';
                return;
            }

            tenantList.innerHTML = tenants.map(function (tenant) {
                return `
                    <article class="tenant-card" data-tenant="${escapeHtml(tenant.identifier)}">
                        <div class="tenant-id">
                            <strong>${escapeHtml(tenant.identifier)}</strong>
                            <span class="pill utility-pill">${utilityTypeLabel(tenant.utilityType)}</span>
                            <span class="pill ${tenant.onlinePaymentEnabled ? "" : "off"}">${tenant.onlinePaymentEnabled ? "Online payments on" : "Online payments off"}</span>
                        </div>
                        <label class="tenant-name"><span>Name</span><input name="name" value="${escapeAttribute(tenant.name || "")}"></label>
                        <label class="tenant-utility"><span>Utility type</span><select name="utilityType"><option value="BIDDHUT" ${String(tenant.utilityType || "BIDDHUT").toUpperCase() === "BIDDHUT" ? "selected" : ""}>Biddhut</option><option value="KHANEPANI" ${String(tenant.utilityType || "").toUpperCase() === "KHANEPANI" ? "selected" : ""}>Khanepani</option></select></label>
                        <div class="tenant-toggles">
                            <label class="toggle-row"><input type="checkbox" name="onlinePaymentEnabled" ${tenant.onlinePaymentEnabled ? "checked" : ""}><span>Online payments</span></label>
                            <label class="toggle-row"><input type="checkbox" name="active" ${tenant.active ? "checked" : ""}><span>Active</span></label>
                        </div>
                        <div class="tenant-actions">
                            <button class="button button-outline" type="button" data-action="save">Save changes</button>
                            <button class="button button-danger" type="button" data-action="delete">Delete tenant</button>
                        </div>
                    </article>
                `;
            }).join("");

            tenantList.querySelectorAll('[data-action="save"]').forEach(function (button) {
                button.addEventListener("click", async function () {
                    const card = button.closest(".tenant-card");
                    const identifier = card.dataset.tenant;
                    const payload = {
                        identifier: identifier,
                        name: card.querySelector('input[name="name"]').value.trim(),
                        utilityType: card.querySelector('select[name="utilityType"]').value,
                        onlinePaymentEnabled: card.querySelector('input[name="onlinePaymentEnabled"]').checked,
                        active: card.querySelector('input[name="active"]').checked
                    };

                    try {
                        await authorizedFetch("/api/platform/tenants/" + encodeURIComponent(identifier), {
                            method: "PUT",
                            headers: { "Content-Type": "application/json" },
                            body: JSON.stringify(payload)
                        });
                        setMessage(globalMessage, "Updated " + identifier + ".", false);
                        await loadDashboardData();
                    } catch (error) {
                        setMessage(globalMessage, error.message || "Unable to update " + identifier, true);
                    }
                });
            });

            tenantList.querySelectorAll('[data-action="delete"]').forEach(function (button) {
                button.addEventListener("click", async function () {
                    const card = button.closest(".tenant-card");
                    const identifier = card.dataset.tenant;
                    const confirmed = window.confirm(
                        "Delete " + identifier + " from the platform registry? This will not drop the database schema."
                    );

                    if (!confirmed) {
                        return;
                    }

                    try {
                        await authorizedFetch("/api/platform/tenants/" + encodeURIComponent(identifier), {
                            method: "DELETE"
                        });
                        setMessage(globalMessage, "Deleted " + identifier + " from registry.", false);
                        await loadDashboardData();
                    } catch (error) {
                        setMessage(globalMessage, error.message || "Unable to delete " + identifier, true);
                    }
                });
            });
        }

        function renderDummyTenants(tenants) {
            currentDummyTenants = tenants;
            if (!tenants.length) {
                dummyTenantList.innerHTML = '<div class="empty-state">No dummy tenants have been added yet.</div>';
                syncDummySelection();
                return;
            }

            dummyTenantList.innerHTML = '<div class="dummy-tenant-row dummy-tenant-list-heading"><label class="dummy-select-all"><input id="dummySelectAll" type="checkbox"><span>Select all</span></label><span class="muted-caption">' + tenants.length + ' demo tenant' + (tenants.length === 1 ? '' : 's') + '</span></div>' + tenants.map(function (tenant) {
                return `
                    <article class="dummy-tenant-row" data-dummy-tenant="${escapeAttribute(tenant.id)}">
                        <label class="dummy-row-select" aria-label="Select ${escapeAttribute(tenant.identifier)}"><input type="checkbox" data-dummy-select value="${escapeAttribute(tenant.id)}"></label>
                        <div>
                            <strong>${escapeHtml(tenant.name || tenant.identifier)}</strong>
                            <small>${escapeHtml(tenant.identifier)} · ${escapeHtml(utilityTypeLabel(tenant.utilityType))}</small>
                        </div>
                        <span class="pill ${tenant.onlinePaymentEnabled ? "" : "off"}">${tenant.onlinePaymentEnabled ? "Online payments on" : "Online payments off"}</span>
                        <div class="dummy-tenant-actions">
                            <button class="button button-outline" type="button" data-dummy-action="edit">Edit</button>
                            <button class="button button-danger" type="button" data-dummy-action="delete">Delete</button>
                        </div>
                    </article>
                `;
            }).join("");

            dummyTenantList.querySelectorAll('[data-dummy-action="edit"]').forEach(function (button) {
                button.addEventListener("click", function () {
                    const tenant = tenants.find(function (item) {
                        return String(item.id) === button.closest("[data-dummy-tenant]").dataset.dummyTenant;
                    });
                    if (!tenant) return;
                    openDummyEditor(tenant);
                    document.getElementById("dummyTenantModal").hidden = false;
                    document.body.classList.add("modal-open");
                    document.querySelector("#dummyTenantModal input[name=\"name\"]").focus();
                });
            });

            dummyTenantList.querySelectorAll('[data-dummy-action="delete"]').forEach(function (button) {
                button.addEventListener("click", async function () {
                    const row = button.closest("[data-dummy-tenant]");
                    const tenant = tenants.find(function (item) { return String(item.id) === row.dataset.dummyTenant; });
                    if (!tenant || !window.confirm("Delete dummy tenant " + tenant.identifier + "?")) return;
                    try {
                        await authorizedFetch("/api/platform/dummy-tenants/" + encodeURIComponent(tenant.id), { method: "DELETE" });
                        setMessage(globalMessage, "Deleted " + tenant.identifier + ".", false);
                        await loadDashboardData();
                    } catch (error) {
                        setMessage(globalMessage, error.message || "Unable to delete dummy tenant", true);
                    }
                });
            });
            syncDummySelection();
        }

        function renderOnlinePaymentTenants(tenants) {
            if (!tenants.length) {
                onlinePaymentList.innerHTML = '<div class="mini-item">No tenants currently have online payment enabled.</div>';
                return;
            }

            onlinePaymentList.innerHTML = tenants.map(function (tenant) {
                return `
                    <div class="mini-item">
                        <div>
                            <small>${escapeHtml(tenant.identifier)}</small>
                            <strong>${escapeHtml(utilityTypeLabel(tenant.utilityType) + " · " + (tenant.name || tenant.identifier))}</strong>
                        </div>
                        <span class="pill ${tenant.dummy ? "dummy-pill" : ""}">${tenant.dummy ? "Dummy" : "Enabled"}</span>
                    </div>
                `;
            }).join("");
        }
    }

    function renderRegister(el, value, decimals, minDigits) {
        const parts = Math.abs(Number(value) || 0).toFixed(decimals).split(".");
        const whole = parts[0].padStart(minDigits, "0").split("");
        const all = whole.concat(parts[1] ? parts[1].split("") : []);
        const shape = whole.length + ":" + all.length;
        el.setAttribute("role", "img");
        el.setAttribute("aria-label", Number(value || 0).toLocaleString(undefined, { minimumFractionDigits: decimals, maximumFractionDigits: decimals }));
        if (el.dataset.shape !== shape) {
            el.dataset.shape = shape;
            el.innerHTML = all.map(function (_, i) {
                return (decimals && i === whole.length ? '<i class="reg-dot"></i>' : "") +
                    '<span class="reg-cell' + (i >= whole.length ? " reg-dec" : "") + '"><span class="reg-strip">' +
                    "0123456789".split("").map(function (d) { return "<b>" + d + "</b>"; }).join("") + "</span></span>";
            }).join("");
        }
        const strips = el.querySelectorAll(".reg-strip");
        requestAnimationFrame(function () {
            requestAnimationFrame(function () {
                strips.forEach(function (s, i) { s.style.setProperty("--d", all[i]); });
            });
        });
    }

    async function authorizedFetch(url, options) {
        const token = localStorage.getItem(TOKEN_KEY);
        const response = await fetch(url, {
            ...options,
            headers: {
                ...(options && options.headers ? options.headers : {}),
                Authorization: "Bearer " + token
            }
        });

        if (response.status === 401 || response.status === 403) {
            localStorage.removeItem(TOKEN_KEY);
            localStorage.removeItem(USER_KEY);
            window.location.replace("/platform/login.html");
            throw new Error("Your session expired. Please login again.");
        }

        if (!response.ok) {
            throw new Error(await readError(response, "Request failed"));
        }

        if (response.status === 204) {
            return null;
        }

        return response.json();
    }

    async function fetchJson(url) {
        const response = await fetch(url);
        if (!response.ok) {
            throw new Error(await readError(response, "Request failed"));
        }
        return response.json();
    }

    async function readError(response, fallbackMessage) {
        try {
            const text = await response.text();
            if (!text) {
                return fallbackMessage;
            }

            try {
                const data = JSON.parse(text);
                return data.message || data.error || text;
            } catch (error) {
                return text;
            }
        } catch (error) {
            return fallbackMessage;
        }
    }

    function setMessage(element, message, isError) {
        element.textContent = message;
        element.dataset.state = isError ? "error" : "ok";
    }

    function escapeHtml(value) {
        return String(value)
            .replaceAll("&", "&amp;")
            .replaceAll("<", "&lt;")
            .replaceAll(">", "&gt;")
            .replaceAll('"', "&quot;")
            .replaceAll("'", "&#39;");
    }

    function escapeAttribute(value) {
        return escapeHtml(value);
    }
})();
