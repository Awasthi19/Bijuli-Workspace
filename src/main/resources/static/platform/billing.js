(function () {
    "use strict";
    const el = id => document.getElementById(id);
    const esc = value => String(value == null ? "" : value).replace(/[&<>"']/g,
        c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
    const money = value => Number(value || 0).toLocaleString("en-NP", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    const cents = value => Math.round(Number(value || 0) * 100);
    const monthIndex = value => /^[0-9]{4}-(0[1-9]|1[0-2])$/.test(value || "")
        ? Number(value.slice(0, 4)) * 12 + Number(value.slice(5)) - 1 : NaN;
    const monthLabel = n => Math.floor(n / 12) + "-" + String(n % 12 + 1).padStart(2, "0");
    const sum = (rows, key) => rows.reduce((n, r) => n + cents(r[key]), 0) / 100;
    const utilityLabel = value => String(value || "BIDDHUT").toUpperCase() === "KHANEPANI" ? "Khanepani" : "Biddhut";

    window.createPlatformBilling = function ({ api, message, changed }) {
        let tenant = "", charges = [], payments = [], draft = null, busy = false;
        let options = { chargeTypes: [], todayBs: "" }, optionsPromise;
        let settings = new Map(), reportData = null, reportVersion = 0, exportRows = [];
        const body = el("billingLedger");
        const base = id => "/api/platform/tenants/" + encodeURIComponent(id) + "/billing";
        const json = (method, payload) => ({ method, headers: { "Content-Type": "application/json" }, body: JSON.stringify(payload) });
        const typeFor = id => options.chargeTypes.find(t => String(t.id) === String(id));
        const typeName = id => typeFor(id)?.name || "Unclassified";
        const isHosting = () => !!typeFor(body.querySelector('[name="chargeTypeId"]')?.value)?.hosting;
        const note = (text, error = false) => {
            el("ledgerMessage").textContent = text;
            el("ledgerMessage").dataset.state = error ? "error" : "ok";
        };
        async function getOptions() {
            if (!optionsPromise) optionsPromise = api("/api/platform/billing/options")
                .then(data => { options = data; return data; })
                .catch(error => { optionsPromise = null; throw error; });
            return optionsPromise;
        }
        async function loadSettings(identifier) {
            const [plan] = await Promise.all([api(base(identifier) + "/hosting"), getOptions()]);
            settings.set(identifier, plan);
        }
        function entries() {
            return charges.map(c => ({ ...c, kind: "charge", date: c.chargeDate }))
                .concat(payments.map(p => ({ ...p, kind: "payment", date: p.paymentDate })))
                .sort((a, b) => a.date.localeCompare(b.date)
                    || String(a.createdAt || "").localeCompare(String(b.createdAt || ""))
                    || a.kind.localeCompare(b.kind) || a.id - b.id);
        }
        function input(name, value, label, extra = "") {
            return '<input name="' + name + '" value="' + esc(value) + '" aria-label="' + esc(label)
                + '" class="ledger-input" ' + extra + '>';
        }
        function editor(row) {
            const charge = row.kind === "charge";
            const types = '<option value="">Select type</option>' + options.chargeTypes.map(t =>
                '<option value="' + t.id + '"' + (String(t.id) === String(row.chargeTypeId) ? " selected" : "")
                + ">" + esc(t.name) + "</option>").join("");
            return '<tr class="ledger-editing" data-editor="true"><td>'
                + input("dateBs", row.dateBs, "Date in BS", 'required placeholder="2083-08-01" pattern="[0-9]{4}-[0-9]{2}-[0-9]{2}"')
                + '</td><td>' + (charge ? '<select name="chargeTypeId" aria-label="Charge type" required>' + types + '</select>' : '<span class="ledger-entry-label">Account payment</span>')
                + '</td><td>' + input("description", row.description, "Description", 'required placeholder="Particulars"')
                + '</td><td>' + input("reference", row.reference, "Voucher or bill number", 'maxlength="200" placeholder="Optional"')
                + '</td><td>' + (charge ? '<div class="hosting-cells" hidden>'
                + '<label>From (BS)' + input("fromMonthBs", row.fromMonthBs, "First hosting month BS", 'placeholder="2083-01" pattern="[0-9]{4}-[0-9]{2}"') + '</label>'
                + '<label>Through (BS)' + input("toMonthBs", row.toMonthBs, "Last hosting month BS", 'placeholder="2083-03" pattern="[0-9]{4}-[0-9]{2}"') + '</label>'
                + '<label>Rate / month' + input("monthlyRate", row.monthlyRate, "Monthly rate NPR", 'type="number" min="0.01" step="0.01"') + '</label>'
                + '<small class="hosting-calculation"></small></div><span class="no-period">—</span>' : "—")
                + '</td><td class="amount-column">' + (charge ? input("amount", row.amount, "Debit NPR", 'type="number" min="0.01" step="0.01" required') : "—")
                + '</td><td class="amount-column">' + (!charge ? input("amount", row.amount, "Credit NPR", 'type="number" min="0.01" step="0.01" required') : "—")
                + '</td><td colspan="2" class="muted-caption">After save</td><td><div class="ledger-actions">'
                + '<button type="button" class="button button-primary" data-action="save">Save</button>'
                + '<button type="button" class="button button-outline" data-action="cancel">Cancel</button></div></td></tr>';
        }
        function paint() {
            let balance = 0;
            body.innerHTML = entries().map(row => {
                balance += row.kind === "charge" ? cents(row.amount) : -cents(row.amount);
                if (draft && draft.kind === row.kind && draft.id === row.id) return editor(draft);
                const charge = row.kind === "charge";
                return '<tr data-kind="' + row.kind + '" data-id="' + row.id + '"><td>' + esc(row.dateBs) + '</td><td>'
                    + esc(charge ? typeName(row.chargeTypeId) : "Payment")
                    + '</td><td>' + esc(row.description || "Payment received") + '</td><td>' + esc(row.reference || "—")
                    + '</td><td>' + (row.fromMonthBs ? esc(row.fromMonthBs + " to " + row.toMonthBs)
                        + '<small>NPR ' + money(row.monthlyRate) + ' / month</small>' : "—")
                    + '</td><td class="amount-column">' + (charge ? money(row.amount) : "—")
                    + '</td><td class="amount-column">' + (!charge ? money(row.amount) : "—")
                    + '</td><td class="amount-column"><strong>' + money(Math.abs(balance) / 100)
                    + '</strong></td><td>' + (balance === 0 ? "—" : balance > 0 ? "Dr" : "Cr")
                    + '</td><td><div class="ledger-actions"><button type="button" class="button button-outline" data-action="edit">Edit</button>'
                    + '<button type="button" class="button button-danger" data-action="delete">Delete</button></div></td></tr>';
            }).join("") + (draft && !draft.id ? editor(draft) : "");
            if (!body.children.length) body.innerHTML = '<tr><td colspan="10" class="ledger-empty">No entries yet. Use Add charge to enter your first row.</td></tr>';
            updateHosting();
        }
        function updateHosting() {
            const row = body.querySelector("[data-editor]");
            if (!row || draft.kind !== "charge") return;
            const hosting = isHosting();
            row.querySelector(".hosting-cells").hidden = !hosting;
            row.querySelector(".no-period").hidden = hosting;
            ["fromMonthBs", "toMonthBs", "monthlyRate"].forEach(name => {
                row.querySelector('[name="' + name + '"]').required = hosting;
                row.querySelector('[name="' + name + '"]').disabled = !hosting;
            });
            const amount = row.querySelector('[name="amount"]');
            amount.readOnly = hosting;
            if (hosting) {
                const count = monthIndex(row.querySelector('[name="toMonthBs"]').value)
                    - monthIndex(row.querySelector('[name="fromMonthBs"]').value) + 1;
                const rate = cents(row.querySelector('[name="monthlyRate"]').value);
                amount.value = count > 0 && rate > 0 ? (count * rate / 100).toFixed(2) : "";
                row.querySelector(".hosting-calculation").textContent = count > 0
                    ? count + " month(s) × NPR " + money(rate / 100) : "Enter a valid month range";
            }
        }
        function startDraft(kind, source) {
            if (busy) return;
            if (draft && !window.confirm("Discard the unsaved ledger row?")) return;
            const plan = settings.get(tenant) || {};
            let first = monthIndex(plan.startMonthBs || options.todayBs.slice(0, 7));
            const covered = charges.filter(c => c.fromMonthBs).map(c => [monthIndex(c.fromMonthBs), monthIndex(c.toMonthBs)]);
            while (covered.some(([a, b]) => first >= a && first <= b)) first++;
            draft = source ? { ...source, kind } : {
                kind, dateBs: options.todayBs, chargeTypeId: options.chargeTypes.find(t => t.hosting)?.id,
                description: "", reference: "", amount: "", fromMonthBs: monthLabel(first),
                toMonthBs: monthLabel(first), monthlyRate: plan.monthlyRate || ""
            };
            paint();
            const row = body.querySelector("[data-editor]");
            row.scrollIntoView({ block: "nearest", behavior: "smooth" });
            row.querySelector("input").focus();
            note("Type across the row with Tab. Enter saves; Escape cancels.");
        }
        function setBusy(value) {
            busy = value;
            body.querySelectorAll("button, input, select").forEach(e => { e.disabled = value; });
            ["tenantSearch", "billingRefreshButton", "addChargeRow", "addPaymentRow"].forEach(id => { el(id).disabled = value; });
            if (!value) updateHosting();
        }
        async function save() {
            if (busy || !draft) return;
            const row = body.querySelector("[data-editor]");
            if (![...row.querySelectorAll("input, select")].every(input => input.reportValidity())) return;
            const data = Object.fromEntries([...row.querySelectorAll("input, select")].filter(e => !e.disabled).map(e => [e.name, e.value.trim()]));
            const identifier = tenant, editing = draft;
            data.amount = data.amount || null;
            if (editing.kind === "charge") {
                data.chargeTypeId = Number(data.chargeTypeId);
                if (!isHosting()) { data.fromMonthBs = null; data.toMonthBs = null; data.monthlyRate = null; }
            }
            setBusy(true);
            try {
                await api(base(identifier) + (editing.kind === "charge" ? "/charges" : "/payments") + (editing.id ? "/" + editing.id : ""),
                    json(editing.id ? "PUT" : "POST", data));
                draft = null;
                note("Entry saved.");
                message("Ledger entry saved.", false);
                await changed(identifier);
            } catch (error) { note(error.message, true); }
            finally { setBusy(false); }
        }
        body.addEventListener("input", updateHosting);
        body.addEventListener("change", updateHosting);
        body.addEventListener("keydown", event => {
            if (!event.target.closest("[data-editor]") || busy) return;
            if (event.key === "Enter" && event.target.tagName !== "SELECT") { event.preventDefault(); save(); }
            if (event.key === "Escape") { draft = null; paint(); note(""); }
        });
        body.addEventListener("click", async event => {
            const button = event.target.closest("[data-action]");
            if (!button || busy) return;
            const action = button.dataset.action, tr = button.closest("tr");
            if (action === "save") return save();
            if (action === "cancel") { draft = null; paint(); note(""); return; }
            const kind = tr.dataset.kind, id = Number(tr.dataset.id);
            const source = (kind === "charge" ? charges : payments).find(r => r.id === id);
            if (action === "edit") return startDraft(kind, source);
            if (draft) { note("Save or cancel your entry before deleting another row.", true); return; }
            if (!window.confirm("Delete this " + kind + " entry? This cannot be undone.")) return;
            const identifier = tenant;
            setBusy(true);
            try {
                await api(base(identifier) + (kind === "charge" ? "/charges/" : "/payments/") + id, { method: "DELETE" });
                message("Ledger entry deleted.", false);
                await changed(identifier);
            } catch (error) { note(error.message, true); }
            finally { setBusy(false); }
        });
        el("addChargeRow").addEventListener("click", () => startDraft("charge"));
        el("addPaymentRow").addEventListener("click", () => startDraft("payment"));
        window.addEventListener("beforeunload", event => { if (draft) { event.preventDefault(); event.returnValue = ""; } });

        el("hostingPlanForm").addEventListener("submit", async event => {
            event.preventDefault();
            const form = event.currentTarget, button = form.querySelector("button"), identifier = tenant;
            button.disabled = true;
            try {
                const plan = Object.fromEntries(new FormData(form));
                await api(base(identifier) + "/hosting", json("PUT", plan));
                settings.set(identifier, plan);
                message("Hosting rate saved. Existing charges keep their original rates.", false);
                await loadReports();
            } catch (error) { message(error.message, true); }
            finally { button.disabled = false; }
        });
        el("chargeTypeForm").addEventListener("submit", async event => {
            event.preventDefault();
            const form = event.currentTarget, button = form.querySelector("button");
            button.disabled = true;
            try {
                const type = await api("/api/platform/billing/charge-types", json("POST", Object.fromEntries(new FormData(form))));
                optionsPromise = null;
                await getOptions();
                paintTypeOptions();
                const select = body.querySelector('[name="chargeTypeId"]');
                if (select && ![...select.options].some(o => o.value === String(type.id))) select.add(new Option(type.name, type.id));
                form.reset();
                message("Charge type added.", false);
            } catch (error) { message(error.message, true); }
            finally { button.disabled = false; }
        });
        function paintTypeOptions() {
            const selected = el("reportChargeType").value;
            el("reportChargeType").innerHTML = '<option value="">All types</option><option value="unclassified">Unclassified</option>'
                + options.chargeTypes.map(t => '<option value="' + t.id + '">' + esc(t.name) + '</option>').join("");
            el("reportChargeType").value = selected;
            el("chargeTypesList").textContent = options.chargeTypes.map(t => t.name).join(" · ");
        }
        function renderLedger(identifier, chargeRows, paymentRows) {
            tenant = identifier; charges = chargeRows; payments = paymentRows; draft = null;
            const plan = settings.get(identifier) || {};
            el("hostingPlanForm").elements.startMonthBs.value = plan.startMonthBs || "";
            el("hostingPlanForm").elements.monthlyRate.value = plan.monthlyRate || "";
            paintTypeOptions();
            paint();
        }

        async function loadReports(tenants) {
            const version = ++reportVersion;
            el("analyticsRefreshButton").disabled = true;
            el("exportReport").disabled = true;
            el("printReport").disabled = true;
            el("analyticsContent").hidden = true;
            el("analyticsEmpty").hidden = false;
            el("analyticsEmpty").textContent = "Loading reports…";
            try {
                await getOptions();
                paintTypeOptions();
                if (tenants) {
                    const selected = el("reportTenant").value;
                    el("reportTenant").innerHTML = '<option value="">All tenants</option>' + tenants.map(t =>
                        '<option value="' + esc(t.identifier) + '">' + esc(utilityLabel(t.utilityType) + " · " + (t.name || t.identifier)) + '</option>').join("");
                    el("reportTenant").value = [...el("reportTenant").options].some(o => o.value === selected) ? selected : "";
                }
                if (!el("reportMonth").value) el("reportMonth").value = options.todayBs.slice(0, 7);
                if (!el("reportMonth").reportValidity()) throw new Error("Enter the hosting through month as BS YYYY-MM.");
                const query = new URLSearchParams({ tenant: el("reportTenant").value, asOfMonthBs: el("reportMonth").value });
                const data = await api("/api/platform/billing/reports?" + query);
                if (version !== reportVersion) return;
                reportData = data;
                renderReport();
            } catch (error) {
                if (version !== reportVersion) return;
                reportData = null;
                el("analyticsEmpty").textContent = error.message || "Unable to load reports";
                message("Report could not be loaded: " + error.message, true);
            } finally { if (version === reportVersion) el("analyticsRefreshButton").disabled = false; }
        }
        function renderReport() {
            if (!reportData) return;
            const kind = el("reportKind").value, type = el("reportChargeType").value;
            el("reportChargeType").disabled = kind === "hosting";
            el("reportMonth").disabled = kind !== "hosting";
            const chargeRows = reportData.charges.filter(c => !type || (type === "unclassified" ? c.chargeTypeId == null : String(c.chargeTypeId) === type));
            let headings, rows, totals;
            const account = r => utilityLabel(r.utilityType) + " · " + (r.tenantName || r.tenantIdentifier) + " (" + r.tenantIdentifier + ")";
            const state = amount => amount === 0 ? "—" : amount > 0 ? "Dr" : "Cr";
            const groups = (key, name) => {
                const result = new Map();
                chargeRows.forEach(c => {
                    const id = key(c);
                    if (!result.has(id)) result.set(id, { label: name(c), charges: 0, payments: 0, balance: 0, count: 0 });
                    const group = result.get(id);
                    group.charges += cents(c.amount); group.payments += cents(c.paid); group.balance += cents(c.balance); group.count++;
                });
                return [...result.values()];
            };
            let title = "";
            if (kind === "hosting") {
                title = "Hosting dues through " + reportData.asOfMonthBs + " BS";
                headings = ["Tenant", "Monthly rate NPR", "First billable month BS", "Last charged month BS", "Unpaid billed months", "Billed due NPR", "Months to charge", "Unbilled estimate NPR", "Total payable NPR"];
                rows = reportData.hosting.map(r => [account(r), r.plan ? money(r.plan.monthlyRate) : "Not configured",
                    r.plan?.startMonthBs || "—", r.lastChargedMonthBs || "—",
                    r.unpaidMonths.length + (r.unpaidMonths.length ? " · " + r.unpaidMonths.join(", ") : ""),
                    money(r.billedDue), r.plan ? r.unbilledMonths.length + (r.unbilledMonths.length ? " · " + r.unbilledMonths.join(", ") : "") : "Set hosting rate",
                    money(r.unbilledAmount), money(r.totalPayable)]);
                totals = [["Billed hosting due", sum(reportData.hosting, "billedDue")], ["Unbilled estimate", sum(reportData.hosting, "unbilledAmount")], ["Total payable incl. estimate", sum(reportData.hosting, "totalPayable")]];
                el("reportScope").textContent = "Through " + reportData.asOfMonthBs + " BS (inclusive). Unpaid months include partly paid months. Account-level payments are allocated chronologically for this report only. Unbilled amounts use the saved rate and are estimates until charged. Only charges with a recorded hosting period are included.";
            } else {
                if (kind === "charges") {
                    title = "Charge details";
                    headings = ["Tenant", "Date BS", "Charge type", "Description", "Vch / Bill No.", "Hosting period BS", "Charge NPR", "Paid NPR", "Balance NPR", "Dr/Cr"];
                    rows = chargeRows.map(c => [account(c), c.dateBs, c.chargeType, c.description, c.reference || "—",
                        c.fromMonthBs ? c.fromMonthBs + " to " + c.toMonthBs : "—", money(c.amount), money(c.paid), money(Math.abs(c.balance)), state(c.balance)]);
                } else if (kind === "types") {
                    title = "Summary by charge type";
                    headings = ["Charge type", "Entries", "Charges NPR", "Payments NPR", "Balance NPR", "Dr/Cr"];
                    rows = groups(c => c.chargeTypeId, c => c.chargeType).map(g =>
                        [g.label, g.count, money(g.charges / 100), money(g.payments / 100), money(Math.abs(g.balance) / 100), state(g.balance)]);
                } else {
                    title = "Summary by tenant";
                    headings = ["Tenant", "Charges NPR", "Payments NPR", "Balance NPR", "Dr/Cr"];
                    rows = type ? groups(c => c.tenantIdentifier, account).map(g =>
                        [g.label, money(g.charges / 100), money(g.payments / 100), money(Math.abs(g.balance) / 100), state(g.balance)])
                        : reportData.tenants.map(r => [account(r), money(r.charges), money(r.payments), money(Math.abs(r.balance)), state(r.balance)]);
                }
                const allTenants = kind === "tenants" && !type;
                const dr = allTenants ? sum(reportData.tenants, "charges") : sum(chargeRows, "amount");
                const cr = allTenants ? sum(reportData.tenants, "payments") : sum(chargeRows, "paid");
                totals = [["Total charges", dr], ["Total payments", cr], ["Net balance (Dr positive / Cr negative)", (cents(dr) - cents(cr)) / 100]];
                el("reportScope").textContent = "All recorded dates · " + el("reportTenant").selectedOptions[0].textContent
                    + " · " + el("reportChargeType").selectedOptions[0].textContent + ". Payments are account-level credits; charge detail uses chronological allocation for presentation only.";
            }
            el("reportTitle").textContent = title;
            el("reportHead").innerHTML = "<tr>" + headings.map(h => '<th scope="col">' + esc(h) + "</th>").join("") + "</tr>";
            el("reportBody").innerHTML = rows.length ? rows.map(row => "<tr>" + row.map(c => "<td>" + esc(c) + "</td>").join("") + "</tr>").join("")
                : '<tr><td colspan="' + headings.length + '" class="ledger-empty">No records match these filters.</td></tr>';
            el("reportFoot").innerHTML = '<tr><td colspan="' + headings.length + '">' + rows.length + " record(s)</td></tr>";
            el("reportTotals").innerHTML = totals.map(([label, value]) => '<article><span>' + esc(label) + '</span><strong>NPR ' + money(value) + '</strong></article>').join("");
            exportRows = [[title], [el("reportScope").textContent], [], headings, ...rows, [], ...totals.map(([l, v]) => [l, money(v)])];
            el("analyticsEmpty").hidden = true; el("analyticsContent").hidden = false;
            el("exportReport").disabled = false; el("printReport").disabled = false;
        }
        el("reportFilters").addEventListener("submit", event => { event.preventDefault(); loadReports(); });
        el("reportKind").addEventListener("change", renderReport);
        el("reportChargeType").addEventListener("change", renderReport);
        el("reportTenant").addEventListener("change", () => loadReports());
        el("reportMonth").addEventListener("input", () => {
            el("exportReport").disabled = true; el("printReport").disabled = true;
            el("reportScope").textContent = "Month changed. Generate the report to update the results.";
        });
        el("exportReport").addEventListener("click", () => {
            const csv = exportRows.map(row => row.map(v => {
                const text = String(v == null ? "" : v);
                return '"' + (/^[\s]*[=+\-@]/.test(text) ? "'" : "") + text.replace(/"/g, '""') + '"';
            }).join(",")).join("\r\n");
            const url = URL.createObjectURL(new Blob(["\uFEFF" + csv], { type: "text/csv;charset=utf-8;" }));
            const link = document.createElement("a"); link.href = url; link.download = "billing-" + el("reportKind").value + ".csv";
            link.click(); setTimeout(() => URL.revokeObjectURL(url), 1000);
        });
        el("printReport").addEventListener("click", () => window.print());
        return { loadSettings, renderLedger, loadReports, hasDraft: () => !!draft || busy, clearDraft: () => { draft = null; } };
    };
})();
