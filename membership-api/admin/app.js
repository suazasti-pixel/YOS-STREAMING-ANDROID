"use strict";
const $ = id => document.getElementById(id);
let base = "";
let adminKey = "";
let users = [];
let latestOverview = null;
let events = [];
let eventRefreshTimer = null;
const date = value => value ? new Intl.DateTimeFormat("es-CO", { dateStyle: "medium", timeStyle: "short" }).format(new Date(value)) : "Pendiente de activación";
function message(text, kind = "") {
  for (const id of ["status", "dashboard-status"]) {
    const element = $(id); if (!element) continue;
    element.textContent = text; element.className = kind;
  }
}
async function api(path, options = {}) {
  const response = await fetch(base + path, { ...options, cache: "no-store", headers: { "content-type": "application/json", "x-yos-admin-key": adminKey, ...(options.headers || {}) } });
  const result = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(result.error || `Error HTTP ${response.status}`);
  return result;
}
function cell(row, text, className = "") { const td = row.insertCell(); td.textContent = text ?? "—"; if (className) td.className = className; return td; }
function renderUsers() {
  const tbody = $("users"); tbody.replaceChildren();
  for (const user of users) {
    const row = tbody.insertRow();
    cell(row, user.username || user.email || "(sin usuario)");
    cell(row, user.status === "active" ? "Activa" : "Suspendida", `tag ${user.status === "active" ? "" : "bad"}`);
    cell(row, date(user.expires_at));
    cell(row, date(user.last_login));
    cell(row, String(user.active_sessions ?? 0));
    const button = document.createElement("button"); button.className = "secondary"; button.textContent = "EDITAR"; button.addEventListener("click", () => editUser(user));
    const td = row.insertCell(); td.append(button);
  }
}
const eventLabels = { login_success: "Ingreso correcto", login_failed: "Intento fallido", catalog_access: "Catálogo abierto", login_expired: "Suscripción vencida", login_suspended: "Cuenta suspendida", change_requested: "Solicitud de cambio", activity_deleted: "Limpieza de actividad", user_deleted: "Cuenta eliminada" };
function eventDevice(event) {
  const value = event.details?.device || event.device_id || event.user_agent || "";
  if (!value) return "—";
  if (/android/i.test(value)) return /bluestacks/i.test(value) ? "BlueStacks Android" : "Android";
  if (/windows/i.test(value)) return "Windows";
  if (/iphone|ipad|ios/i.test(value)) return "iPhone/iPad";
  return value.length > 32 ? `${value.slice(0, 32)}…` : value;
}
function visibleEvents() {
  const search = $("events-search").value.trim().toLowerCase(); const type = $("events-type").value;
  return events.filter(event => {
    const text = [event.identifier, event.event, event.details?.app, eventDevice(event)].join(" ").toLowerCase();
    return (!type || event.event === type) && (!search || text.includes(search));
  });
}
function updateEventsSelection() {
  const selected = document.querySelectorAll(".event-select:checked").length;
  $("delete-events").disabled = selected === 0;
  $("delete-events").textContent = selected ? `BORRAR ${selected} SELECCIONADO${selected === 1 ? "" : "S"}` : "BORRAR SELECCIONADOS";
  const checks = [...document.querySelectorAll(".event-select")];
  $("select-all-events").checked = checks.length > 0 && checks.every(check => check.checked);
  $("select-all-events").indeterminate = selected > 0 && selected < checks.length;
}
function renderEvents() {
  const filtered = visibleEvents(); const tbody = $("events"); tbody.replaceChildren();
  $("events-summary").textContent = `${filtered.length} de ${events.length} registros cargados. Selecciona los que quieras borrar.`;
  if (!filtered.length) { const row = tbody.insertRow(); const empty = cell(row, "No hay actividad con esos filtros.", "activity-empty"); empty.colSpan = 6; updateEventsSelection(); return; }
  for (const event of filtered) {
    const row = tbody.insertRow(); const select = document.createElement("input"); select.type = "checkbox"; select.className = "event-select"; select.value = event.id; select.setAttribute("aria-label", `Seleccionar actividad de ${event.identifier}`); select.addEventListener("change", updateEventsSelection); row.insertCell().append(select);
    cell(row, date(event.created_at)); cell(row, event.identifier); cell(row, eventLabels[event.event] || event.event, `event-tag ${event.event}`); cell(row, event.details?.app || "Aplicación YOS"); const device = cell(row, eventDevice(event), "device-cell"); device.title = event.user_agent || event.details?.device || event.device_id || "";
  }
  updateEventsSelection();
}
async function loadEvents() {
  const limit = Number($("events-limit").value || 50); const data = await api(`/v1/admin/events?limit=${limit}`);
  events = data.events || []; renderEvents();
  $("events-status").textContent = `Actualizado a las ${new Intl.DateTimeFormat("es-CO", { hour: "2-digit", minute: "2-digit" }).format(new Date())}.`;
}
function exportEvents() {
  const rows = visibleEvents(); if (!rows.length) return message("No hay registros visibles para exportar.", "error");
  const csv = [["Fecha", "Usuario", "Evento", "Aplicación", "Dispositivo"], ...rows.map(event => [date(event.created_at), event.identifier, eventLabels[event.event] || event.event, event.details?.app || "Aplicación YOS", eventDevice(event)])].map(row => row.map(value => `"${String(value).replaceAll('"', '""')}"`).join(",")).join("\n");
  const url = URL.createObjectURL(new Blob(["\uFEFF" + csv], { type: "text/csv;charset=utf-8" })); const link = document.createElement("a"); link.href = url; link.download = `yos-actividad-${new Date().toISOString().slice(0, 10)}.csv`; link.click(); URL.revokeObjectURL(url);
}
async function deleteSelectedEvents() {
  const ids = [...document.querySelectorAll(".event-select:checked")].map(check => Number(check.value)).filter(Number.isSafeInteger); if (!ids.length) { $("events-status").textContent = "No se encontraron identificadores válidos para borrar."; $("events-status").className = "error"; return; }
  if (!window.confirm(`¿Borrar definitivamente ${ids.length} registro${ids.length === 1 ? "" : "s"} de actividad? Esta acción no se puede deshacer.`)) return;
  $("delete-events").disabled = true;
  $("events-status").textContent = `Borrando ${ids.length} registro${ids.length === 1 ? "" : "s"}…`; $("events-status").className = "muted";
  try {
    const result = await api("/v1/admin/events", { method: "DELETE", body: JSON.stringify({ ids }) });
    const deleted = Number(result.deleted || 0);
    await loadEvents(); await loadOverview();
    const text = deleted ? `${deleted} registro${deleted === 1 ? "" : "s"} de actividad eliminado${deleted === 1 ? "" : "s"}.` : "No se encontró ningún registro para borrar. Actualiza la lista e inténtalo otra vez.";
    $("events-status").textContent = text; $("events-status").className = deleted ? "ok" : "error"; message(text, deleted ? "ok" : "error");
  }
  catch (error) { const text = `No se pudo borrar: ${error.message}`; $("events-status").textContent = text; $("events-status").className = "error"; message(text, "error"); }
  finally { updateEventsSelection(); }
}
function setEventsAutoRefresh() {
  if (eventRefreshTimer) window.clearInterval(eventRefreshTimer); eventRefreshTimer = null;
  if ($("events-auto-refresh").checked) eventRefreshTimer = window.setInterval(() => loadEvents().catch(error => { $("events-status").textContent = error.message; }), 60_000);
}
function renderOverview(data) {
  latestOverview = data;
  $("stat-total").textContent = String(data.totalUsers ?? 0);
  $("stat-active").textContent = String(data.activeUsers ?? 0);
  $("stat-today").textContent = String(data.activeToday ?? 0);
  $("stat-sessions").textContent = String(data.activeSessions ?? 0);
  $("stat-expiring").textContent = String(data.expiringSoon ?? 0);
  $("stat-expired").textContent = String(data.expired ?? 0);
  $("stat-logins-24h").textContent = String(data.loginsLast24Hours ?? 0);
  $("stat-catalog-24h").textContent = String(data.catalogAccessLast24Hours ?? 0);
  $("connected-apps").textContent = "Aplicaciones conectadas: " + ((data.connectedApps || []).join(", ") || "aún sin accesos registrados.");
}
function renderSourceHealth(data) {
  $("source-health-status").textContent = data.configured ? (data.available ? "Disponible" : "Revisar") : "Sin configurar";
  $("source-health-days").textContent = Number.isFinite(data.daysRemaining) ? `${data.daysRemaining} días` : "No informado";
  $("source-health-checked").textContent = new Intl.DateTimeFormat("es-CO", { hour: "2-digit", minute: "2-digit" }).format(new Date());
  $("source-health-message").textContent = data.message || "Sin información del proveedor.";
}
async function loadSourceHealth() {
  const appId = $("update-config-form").elements.appId.value || "yos-xtream-android";
  $("source-health-message").textContent = "Comprobando fuente central protegida…";
  try { const data = await api(`/v1/admin/source-health?app=${encodeURIComponent(appId)}`); renderSourceHealth(data); }
  catch (error) { $("source-health-status").textContent = "No disponible"; $("source-health-days").textContent = "—"; $("source-health-checked").textContent = "—"; $("source-health-message").textContent = error.message; }
}
async function copyOwnerReport() {
  const report = [
    "REPORTE PRIVADO YOS",
    `Generado: ${new Intl.DateTimeFormat("es-CO", { dateStyle: "medium", timeStyle: "short" }).format(new Date())}`,
    `Cuentas: ${latestOverview?.totalUsers ?? 0} | Activas: ${latestOverview?.activeUsers ?? 0}`,
    `Ingresos últimas 24 h: ${latestOverview?.loginsLast24Hours ?? 0}`,
    `Aperturas de catálogo últimas 24 h: ${latestOverview?.catalogAccessLast24Hours ?? 0}`,
    `Sesiones abiertas: ${latestOverview?.activeSessions ?? 0}`,
    `Vencen en 7 días: ${latestOverview?.expiringSoon ?? 0} | Vencidas: ${latestOverview?.expired ?? 0}`,
    `Fuente central: ${$("source-health-status").textContent} | ${$("source-health-days").textContent}`
  ].join("\n");
  try { await navigator.clipboard.writeText(report); message("Reporte copiado. Puedes pegarlo donde lo necesites.", "ok"); }
  catch { window.prompt("Copia este reporte:", report); }
}
function setUpdateStatus(text, kind = "") { const element = $("updates-status"); element.textContent = text; element.className = kind || "muted"; }
function updateSourceFields() {
  const type = $("update-config-form").elements.sharedSourceType.value;
  document.querySelectorAll(".shared-m3u-field").forEach(element => { element.hidden = type !== "m3u"; });
  document.querySelectorAll(".shared-xtream-field").forEach(element => { element.hidden = type !== "xtream"; });
}
function fillUpdateConfig(config) {
  const form = $("update-config-form"); if (!config) return;
  form.elements.appId.value = config.app_id || "yos-xtream-android";
  form.elements.platform.value = config.platform || "android";
  const publishedCode = Number(config.current_version_code || 0);
  form.elements.currentVersionCode.value = Math.max(49, publishedCode);
  form.elements.currentVersionName.value = publishedCode >= 49 ? (config.current_version_name || "2.44") : "2.44";
  form.elements.minimumVersionCode.value = config.minimum_version_code ?? 0;
  form.elements.updateMode.value = config.update_mode || "none";
  form.elements.downloadUrl.value = config.download_url || "";
  form.elements.releaseNotes.value = config.release_notes || "";
  form.elements.announcement.value = config.announcement || "";
  form.elements.maintenanceEnabled.value = String(Boolean(config.maintenance_enabled));
  form.elements.maintenanceMessage.value = config.maintenance_message || "";
  form.elements.sharedCatalogEnabled.value = String(Boolean(config.shared_catalog_enabled));
  form.elements.sharedSourceType.value = config.shared_source_type || "m3u";
  form.elements.sharedM3uUrl.value = "";
  form.elements.sharedXtreamServer.value = "";
  form.elements.sharedXtreamUsername.value = "";
  form.elements.sharedXtreamPassword.value = "";
  $("shared-source-status").textContent = config.shared_catalog_configured ? "Fuente central ya configurada y protegida. Déjala en blanco para conservarla; completa los campos para reemplazarla." : "La fuente se cifra en el servidor. Las credenciales nunca se vuelven a mostrar.";
  updateSourceFields();
}
async function loadUpdateConfig() {
  try { const data = await api("/v1/admin/apps"); const app = (data.apps || []).find(item => item.app_id === $("update-config-form").elements.appId.value) || data.apps?.[0]; fillUpdateConfig(app); setUpdateStatus("Configuración central cargada.", "ok"); }
  catch { setUpdateStatus("Actualiza la función YOS Membership para activar el Centro de actualizaciones.", "muted"); }
}
function renderChangeRequests(requests) {
  const tbody = $("change-requests"); tbody.replaceChildren();
  if (!requests.length) { const row = tbody.insertRow(); const empty = cell(row, "No hay solicitudes pendientes."); empty.colSpan = 5; return; }
  for (const request of requests) {
    const row = tbody.insertRow();
    cell(row, date(request.created_at));
    cell(row, request.username || request.email || "—");
    cell(row, request.request_type === "username" ? "Cambiar usuario" : "Cambiar contraseña");
    cell(row, request.message || "—");
    const actions = row.insertCell();
    const edit = document.createElement("button"); edit.className = "secondary"; edit.textContent = "EDITAR CUENTA"; edit.addEventListener("click", () => { const user = users.find(item => item.id === request.user_id); if (user) editUser(user); });
    const resolve = document.createElement("button"); resolve.className = "secondary"; resolve.textContent = "RESOLVER"; resolve.addEventListener("click", () => resolveChangeRequest(request.id, "resolve"));
    const reject = document.createElement("button"); reject.className = "secondary"; reject.textContent = "RECHAZAR"; reject.addEventListener("click", () => resolveChangeRequest(request.id, "reject"));
    actions.append(edit, resolve, reject);
  }
}
async function loadChangeRequests() {
  const data = await api("/v1/admin/change-requests?status=pending");
  renderChangeRequests(data.requests || []);
}
async function resolveChangeRequest(id, action) {
  const note = window.prompt(action === "resolve" ? "Nota opcional para registrar la solución:" : "Motivo opcional del rechazo:", "");
  if (note === null) return;
  try { await api(`/v1/admin/change-requests/${id}/${action}`, { method: "POST", body: JSON.stringify({ note }) }); await loadChangeRequests(); message("Solicitud actualizada.", "ok"); }
  catch (error) { message(error.message, "error"); }
}
async function loadOverview() {
  const overviewData = await api("/v1/admin/overview").catch(() => null);
  if (overviewData) renderOverview(overviewData);
  else $("connected-apps").textContent = "El resumen se activará al actualizar la función YOS Membership.";
}
async function refresh() {
  message("Cargando cuentas y actividad…");
  const [userData, changeData] = await Promise.all([api("/v1/admin/users"), api("/v1/admin/change-requests?status=pending")]);
  users = userData.users; renderUsers(); renderChangeRequests(changeData.requests || []);
  await Promise.all([loadEvents(), loadOverview()]);
  await loadUpdateConfig();
  await loadSourceHealth();
  message("Conectado. Las contraseñas nunca se muestran.", "ok");
}
function editUser(user) {
  const form = $("edit-form"); form.elements.id.value = user.id; form.elements.username.value = user.username || (user.email || "").split("@")[0];
  form.elements.email.value = user.email || ""; form.elements.password.value = ""; form.elements.status.value = user.status;
  form.elements.days.value = "";
  if (user.expires_at) { const current = new Date(user.expires_at); const local = new Date(current.getTime() - current.getTimezoneOffset() * 60000); form.elements.expiresAt.value = local.toISOString().slice(0, 16); }
  else form.elements.expiresAt.value = "";
  $("edit-panel").hidden = false; $("edit-panel").scrollIntoView({ behavior: "smooth", block: "center" });
}
$("connect").addEventListener("click", async () => {
  base = $("api-url").value.trim().replace(/\/+$/, ""); adminKey = $("admin-key").value;
  if (!base.startsWith("https://") || adminKey.length < 32) return message("Usa una URL HTTPS y la clave administrativa configurada en el servidor.", "error");
  try { await refresh(); $("dashboard").hidden = false; $("auth-panel").hidden = true; sessionStorage.setItem("yos-admin-url", base); }
  catch (error) { message(error.message, "error"); }
});
$("create-form").addEventListener("submit", async event => {
  event.preventDefault(); const data = Object.fromEntries(new FormData(event.currentTarget)); data.days = Number(data.days);
  try { await api("/v1/admin/users", { method: "POST", body: JSON.stringify(data) }); event.currentTarget.reset(); event.currentTarget.elements.days.value = "30"; await refresh(); }
  catch (error) { message(error.message, "error"); }
});
$("edit-form").addEventListener("submit", async event => {
  event.preventDefault(); const values = Object.fromEntries(new FormData(event.currentTarget)); const id = values.id; delete values.id;
  if (values.days) values.days = Number(values.days); else delete values.days;
  for (const key of ["email", "password", "expiresAt"]) if (!values[key]) delete values[key];
  if (values.expiresAt) values.expiresAt = new Date(values.expiresAt).toISOString();
  try { await api(`/v1/admin/users/${id}`, { method: "PATCH", body: JSON.stringify(values) }); $("edit-panel").hidden = true; await refresh(); }
  catch (error) { message(error.message, "error"); }
});
$("update-config-form").addEventListener("submit", async event => {
  event.preventDefault(); const values = Object.fromEntries(new FormData(event.currentTarget));
  const appId = String(values.appId || ""); delete values.appId;
  values.currentVersionCode = Number(values.currentVersionCode); values.minimumVersionCode = Number(values.minimumVersionCode); values.maintenanceEnabled = values.maintenanceEnabled === "true"; values.sharedCatalogEnabled = values.sharedCatalogEnabled === "true";
  try { await api(`/v1/admin/apps/${encodeURIComponent(appId)}`, { method: "PUT", body: JSON.stringify(values) }); setUpdateStatus("Configuración publicada. Las apps la recibirán al abrirse.", "ok"); }
  catch (error) { setUpdateStatus(error.message, "error"); }
});
$("shared-source-type").addEventListener("change", updateSourceFields);
$("reload").addEventListener("click", () => refresh().catch(error => message(error.message, "error")));
$("reload-events").addEventListener("click", () => loadEvents().catch(error => { $("events-status").textContent = error.message; }));
$("events-search").addEventListener("input", renderEvents);
$("events-type").addEventListener("change", renderEvents);
$("events-limit").addEventListener("change", () => loadEvents().catch(error => { $("events-status").textContent = error.message; }));
$("events-auto-refresh").addEventListener("change", setEventsAutoRefresh);
$("select-all-events").addEventListener("change", event => { document.querySelectorAll(".event-select").forEach(check => { check.checked = event.currentTarget.checked; }); updateEventsSelection(); });
$("export-events").addEventListener("click", exportEvents);
$("delete-events").addEventListener("click", deleteSelectedEvents);
$("reload-change-requests").addEventListener("click", () => loadChangeRequests().catch(error => message(error.message, "error")));
$("reload-updates").addEventListener("click", () => loadUpdateConfig());
$("reload-owner-monitoring").addEventListener("click", () => loadSourceHealth());
$("copy-owner-report").addEventListener("click", () => copyOwnerReport());
$("cancel-edit").addEventListener("click", () => { $("edit-panel").hidden = true; });
$("delete-user").addEventListener("click", async () => {
  const form = $("edit-form");
  const id = form.elements.id.value;
  const username = form.elements.username.value || "esta cuenta";
  if (!id) return;
  const confirmed = window.confirm(`¿Eliminar definitivamente la cuenta “${username}”? Esta acción no se puede deshacer. Se borrarán su suscripción, sesiones y solicitudes; el historial de actividad quedará sin vincular a la cuenta.`);
  if (!confirmed) return;
  try {
    await api(`/v1/admin/users/${id}`, { method: "DELETE" });
    $("edit-panel").hidden = true;
    await refresh();
    message("Cuenta eliminada definitivamente.", "ok");
  } catch (error) { message(error.message, "error"); }
});
$("disconnect").addEventListener("click", () => { adminKey = ""; sessionStorage.clear(); location.reload(); });
// El panel puede abrirse directamente desde Windows. En ese caso no tiene un
// origen HTTP propio, por eso se preconfigura la URL pública de YOS Membership.
$("api-url").value = sessionStorage.getItem("yos-admin-url") || "https://qaiptsxbgwqjosqqvnkp.supabase.co/functions/v1/yos-membership";
