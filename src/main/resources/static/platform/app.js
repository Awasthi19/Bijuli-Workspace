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

        currentUser.textContent = localStorage.getItem(USER_KEY) || "Platform Admin";

        document.getElementById("logoutButton").addEventListener("click", function () {
            localStorage.removeItem(TOKEN_KEY);
            localStorage.removeItem(USER_KEY);
            window.location.replace("/platform/login.html");
        });

        document.getElementById("refreshButton").addEventListener("click", async function () {
            try {
                await authorizedFetch("/api/platform/tenants/refresh", { method: "POST" });
                setMessage(globalMessage, "Tenant registry cache refreshed.", false);
                await loadDashboardData();
            } catch (error) {
                setMessage(globalMessage, error.message || "Refresh failed", true);
            }
        });

        document.getElementById("createTenantForm").addEventListener("submit", async function (event) {
            event.preventDefault();
            const form = event.currentTarget;
            const formData = new FormData(form);
            const payload = {
                identifier: String(formData.get("identifier") || "").trim(),
                name: String(formData.get("name") || "").trim(),
                onlinePaymentEnabled: formData.get("onlinePaymentEnabled") === "on",
                active: formData.get("active") === "on"
            };

            try {
                await authorizedFetch("/api/platform/tenants", {
                    method: "POST",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify(payload)
                });
                form.reset();
                form.querySelector('input[name="active"]').checked = true;
                setMessage(globalMessage, "Tenant created successfully.", false);
                await loadDashboardData();
            } catch (error) {
                setMessage(globalMessage, error.message || "Unable to create tenant", true);
            }
        });

        loadDashboardData();

        async function loadDashboardData() {
            try {
                const tenants = await authorizedFetch("/api/platform/tenants");
                const onlinePaymentTenants = await fetchJson("/api/platform/public/tenants/online-payment-enabled");
                renderTenants(tenants || []);
                renderOnlinePaymentTenants(onlinePaymentTenants || []);
                registryCount.textContent = (tenants || []).length + " tenants";
                onlinePaymentCount.textContent = (onlinePaymentTenants || []).length + " enabled";
            } catch (error) {
                setMessage(globalMessage, error.message || "Unable to load dashboard data", true);
            }
        }

        function renderTenants(tenants) {
            if (!tenants.length) {
                tenantList.innerHTML = '<div class="mini-item">No tenants found in platform registry.</div>';
                return;
            }

            tenantList.innerHTML = tenants.map(function (tenant) {
                return `
                    <article class="tenant-card" data-tenant="${escapeHtml(tenant.identifier)}">
                        <header>
                            <div>
                                <span class="tiny-label">Identifier</span>
                                <strong>${escapeHtml(tenant.identifier)}</strong>
                            </div>
                            <span class="pill ${tenant.onlinePaymentEnabled ? "" : "off"}">
                                ${tenant.onlinePaymentEnabled ? "Online Payment On" : "Online Payment Off"}
                            </span>
                        </header>
                        <div class="tenant-meta">
                            <label>
                                <span>Name</span>
                                <input name="name" value="${escapeAttribute(tenant.name || "")}">
                            </label>
                            <div>
                                <span class="tiny-label">Status</span>
                                <div class="tenant-actions">
                                    <label class="toggle-row">
                                        <input type="checkbox" name="onlinePaymentEnabled" ${tenant.onlinePaymentEnabled ? "checked" : ""}>
                                        <span>Online payment</span>
                                    </label>
                                    <label class="toggle-row">
                                        <input type="checkbox" name="active" ${tenant.active ? "checked" : ""}>
                                        <span>Active</span>
                                    </label>
                                </div>
                            </div>
                        </div>
                        <div class="tenant-actions">
                            <button class="button accent" type="button" data-action="save">Save Changes</button>
                            <button class="button danger" type="button" data-action="delete">Delete Tenant</button>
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

        function renderOnlinePaymentTenants(tenants) {
            if (!tenants.length) {
                onlinePaymentList.innerHTML = '<div class="mini-item">No tenants currently have online payment enabled.</div>';
                return;
            }

            onlinePaymentList.innerHTML = tenants.map(function (tenant) {
                return `
                    <div class="mini-item">
                        <div>
                            <span class="tiny-label">${escapeHtml(tenant.identifier)}</span>
                            <strong>${escapeHtml(tenant.name || tenant.identifier)}</strong>
                        </div>
                        <span class="pill">Enabled</span>
                    </div>
                `;
            }).join("");
        }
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
        element.style.color = isError ? "var(--danger)" : "var(--accent-strong)";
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
