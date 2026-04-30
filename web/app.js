const portalUrl = "https://elsph.permataharapanku.sch.id";

const roles = {
  admin: {
    label: "Admin Sistem",
    defaultName: "Admin CBT",
    subtitle: "Memantau sistem, sesi ujian, integrasi LMS, dan seluruh aktivitas ruang ujian.",
    email: "admin@sph.edu",
    scope: "Semua sistem dan seluruh ruang ujian",
  },
  supervisor: {
    label: "Guru/Pengawas",
    defaultName: "Guru Pengawas",
    subtitle: "Memantau siswa peserta ujian dan meninjau indikasi kecurigaan.",
    email: "pengawas@sph.edu",
    scope: "Ruang ujian yang diawasi",
  },
};

let summary = {
  activeSessions: 0,
  suspiciousStudents: 0,
  connectedDevices: 0,
  systemReady: 0,
};

let examRooms = [];

let systemChecks = [];

let studentAlerts = [];

let studentSessions = [];

const navByRole = {
  admin: [
    ["home", "Dashboard", "DB"],
    ["systems", "Sistem", "SY"],
    ["students", "Siswa", "SW"],
    ["portal", "Portal", "PO"],
    ["profile", "Profil", "PR"],
  ],
  supervisor: [
    ["home", "Dashboard", "DB"],
    ["students", "Cek Siswa", "CS"],
    ["portal", "Portal", "PO"],
    ["profile", "Profil", "PR"],
  ],
};

let state = restoreSession() || {
  route: "login",
  role: "supervisor",
  userName: roles.supervisor.defaultName,
};

function restoreSession() {
  const raw = localStorage.getItem("elearning-web-session");
  if (!raw) return null;
  try {
    const parsed = JSON.parse(raw);
    const role = roles[parsed.role] ? parsed.role : "supervisor";
    return {
      route: "home",
      role,
      userName: parsed.userName || roles[role].defaultName,
    };
  } catch (_) {
    return {
      route: "home",
      role: "supervisor",
      userName: raw,
    };
  }
}

function html(strings, ...values) {
  return strings.reduce((out, str, index) => out + str + (values[index] ?? ""), "");
}

function escapeHtml(value) {
  return String(value)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#039;");
}

function setRoute(route, extra = {}) {
  state = { ...state, route, ...extra };
  render();
}

function statusClass(label) {
  if (label.includes("Tinggi") || label.includes("Perlu")) return "danger";
  if (label.includes("Sedang") || label.includes("peringatan")) return "warning";
  if (label.includes("Normal") || label.includes("Stabil") || label.includes("Aktif")) return "success";
  return "";
}

function role() {
  return roles[state.role] || roles.supervisor;
}

function renderLogin() {
  return html`
    <main class="login-screen">
      <section class="login-hero">
        <div>
          <span class="badge">CBT EXAMBRO MONITOR</span>
          <h1>Dashboard admin dan pengawas ujian</h1>
          <p>Web app dipakai admin untuk cek semua sistem, dan guru/pengawas untuk cek siswa jika ada indikasi kecurigaan.</p>
        </div>
        <div class="login-meta">
          <div class="metric"><strong>${summary.activeSessions}</strong><span>Sesi aktif</span></div>
          <div class="metric"><strong>${summary.suspiciousStudents}</strong><span>Perlu dicek</span></div>
          <div class="metric"><strong>${summary.systemReady}</strong><span>Sistem normal</span></div>
        </div>
      </section>
      <section class="login-panel">
        <h2>Masuk dashboard web</h2>
        <p class="muted">Pilih role sesuai akses yang digunakan.</p>
        <form id="loginForm">
          <div class="form-field">
            <label for="roleInput">Role</label>
            <select id="roleInput" name="roleInput">
              <option value="supervisor" ${state.role === "supervisor" ? "selected" : ""}>Guru/Pengawas</option>
              <option value="admin" ${state.role === "admin" ? "selected" : ""}>Admin Sistem</option>
            </select>
          </div>
          <div class="form-field">
            <label for="userName">Nama petugas</label>
            <input id="userName" name="userName" autocomplete="name" value="${escapeHtml(state.userName || role().defaultName)}" />
          </div>
          <div class="form-field">
            <label for="accessCode">Kode akses</label>
            <input id="accessCode" name="accessCode" inputmode="numeric" value="1234" />
          </div>
          <div id="loginError" class="error-box">Nama petugas dan kode akses wajib diisi.</div>
          <div class="login-actions">
            <button class="primary-button" type="submit">Masuk dashboard</button>
            <button class="secondary-button" type="button" id="openPortalLogin">Buka portal asli</button>
          </div>
        </form>
      </section>
    </main>
  `;
}

function shell(content, title, subtitle) {
  const navMarkup = navByRole[state.role].map(([key, label, icon]) => `
    <button class="nav-item ${state.route === key ? "is-active" : ""}" data-route="${key}">
      <span class="nav-icon">${icon}</span><span class="label">${label}</span>
    </button>
  `).join("");

  return html`
    <div class="workspace">
      <aside class="sidebar">
        <div class="brand"><span class="brand-mark">CB</span><span>CBT Exambro Monitor</span></div>
        <nav class="nav-list">${navMarkup}</nav>
        <div class="sidebar-footer">
          <div class="user-chip">
            <strong>${escapeHtml(state.userName)}</strong><br />
            ${role().label}<br />
            ${role().scope}
          </div>
        </div>
      </aside>
      <section class="content">
        <header class="topbar">
          <div class="page-title">
            <h1>${escapeHtml(title)}</h1>
            <p>${escapeHtml(subtitle)}</p>
          </div>
          <button class="ghost-button" id="logoutButton">Keluar</button>
        </header>
        <main class="main">${content}</main>
      </section>
      <nav class="mobile-tabs">${navMarkup}</nav>
    </div>
  `;
}

function renderHome() {
  const content = html`
    <div class="grid cols-3">
      <section class="panel summary-stat"><span>Sesi ujian aktif</span><strong>${summary.activeSessions}</strong></section>
      <section class="panel summary-stat"><span>Siswa perlu dicek</span><strong>${summary.suspiciousStudents}</strong></section>
      <section class="panel summary-stat"><span>Perangkat terhubung</span><strong>${summary.connectedDevices}</strong></section>
    </div>

    <div class="section-title"><h2>${state.role === "admin" ? "Status sistem utama" : "Indikasi kecurigaan terbaru"}</h2><p>${role().label}</p></div>
    <div class="list">
      ${(state.role === "admin" ? systemChecks.slice(0, 4) : studentAlerts.slice(0, 4)).map((item) => {
        if (state.role === "admin") {
          const [title, target, status, note] = item;
          return systemCard(title, target, status, note);
        }
        return studentAlertCard(item);
      }).join("") || emptyState("Belum ada data dari database asli. Hubungkan backend/API monitoring untuk menampilkan status.")}
    </div>

    <div class="section-title"><h2>Ruang ujian</h2><p>Ringkasan sesi berjalan</p></div>
    <div class="grid cols-2">
      ${examRooms.map(([room, students, warning, status]) => `
        <article class="item-card">
          <span class="pill ${statusClass(status)}">${status}</span>
          <h3>${room}</h3>
          <p>${students} - ${warning}</p>
        </article>
      `).join("") || emptyState("Belum ada data ruang ujian dari database.")}
    </div>
  `;
  return shell(content, `Halo, ${state.userName}`, role().subtitle);
}

function systemCard(title, target, status, note) {
  return `
    <article class="item-card">
      <span class="pill ${statusClass(status)}">${status}</span>
      <h3>${title}</h3>
      <p>${target}</p>
      <p class="muted">${note}</p>
    </article>
  `;
}

function studentAlertCard([name, className, risk, time, trigger, action]) {
  return `
    <article class="item-card alert-card">
      <span class="pill ${statusClass(risk)}">Risiko ${risk}</span>
      <h3>${name}</h3>
      <p>${className} - ${time}</p>
      <div class="table-list compact">
        <div class="table-row"><strong>Indikasi</strong><span>${trigger}</span></div>
        <div class="table-row"><strong>Tindakan</strong><span>${action}</span></div>
      </div>
    </article>
  `;
}

function emptyState(message) {
  return `
    <section class="panel empty-panel">
      <h3>Data belum tersedia</h3>
      <p>${message}</p>
    </section>
  `;
}

function renderSystems() {
  if (state.role !== "admin") {
    return shell(renderRestricted(), "Sistem", "Halaman ini hanya untuk Admin Sistem.");
  }
  const content = html`
    <div class="grid cols-3">
      <section class="panel summary-stat"><span>Sistem normal</span><strong>${summary.systemReady}</strong></section>
      <section class="panel summary-stat"><span>Perlu cek</span><strong>1</strong></section>
      <section class="panel summary-stat"><span>Portal</span><strong>OK</strong></section>
    </div>
    <div class="section-title"><h2>Cek sistem semua layanan</h2><p>Admin</p></div>
    <div class="list">
      ${systemChecks.map(([title, target, status, note]) => systemCard(title, target, status, note)).join("") || emptyState("Tidak ada data sistem karena belum tersambung ke database asli.")}
    </div>
  `;
  return shell(content, "Sistem", "Admin dapat mengecek seluruh sistem pendukung ujian.");
}

function renderStudents() {
  const content = html`
    <div class="grid cols-3">
      <section class="panel summary-stat"><span>Siswa aktif</span><strong>${studentSessions.length}</strong></section>
      <section class="panel summary-stat"><span>Indikasi tinggi</span><strong>2</strong></section>
      <section class="panel summary-stat"><span>Perlu follow-up</span><strong>${studentAlerts.length}</strong></section>
    </div>
    <div class="section-title"><h2>Cek siswa mencurigakan</h2><p>${state.role === "admin" ? "Semua ruang" : "Ruang pengawas"}</p></div>
    <div class="list">
      ${studentAlerts.map(studentAlertCard).join("") || emptyState("Tidak ada indikasi siswa karena belum tersambung ke database asli.")}
    </div>
    <div class="section-title"><h2>Sesi siswa aktif</h2><p>Status perangkat</p></div>
    <div class="table-list">
      ${studentSessions.map(([name, className, status, room, duration]) => `
        <div class="table-row">
          <strong>${name}</strong>
          <span>${className} - ${room} - ${duration} - ${status}</span>
        </div>
      `).join("") || emptyState("Belum ada sesi siswa aktif dari database.")}
    </div>
  `;
  return shell(content, "Cek Siswa", "Guru/pengawas meninjau siswa jika ada indikasi kecurigaan.");
}

function renderProfile() {
  const profile = role();
  const content = html`
    <div class="grid cols-2">
      <section class="panel">
        <h3>Profil petugas</h3>
        <div class="table-list">
          ${Object.entries({
            Nama: state.userName,
            Role: profile.label,
            Email: profile.email,
            Akses: profile.scope,
          }).map(([label, value]) => `<div class="table-row"><strong>${label}</strong><span>${value}</span></div>`).join("")}
        </div>
      </section>
      <section class="panel">
        <h3>Aturan akses</h3>
        <p>Admin mengecek semua sistem. Guru/pengawas mengecek siswa dan indikasi kecurigaan di ruang ujian.</p>
        <p><a href="${portalUrl}" target="_blank" rel="noreferrer">${portalUrl}</a></p>
      </section>
    </div>
  `;
  return shell(content, "Profil", "Identitas role dan cakupan akses dashboard web.");
}

function renderPortal() {
  const content = html`
    <section class="portal-box">
      <span class="badge">PORTAL LMS</span>
      <h2>Akses portal sekolah</h2>
      <p>Web app ini dipakai admin dan pengawas untuk monitoring. Siswa tetap memakai aplikasi Android di HP/emulator untuk login dan mengerjakan ujian.</p>
      <div class="login-actions">
        <a class="primary-button" href="${portalUrl}" target="_blank" rel="noreferrer">Buka portal asli</a>
        <button class="secondary-button" data-route="home">Kembali</button>
      </div>
    </section>
  `;
  return shell(content, "Portal", "Akses cepat ke portal LMS sekolah.");
}

function renderRestricted() {
  return html`
    <section class="portal-box">
      <span class="badge">AKSES TERBATAS</span>
      <h2>Halaman Admin Sistem</h2>
      <p>Gunakan role Admin Sistem untuk mengecek semua layanan dan integrasi.</p>
      <button class="secondary-button" data-route="home">Kembali ke dashboard</button>
    </section>
  `;
}

function render() {
  const app = document.querySelector("#app");
  const routes = {
    login: renderLogin,
    home: renderHome,
    systems: renderSystems,
    students: renderStudents,
    profile: renderProfile,
    portal: renderPortal,
  };
  app.innerHTML = (routes[state.route] || renderHome)();
  bindEvents();
}

async function loadMonitorData() {
  try {
    const response = await fetch("api/monitor.php", { cache: "no-store" });
    const payload = await response.json();
    if (!payload.success) return;

    summary = {
      activeSessions: Number(payload.summary?.activeSessions || 0),
      suspiciousStudents: Number(payload.summary?.suspiciousStudents || 0),
      connectedDevices: Number(payload.summary?.connectedDevices || 0),
      systemReady: Number(payload.summary?.systemReady || 0),
    };
    systemChecks = (payload.systemChecks || []).map((item) => [
      item.title,
      item.target,
      item.status,
      item.note,
    ]);
    studentAlerts = (payload.studentAlerts || []).map((item) => [
      item.student_name,
      item.event_type,
      item.event_type.includes("SCREEN") || item.event_type.includes("LEAVE") ? "Tinggi" : "Sedang",
      item.recorded_at,
      item.message,
      "Verifikasi dengan pengawas ruangan.",
    ]);
    studentSessions = (payload.studentSessions || []).map((item) => [
      item.student_name,
      item.exam_title,
      item.status,
      "Database",
      item.started_at,
    ]);
    examRooms = payload.examRooms || [];

    if (state.route !== "login") {
      render();
    }
  } catch (_) {
    // Dashboard stays empty until the PHP API and MySQL database are reachable.
  }
}

function bindEvents() {
  document.querySelectorAll("[data-route]").forEach((button) => {
    button.addEventListener("click", () => setRoute(button.dataset.route));
  });

  const roleInput = document.querySelector("#roleInput");
  const userName = document.querySelector("#userName");
  if (roleInput && userName) {
    roleInput.addEventListener("change", () => {
      const selectedRole = roleInput.value;
      if (!userName.value.trim() || Object.values(roles).some((item) => item.defaultName === userName.value.trim())) {
        userName.value = roles[selectedRole].defaultName;
      }
    });
  }

  const loginForm = document.querySelector("#loginForm");
  if (loginForm) {
    loginForm.addEventListener("submit", (event) => {
      event.preventDefault();
      const selectedRole = document.querySelector("#roleInput").value;
      const name = document.querySelector("#userName").value.trim();
      const code = document.querySelector("#accessCode").value.trim();
      const error = document.querySelector("#loginError");
      if (!name || !code) {
        error.classList.add("is-visible");
        return;
      }
      state = { route: "home", role: selectedRole, userName: name };
      localStorage.setItem("elearning-web-session", JSON.stringify({ role: selectedRole, userName: name }));
      render();
    });
  }

  const portalLogin = document.querySelector("#openPortalLogin");
  if (portalLogin) {
    portalLogin.addEventListener("click", () => window.open(portalUrl, "_blank", "noopener"));
  }

  const logout = document.querySelector("#logoutButton");
  if (logout) {
    logout.addEventListener("click", () => {
      localStorage.removeItem("elearning-web-session");
      state = { route: "login", role: "supervisor", userName: roles.supervisor.defaultName };
      render();
    });
  }
}

render();
loadMonitorData();
