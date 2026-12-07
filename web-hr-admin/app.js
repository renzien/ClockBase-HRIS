import { initializeApp } from "https://www.gstatic.com/firebasejs/11.3.0/firebase-app.js";
import {
  createUserWithEmailAndPassword,
  getAuth,
  onAuthStateChanged,
  signInWithEmailAndPassword,
  signOut
} from "https://www.gstatic.com/firebasejs/11.3.0/firebase-auth.js";
import {
  addDoc,
  collection,
  deleteDoc,
  doc,
  getDoc,
  getDocs,
  getFirestore,
  limit,
  query,
  serverTimestamp,
  setDoc,
  updateDoc,
  where
} from "https://www.gstatic.com/firebasejs/11.3.0/firebase-firestore.js";

const $ = (id) => document.getElementById(id);

const state = {
  db: null,
  primaryAuth: null,
  secondaryAuth: null,
  currentAdmin: null,
  isRegisteringAdmin: false,
  company: {
    code: "RNZ-2026",
    name: "PT. Renzien Interactive",
    officeAddress: "CoHive Menara Tekno, Jl. H. Fachrudin No.19, Kebon Sirih, Jakarta Pusat",
    officeLat: -6.1856,
    officeLng: 106.8172,
    maxRadiusMeters: 50,
    shiftLabel: "Shift Reguler · 08:00 - 17:00"
  },
  employees: [],
  attendances: [],
  leaves: [],
  overtimes: [],
  reimburses: [],
  kasbons: [],
  lastCreatedCred: null,
  pendingReject: null
};

const PAGE_META = {
  dashboard: ["Dashboard Overview", "Ringkasan kehadiran, persetujuan, dan aktivitas karyawan real-time"],
  employees: ["Data Karyawan", "Kelola akun karyawan, jabatan, status PTKP, dan kuota cuti"],
  "create-employee": ["Buat Akun Karyawan", "Daftarkan akun login Android & profil ESS karyawan baru"],
  attendance: ["Monitoring Absensi", "Periksa foto selfie Cloudflare, lokasi GPS, dan jam kerja"],
  payroll: ["Payroll, Pengumuman & Pengaturan", "Kelola klaim reimburse, kasbon, export CSV, pengumuman & geofence"]
};

function showToast(msg) {
  const el = $("toast");
  el.textContent = msg;
  el.classList.remove("hidden");
  clearTimeout(showToast._timer);
  showToast._timer = setTimeout(() => el.classList.add("hidden"), 3400);
}

function showAuthAlert(msg) {
  const el = $("auth-alert");
  if (!msg) {
    el.classList.add("hidden");
    el.textContent = "";
    return;
  }
  el.textContent = msg;
  el.classList.remove("hidden");
}

function formatRupiah(n) {
  return "Rp " + Number(n || 0).toLocaleString("id-ID");
}

function statusPillHtml(status) {
  const s = status || "Menunggu";
  let cls = "warning";
  if (["Disetujui", "Cair", "Tepat Waktu", "HR_ADMIN"].includes(s)) cls = "success";
  else if (["Ditolak", "Telat"].includes(s)) cls = "error";
  return `<span class="status-pill ${cls}">${escapeHtml(s)}</span>`;
}

function escapeHtml(str) {
  return String(str || "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}

function todayWibKey() {
  return new Intl.DateTimeFormat("en-CA", { timeZone: "Asia/Jakarta" }).format(new Date());
}

function switchPage(pageKey) {
  document.querySelectorAll(".nav-item").forEach((btn) => {
    btn.classList.toggle("active", btn.dataset.page === pageKey);
  });
  document.querySelectorAll(".page-section").forEach((sec) => {
    sec.classList.toggle("hidden", sec.id !== `page-${pageKey}`);
  });
  const [title, sub] = PAGE_META[pageKey] || ["ClockBase HR", ""];
  $("page-title").textContent = title;
  $("page-subtitle").textContent = sub;
}

async function enterAdminPortal(user, profile) {
  state.currentAdmin = profile;
  showAuthAlert("");
  $("auth-view").classList.add("hidden");
  $("app-view").classList.remove("hidden");
  $("admin-name").textContent = profile.fullName || "HR Admin";
  $("admin-email").textContent = profile.email || user.email;
  $("admin-avatar").textContent = (profile.fullName || "HR")
    .split(" ")
    .filter(Boolean)
    .slice(0, 2)
    .map((w) => w[0].toUpperCase())
    .join("");
  await loadAllData();
}

async function initFirebase() {
  const res = await fetch("/api/config");
  const cfg = await res.json();
  if (!cfg.apiKey || !cfg.projectId) {
    showAuthAlert("Konfigurasi Firebase belum tersedia di server.");
    return;
  }
  const app = initializeApp(cfg);
  const creatorApp = initializeApp(cfg, "EmployeeCreator");
  state.primaryAuth = getAuth(app);
  state.secondaryAuth = getAuth(creatorApp);
  state.db = getFirestore(app);

  onAuthStateChanged(state.primaryAuth, async (user) => {
    if (state.isRegisteringAdmin) return;
    if (!user) {
      state.currentAdmin = null;
      $("app-view").classList.add("hidden");
      $("auth-view").classList.remove("hidden");
      return;
    }
    let profile = null;
    try {
      const profileSnap = await getDoc(doc(state.db, "employees", user.uid));
      profile = profileSnap.exists() ? profileSnap.data() : null;
    } catch (err) {
      showAuthAlert("Gagal memverifikasi profil admin: " + err.message);
      await signOut(state.primaryAuth);
      return;
    }
    if (!profile || profile.role !== "HR_ADMIN") {
      showAuthAlert("Akses ditolak. Hanya akun dengan role HR_ADMIN yang dapat membuka Portal HR.");
      await signOut(state.primaryAuth);
      return;
    }
    await enterAdminPortal(user, profile);
  });
}

async function loadAllData() {
  const db = state.db;
  if (!db) return;
  try {
    const [empSnap, attSnap, leaveSnap, otSnap, reimbSnap, kasbonSnap, compSnap] = await Promise.all([
      getDocs(collection(db, "employees")),
      getDocs(collection(db, "attendances")),
      getDocs(collection(db, "leave_requests")),
      getDocs(collection(db, "overtimes")),
      getDocs(collection(db, "reimbursements")),
      getDocs(collection(db, "loans_kasbon")),
      getDoc(doc(db, "companies", state.currentAdmin?.companyCode || "RNZ-2026"))
    ]);

    const sortDesc = (arr) => arr.sort((a, b) => (b.createdAt?.seconds || 0) - (a.createdAt?.seconds || 0));

    state.employees = empSnap.docs.map((d) => ({ uid: d.id, ...d.data() }));
    state.attendances = sortDesc(attSnap.docs.map((d) => ({ id: d.id, ...d.data() })));
    state.leaves = sortDesc(leaveSnap.docs.map((d) => ({ id: d.id, ...d.data() })));
    state.overtimes = sortDesc(otSnap.docs.map((d) => ({ id: d.id, ...d.data() })));
    state.reimburses = sortDesc(reimbSnap.docs.map((d) => ({ id: d.id, ...d.data() })));
    state.kasbons = sortDesc(kasbonSnap.docs.map((d) => ({ id: d.id, ...d.data() })));

    if (compSnap.exists()) {
      state.company = { ...state.company, ...compSnap.data() };
    }

    renderAll();
  } catch (err) {
    console.error(err);
    showToast("Gagal memuat sebagian data Firestore: " + err.message);
  }
}

function getUnifiedRequests() {
  return [
    ...state.leaves.map((x) => ({
      collection: "leave_requests",
      type: "Cuti",
      id: x.id,
      name: x.employeeName || "-",
      title: `${x.type || "Cuti"} · ${x.startDate} (${x.totalDays || 1} hr)`,
      detail: x.reason || "",
      status: x.status || "Menunggu",
      photoUrl: x.attachmentUrl || "",
      amount: 0,
      sec: x.createdAt?.seconds || 0
    })),
    ...state.overtimes.map((x) => ({
      collection: "overtimes",
      type: "Lembur",
      id: x.id,
      name: x.employeeName || "-",
      title: `Lembur ${x.date} · ${x.durationHours} jam`,
      detail: `${formatRupiah(x.estimatedPay)} · ${x.description || ""}`,
      status: x.status || "Menunggu",
      photoUrl: "",
      amount: Number(x.estimatedPay || 0),
      sec: x.createdAt?.seconds || 0
    })),
    ...state.reimburses.map((x) => ({
      collection: "reimbursements",
      type: "Reimburse",
      id: x.id,
      name: x.employeeName || "-",
      title: `${x.merchantName || "Klaim"} · ${formatRupiah(x.amount)}`,
      detail: `${x.category || ""} · ${x.receiptDate || ""} ${x.notes ? "· " + x.notes : ""}`,
      status: x.status || "Diproses",
      photoUrl: x.receiptUrl || "",
      amount: Number(x.amount || 0),
      sec: x.createdAt?.seconds || 0
    })),
    ...state.kasbons.map((x) => ({
      collection: "loans_kasbon",
      type: "Kasbon",
      id: x.id,
      name: x.employeeName || "-",
      title: `Kasbon EWA · ${formatRupiah(x.amount)}`,
      detail: `Tenor ${x.tenorMonths || 1} bln · ${x.reason || ""}`,
      status: x.status || "Menunggu",
      photoUrl: "",
      amount: Number(x.amount || 0),
      sec: x.createdAt?.seconds || 0
    }))
  ].sort((a, b) => b.sec - a.sec);
}

function renderAll() {
  $("company-chip").textContent = `${state.company.code} · ${state.company.name}`;
  renderDashboard();
  renderEmployees();
  renderAttendance();
  renderPayrollAndSettings();
}

function renderDashboard() {
  const today = todayWibKey();
  const todayAtt = state.attendances.filter((a) => a.dateKey === today);
  const requests = getUnifiedRequests();
  const pendingReqs = requests.filter((r) => ["Menunggu", "Diproses"].includes(r.status));
  const totalReimb = state.reimburses.reduce((acc, r) => acc + Number(r.amount || 0), 0);

  $("kpi-employees").textContent = String(state.employees.length);
  $("kpi-attendance-today").textContent = String(todayAtt.length);
  $("kpi-today-date").textContent = `Tanggal ${today} (WIB)`;
  $("kpi-pending").textContent = String(pendingReqs.length);
  $("kpi-reimburse").textContent = formatRupiah(totalReimb);
  $("inbox-count-badge").textContent = `${pendingReqs.length} Menunggu`;

  // Inbox
  const inboxEl = $("inbox-list");
  if (pendingReqs.length === 0) {
    inboxEl.innerHTML = `<div class="empty-box">Semua pengajuan karyawan sudah diproses.</div>`;
  } else {
    inboxEl.innerHTML = pendingReqs.slice(0, 8).map((item) => `
      <div class="row-card">
        <div class="row-card-top">
          <strong>${escapeHtml(item.name)} · <span class="chip-badge">${escapeHtml(item.type)}</span></strong>
          ${statusPillHtml(item.status)}
        </div>
        <div><strong>${escapeHtml(item.title)}</strong></div>
        <div class="muted-text">${escapeHtml(item.detail)}</div>
        <div class="row-actions">
          <button class="btn btn-sm btn-success" data-approve="${item.collection}|${item.id}|${item.type}" type="button">Setujui</button>
          <button class="btn btn-sm btn-outline-danger" data-reject="${item.collection}|${item.id}" type="button">Tolak</button>
        </div>
      </div>
    `).join("");
  }

  // 7-day chart
  const chartEl = $("attendance-chart");
  const days = [];
  for (let i = 6; i >= 0; i--) {
    const d = new Date();
    d.setDate(d.getDate() - i);
    const key = new Intl.DateTimeFormat("en-CA", { timeZone: "Asia/Jakarta" }).format(d);
    const lbl = key.slice(5);
    const count = state.attendances.filter((a) => a.dateKey === key).length;
    days.push({ lbl, count });
  }
  const maxC = Math.max(1, ...days.map((x) => x.count));
  chartEl.innerHTML = days.map((d) => {
    const hPct = Math.max(8, Math.round((d.count / maxC) * 95));
    return `
      <div class="bar-col">
        <div class="bar-val">${d.count}</div>
        <div class="bar-fill" style="height:${hPct}px"></div>
        <div class="bar-lbl">${d.lbl}</div>
      </div>
    `;
  }).join("");

  // Recent Attendance
  const recEl = $("recent-attendance-list");
  if (state.attendances.length === 0) {
    recEl.innerHTML = `<div class="empty-box">Belum ada log absensi karyawan.</div>`;
  } else {
    recEl.innerHTML = state.attendances.slice(0, 5).map((a) => `
      <div class="row-card">
        <div class="row-card-top">
          <strong>${escapeHtml(a.employeeName || a.employeeId)}</strong>
          ${statusPillHtml(a.status)}
        </div>
        <div class="muted-text">${escapeHtml(a.dateKey)} · Masuk ${escapeHtml(a.clockInTime || "-")} · Pulang ${escapeHtml(a.clockOutTime || "--:--")}</div>
      </div>
    `).join("");
  }
}

function renderEmployees() {
  const deptSelect = $("emp-dept-filter");
  const currentDept = deptSelect.value;
  const depts = [...new Set(state.employees.map((e) => e.department).filter(Boolean))];
  deptSelect.innerHTML = `<option value="ALL">Semua Departemen</option>` +
    depts.map((d) => `<option value="${escapeHtml(d)}">${escapeHtml(d)}</option>`).join("");
  if ([...deptSelect.options].some((o) => o.value === currentDept)) deptSelect.value = currentDept;

  const q = ($("emp-search").value || "").toLowerCase();
  const filtered = state.employees.filter((e) => {
    const matchDept = deptSelect.value === "ALL" || e.department === deptSelect.value;
    const matchQ = !q ||
      (e.fullName || "").toLowerCase().includes(q) ||
      (e.email || "").toLowerCase().includes(q) ||
      (e.employeeId || "").toLowerCase().includes(q) ||
      (e.jobTitle || "").toLowerCase().includes(q);
    return matchDept && matchQ;
  });

  const tbody = $("employees-tbody");
  if (filtered.length === 0) {
    tbody.innerHTML = `<tr><td colspan="5"><div class="empty-box">Belum ada data karyawan yang sesuai.</div></td></tr>`;
    return;
  }
  tbody.innerHTML = filtered.map((e) => `
    <tr>
      <td>
        <strong>${escapeHtml(e.fullName)}</strong><br />
        <span class="muted-text">${escapeHtml(e.email)}</span>
      </td>
      <td>
        <strong>${escapeHtml(e.employeeId)}</strong><br />
        ${statusPillHtml(e.role || "EMPLOYEE")}
      </td>
      <td>
        <strong>${escapeHtml(e.jobTitle)}</strong><br />
        <span class="muted-text">${escapeHtml(e.department)}</span>
      </td>
      <td>
        ${Number(e.annualLeaveBalance ?? 12)}/${Number(e.annualLeaveQuota ?? 12)} hr<br />
        <span class="muted-text">PTKP ${escapeHtml(e.ptkpStatus || "TK/0")}</span>
      </td>
      <td>
        <div class="row-actions">
          <button class="btn btn-sm btn-secondary" data-edit-emp="${e.uid}" type="button">Edit</button>
          <button class="btn btn-sm btn-outline-danger" data-del-emp="${e.uid}" type="button">Hapus</button>
        </div>
      </td>
    </tr>
  `).join("");
}

function renderAttendance() {
  const dateFilter = $("att-date-filter").value;
  const statusFilter = $("att-status-filter").value;
  const filtered = state.attendances.filter((a) => {
    const matchDate = !dateFilter || a.dateKey === dateFilter;
    const matchStatus = statusFilter === "ALL" || a.status === statusFilter;
    return matchDate && matchStatus;
  });

  const tbody = $("attendance-tbody");
  if (filtered.length === 0) {
    tbody.innerHTML = `<tr><td colspan="4"><div class="empty-box">Belum ada catatan absensi.</div></td></tr>`;
    return;
  }
  tbody.innerHTML = filtered.map((a) => `
    <tr class="clickable" data-att-id="${escapeHtml(a.id)}">
      <td>${escapeHtml(a.dateKey)}</td>
      <td><strong>${escapeHtml(a.employeeName || "-")}</strong><br /><span class="muted-text">${escapeHtml(a.employeeId || "")}</span></td>
      <td>${escapeHtml((a.clockInTime || "--:--").slice(0, 5))} / ${escapeHtml((a.clockOutTime || "--:--").slice(0, 5))}</td>
      <td>${statusPillHtml(a.status)}</td>
    </tr>
  `).join("");
}

function showAttendanceDetail(attId) {
  const rec = state.attendances.find((a) => a.id === attId);
  if (!rec) return;
  $("att-detail-empty").classList.add("hidden");
  $("att-detail-body").classList.remove("hidden");

  if (rec.selfieUrl) {
    $("att-detail-photo").src = rec.selfieUrl;
    $("att-detail-photo").classList.remove("hidden");
    $("att-detail-nophoto").classList.add("hidden");
  } else {
    $("att-detail-photo").classList.add("hidden");
    $("att-detail-nophoto").classList.remove("hidden");
  }

  $("att-detail-name").textContent = `${rec.employeeName || "Karyawan"} (${rec.employeeId || "-"})`;
  $("att-detail-badge").innerHTML = statusPillHtml(rec.status);
  $("att-detail-date").textContent = rec.dateKey || "-";
  $("att-detail-in").textContent = rec.clockInTime || "-";
  $("att-detail-out").textContent = rec.clockOutTime || "--:--";
  $("att-detail-address").textContent = rec.address || "-";
  $("att-detail-coords").textContent = `${Number(rec.latitude || 0).toFixed(5)}, ${Number(rec.longitude || 0).toFixed(5)}`;
  $("att-detail-maps").href = `https://www.google.com/maps?q=${rec.latitude || 0},${rec.longitude || 0}`;
}

function renderPayrollAndSettings() {
  const typeFilter = $("pay-type-filter").value;
  const reqs = getUnifiedRequests().filter((r) => typeFilter === "ALL" || r.type === typeFilter);
  const listEl = $("payroll-requests-list");

  if (reqs.length === 0) {
    listEl.innerHTML = `<div class="empty-box">Belum ada pengajuan Cuti, Lembur, Reimburse, atau Kasbon.</div>`;
  } else {
    listEl.innerHTML = reqs.map((item) => `
      <div class="row-card">
        <div class="row-card-top">
          <strong>${escapeHtml(item.name)} · <span class="chip-badge">${escapeHtml(item.type)}</span></strong>
          ${statusPillHtml(item.status)}
        </div>
        <div><strong>${escapeHtml(item.title)}</strong></div>
        <div class="muted-text">${escapeHtml(item.detail)}</div>
        <div class="row-actions">
          ${item.photoUrl ? `<a class="btn btn-sm btn-secondary" href="${escapeHtml(item.photoUrl)}" target="_blank" rel="noopener">Lihat Struk</a>` : ""}
          ${["Menunggu", "Diproses"].includes(item.status) ? `
            <button class="btn btn-sm btn-success" data-approve="${item.collection}|${item.id}|${item.type}" type="button">Setujui / Cairkan</button>
            <button class="btn btn-sm btn-outline-danger" data-reject="${item.collection}|${item.id}" type="button">Tolak</button>
          ` : ""}
        </div>
      </div>
    `).join("");
  }

  $("cfg-name").value = state.company.name || "PT. Renzien Interactive";
  $("cfg-address").value = state.company.officeAddress || "";
  $("cfg-lat").value = state.company.officeLat ?? -6.1856;
  $("cfg-lng").value = state.company.officeLng ?? 106.8172;
  $("cfg-radius").value = state.company.maxRadiusMeters ?? 50;
  $("cfg-shift").value = state.company.shiftLabel || "Shift Reguler · 08:00 - 17:00";
}

async function handleApprove(col, docId, type) {
  const nextStatus = type === "Reimburse" ? "Cair" : "Disetujui";
  await updateDoc(doc(state.db, col, docId), { status: nextStatus, rejectReason: "" });
  showToast(`Pengajuan berhasil diubah menjadi ${nextStatus}.`);
  await loadAllData();
}

function bindEvents() {
  // Auth Tabs
  $("tab-login").addEventListener("click", () => {
    $("tab-login").classList.add("active");
    $("tab-register").classList.remove("active");
    $("login-form").classList.remove("hidden");
    $("register-hr-form").classList.add("hidden");
    showAuthAlert("");
  });
  $("tab-register").addEventListener("click", () => {
    $("tab-register").classList.add("active");
    $("tab-login").classList.remove("active");
    $("register-hr-form").classList.remove("hidden");
    $("login-form").classList.add("hidden");
    showAuthAlert("");
  });

  // Login HR
  $("login-form").addEventListener("submit", async (ev) => {
    ev.preventDefault();
    showAuthAlert("");
    try {
      await signInWithEmailAndPassword(state.primaryAuth, $("login-email").value.trim(), $("login-password").value);
    } catch (err) {
      showAuthAlert("Gagal masuk: " + err.message);
    }
  });

  // Register First HR Admin
  $("register-hr-form").addEventListener("submit", async (ev) => {
    ev.preventDefault();
    showAuthAlert("");
    const fullName = $("reg-name").value.trim();
    const email = $("reg-email").value.trim();
    const companyName = $("reg-company").value.trim() || "PT. Renzien Interactive";
    const companyCode = ($("reg-code").value.trim() || "RNZ-2026").toUpperCase();
    const password = $("reg-password").value;
    const submitBtn = ev.submitter || $("register-hr-form").querySelector('button[type="submit"]');
    const originalText = submitBtn ? submitBtn.textContent : "";

    if (submitBtn) {
      submitBtn.disabled = true;
      submitBtn.textContent = "Membuat akun HR Admin...";
    }
    state.isRegisteringAdmin = true;

    try {
      let cred;
      let createdFreshUser = true;
      try {
        cred = await createUserWithEmailAndPassword(state.primaryAuth, email, password);
      } catch (err) {
        if (err?.code === "auth/email-already-in-use") {
          createdFreshUser = false;
          try {
            cred = await signInWithEmailAndPassword(state.primaryAuth, email, password);
          } catch {
            throw new Error(
              "Email ini sudah terdaftar di Firebase Auth dengan sandi berbeda. Gunakan sandi yang sama, login lewat tab Masuk HR Admin, atau hapus akun di Firebase Console → Authentication → Users."
            );
          }
        } else {
          throw err;
        }
      }

      const ownSnap = await getDoc(doc(state.db, "employees", cred.user.uid));
      if (ownSnap.exists() && ownSnap.data()?.role === "HR_ADMIN") {
        state.isRegisteringAdmin = false;
        await enterAdminPortal(cred.user, ownSnap.data());
        showToast("Akun HR Admin sudah aktif — berhasil masuk!");
        return;
      }

      const existingAdmins = await getDocs(
        query(collection(state.db, "employees"), where("role", "==", "HR_ADMIN"), limit(1))
      );
      if (!existingAdmins.empty) {
        if (createdFreshUser) {
          await cred.user.delete();
        }
        await signOut(state.primaryAuth);
        showAuthAlert("Akun HR Admin sudah terdaftar sebelumnya. Silakan login lewat tab Masuk HR Admin.");
        return;
      }

      const adminProfile = {
        uid: cred.user.uid,
        employeeId: "HR-001",
        fullName,
        email,
        jobTitle: "HR & People Operations Lead",
        department: "People Ops",
        companyCode,
        companyName,
        role: "HR_ADMIN",
        nikKtp: "3171 •••• •••• 0001",
        npwp: "3171 0000 0000 0001",
        ptkpStatus: "TK/0",
        bankAccount: "Bank BCA · **** 0001",
        bpjsKesehatan: "0002 1849 0000 1",
        bpjsKetenagakerjaan: "2104 8819 001",
        annualLeaveBalance: 12,
        annualLeaveQuota: 12,
        sickLeaveBalance: 5,
        kpiScore: 95,
        yearsOfService: "1 Thn",
        payrollPinHash: "123456"
      };

      await setDoc(doc(state.db, "employees", cred.user.uid), adminProfile);
      await setDoc(
        doc(state.db, "companies", companyCode),
        {
          code: companyCode,
          name: companyName,
          officeAddress: state.company.officeAddress,
          officeLat: state.company.officeLat,
          officeLng: state.company.officeLng,
          maxRadiusMeters: state.company.maxRadiusMeters,
          shiftLabel: state.company.shiftLabel
        },
        { merge: true }
      );

      state.isRegisteringAdmin = false;
      await enterAdminPortal(cred.user, adminProfile);
      showToast("Akun HR Admin pertama berhasil dibuat!");
    } catch (err) {
      showAuthAlert("Gagal membuat akun HR Admin: " + err.message);
    } finally {
      state.isRegisteringAdmin = false;
      if (submitBtn) {
        submitBtn.disabled = false;
        submitBtn.textContent = originalText;
      }
    }
  });

  // Sidebar Navigation
  document.querySelectorAll(".nav-item").forEach((btn) => {
    btn.addEventListener("click", () => switchPage(btn.dataset.page));
  });
  $("btn-go-create-emp").addEventListener("click", () => switchPage("create-employee"));
  $("btn-refresh-all").addEventListener("click", loadAllData);
  $("btn-logout").addEventListener("click", () => signOut(state.primaryAuth));

  // Search & Filters
  $("emp-search").addEventListener("input", renderEmployees);
  $("emp-dept-filter").addEventListener("change", renderEmployees);
  $("att-date-filter").addEventListener("change", renderAttendance);
  $("att-status-filter").addEventListener("change", renderAttendance);
  $("btn-clear-att-filter").addEventListener("click", () => {
    $("att-date-filter").value = "";
    $("att-status-filter").value = "ALL";
    renderAttendance();
  });
  $("pay-type-filter").addEventListener("change", renderPayrollAndSettings);

  // Random password
  $("btn-gen-pass").addEventListener("click", () => {
    const rnd = "Clk@" + Math.random().toString(36).slice(2, 8).toUpperCase();
    $("new-password").value = rnd;
  });

  // Create Employee (W04) using secondary Auth
  $("create-employee-form").addEventListener("submit", async (ev) => {
    ev.preventDefault();
    const fullName = $("new-fullname").value.trim();
    const employeeId = $("new-emp-id").value.trim();
    const email = $("new-email").value.trim();
    const password = $("new-password").value;
    const jobTitle = $("new-job").value.trim();
    const department = $("new-dept").value.trim();
    const role = $("new-role").value;
    const ptkpStatus = $("new-ptkp").value;
    const nikKtp = $("new-nik").value.trim() || "3171 •••• •••• 0004";
    const npwp = $("new-npwp").value.trim() || "3171 0000 0000 0004";
    const bankAccount = $("new-bank").value.trim() || "Bank BCA · **** 0000";
    const payrollPinHash = $("new-pin").value.trim() || "123456";
    const bpjsKesehatan = $("new-bpjs-kes").value.trim() || "0002 1849 5510 2";
    const bpjsKetenagakerjaan = $("new-bpjs-tk").value.trim() || "2104 8819 302";
    const annualLeaveQuota = Number($("new-leave-quota").value || 12);

    try {
      const btn = $("btn-create-emp");
      btn.disabled = true;
      btn.textContent = "Membuat akun di Firebase...";

      const secCred = await createUserWithEmailAndPassword(state.secondaryAuth, email, password);
      const newUid = secCred.user.uid;
      await signOut(state.secondaryAuth);

      await setDoc(doc(state.db, "employees", newUid), {
        uid: newUid,
        employeeId,
        fullName,
        email,
        jobTitle,
        department,
        companyCode: state.company.code,
        companyName: state.company.name,
        role,
        nikKtp,
        npwp,
        ptkpStatus,
        bankAccount,
        bpjsKesehatan,
        bpjsKetenagakerjaan,
        annualLeaveBalance: annualLeaveQuota,
        annualLeaveQuota,
        sickLeaveBalance: 5,
        kpiScore: 90,
        yearsOfService: "Baru",
        payrollPinHash
      });

      state.lastCreatedCred = { fullName, role, email, password, companyCode: state.company.code, payrollPinHash };
      $("created-cred-empty").classList.add("hidden");
      $("created-cred-card").classList.remove("hidden");
      $("cred-name").textContent = fullName;
      $("cred-role").textContent = `${jobTitle} · ${department} (${role})`;
      $("cred-email").textContent = email;
      $("cred-pass").textContent = password;
      $("cred-company").textContent = state.company.code;
      $("cred-pin").textContent = payrollPinHash;

      $("create-employee-form").reset();
      $("new-pin").value = "123456";
      $("new-leave-quota").value = "12";
      showToast(`Akun ${fullName} berhasil dibuat dan siap dipakai login di HP!`);
      await loadAllData();
    } catch (err) {
      showToast("Gagal membuat akun karyawan: " + err.message);
    } finally {
      $("btn-create-emp").disabled = false;
      $("btn-create-emp").textContent = "Buat Akun & Simpan ke Firebase";
    }
  });

  $("btn-copy-cred").addEventListener("click", async () => {
    const c = state.lastCreatedCred;
    if (!c) return;
    const text = `Akun ClockBase (${c.companyCode})\nNama: ${c.fullName}\nEmail: ${c.email}\nPassword: ${c.password}\nPIN Slip Gaji: ${c.payrollPinHash}`;
    await navigator.clipboard.writeText(text);
    showToast("Kredensial login karyawan disalin!");
  });

  // Delegated click handlers (Inbox, Employees, Attendance)
  document.body.addEventListener("click", async (ev) => {
    const appBtn = ev.target.closest("[data-approve]");
    if (appBtn) {
      const [col, id, type] = appBtn.dataset.approve.split("|");
      await handleApprove(col, id, type);
      return;
    }

    const rejBtn = ev.target.closest("[data-reject]");
    if (rejBtn) {
      const [col, id] = rejBtn.dataset.reject.split("|");
      state.pendingReject = { col, id };
      $("reject-reason-input").value = "";
      $("reject-modal").classList.remove("hidden");
      return;
    }

    const editBtn = ev.target.closest("[data-edit-emp]");
    if (editBtn) {
      const emp = state.employees.find((x) => x.uid === editBtn.dataset.editEmp);
      if (!emp) return;
      $("edit-uid").value = emp.uid;
      $("edit-fullname").value = emp.fullName || "";
      $("edit-job").value = emp.jobTitle || "";
      $("edit-dept").value = emp.department || "";
      $("edit-role").value = emp.role || "EMPLOYEE";
      $("edit-ptkp").value = emp.ptkpStatus || "TK/0";
      $("edit-leave").value = Number(emp.annualLeaveBalance ?? 12);
      $("edit-pin").value = emp.payrollPinHash || "123456";
      $("edit-emp-modal").classList.remove("hidden");
      return;
    }

    const delBtn = ev.target.closest("[data-del-emp]");
    if (delBtn) {
      const uid = delBtn.dataset.delEmp;
      if (uid === state.currentAdmin?.uid) {
        showToast("Tidak bisa menghapus akun HR Admin yang sedang aktif.");
        return;
      }
      if (!confirm("Hapus profil karyawan ini dari Firestore?")) return;
      await deleteDoc(doc(state.db, "employees", uid));
      showToast("Profil karyawan dihapus dari Firestore.");
      await loadAllData();
      return;
    }

    const attRow = ev.target.closest("[data-att-id]");
    if (attRow) {
      showAttendanceDetail(attRow.dataset.attId);
    }
  });

  // Modals
  $("close-edit-emp").addEventListener("click", () => $("edit-emp-modal").classList.add("hidden"));
  $("edit-emp-form").addEventListener("submit", async (ev) => {
    ev.preventDefault();
    const uid = $("edit-uid").value;
    await updateDoc(doc(state.db, "employees", uid), {
      fullName: $("edit-fullname").value.trim(),
      jobTitle: $("edit-job").value.trim(),
      department: $("edit-dept").value.trim(),
      role: $("edit-role").value,
      ptkpStatus: $("edit-ptkp").value,
      annualLeaveBalance: Number($("edit-leave").value || 0),
      payrollPinHash: $("edit-pin").value.trim() || "123456"
    });
    $("edit-emp-modal").classList.add("hidden");
    showToast("Data karyawan diperbarui.");
    await loadAllData();
  });

  $("close-reject-modal").addEventListener("click", () => $("reject-modal").classList.add("hidden"));
  $("reject-form").addEventListener("submit", async (ev) => {
    ev.preventDefault();
    if (!state.pendingReject) return;
    const { col, id } = state.pendingReject;
    await updateDoc(doc(state.db, col, id), {
      status: "Ditolak",
      rejectReason: $("reject-reason-input").value.trim()
    });
    $("reject-modal").classList.add("hidden");
    state.pendingReject = null;
    showToast("Pengajuan telah ditolak.");
    await loadAllData();
  });

  // Publish Announcement (W06)
  $("announcement-form").addEventListener("submit", async (ev) => {
    ev.preventDefault();
    const summary = $("ann-content").value.trim().slice(0, 110);
    await addDoc(collection(state.db, "announcements"), {
      category: $("ann-category").value,
      title: $("ann-title").value.trim(),
      summary,
      content: $("ann-content").value.trim(),
      eventDate: $("ann-date").value.trim(),
      eventLocation: $("ann-location").value.trim(),
      isPinned: $("ann-pinned").checked,
      createdAt: serverTimestamp()
    });
    $("announcement-form").reset();
    showToast("Pengumuman diterbitkan & langsung tampil di aplikasi Android!");
  });

  // Save Company Geofence (W06)
  $("company-form").addEventListener("submit", async (ev) => {
    ev.preventDefault();
    const payload = {
      code: state.company.code,
      name: $("cfg-name").value.trim(),
      officeAddress: $("cfg-address").value.trim(),
      officeLat: Number($("cfg-lat").value),
      officeLng: Number($("cfg-lng").value),
      maxRadiusMeters: Number($("cfg-radius").value),
      shiftLabel: $("cfg-shift").value.trim()
    };
    await setDoc(doc(state.db, "companies", state.company.code), payload, { merge: true });
    state.company = payload;
    renderAll();
    showToast("Pengaturan lokasi geofence kantor disimpan.");
  });

  // Export CSV Payroll & Attendance
  $("btn-export-csv").addEventListener("click", () => {
    const rows = [
      ["ID Karyawan", "Nama", "Departemen", "Hadir Tercatat", "Total Lembur (Rp)", "Total Reimburse Cair (Rp)", "Kasbon Aktif (Rp)"],
      ...state.employees.map((e) => {
        const hadirs = state.attendances.filter((a) => a.employeeUid === e.uid).length;
        const ot = state.overtimes.filter((o) => o.employeeUid === e.uid && o.status === "Disetujui").reduce((s, x) => s + Number(x.estimatedPay || 0), 0);
        const reimb = state.reimburses.filter((r) => r.employeeUid === e.uid && r.status === "Cair").reduce((s, x) => s + Number(x.amount || 0), 0);
        const kasbon = state.kasbons.filter((k) => k.employeeUid === e.uid && k.status !== "Ditolak").reduce((s, x) => s + Number(x.amount || 0), 0);
        return [e.employeeId, e.fullName, e.department, hadirs, ot, reimb, kasbon];
      })
    ];
    const csv = rows.map((r) => r.map((v) => `"${String(v || "").replace(/"/g, '""')}"`).join(",")).join("\n");
    const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
    const a = document.createElement("a");
    a.href = URL.createObjectURL(blob);
    a.download = `clockbase-payroll-${todayWibKey()}.csv`;
    a.click();
    showToast("File CSV rekap payroll berhasil diunduh.");
  });

  // Reset Transaction Collections in Firestore
  $("btn-reset-firestore").addEventListener("click", async () => {
    if (!confirm("Yakin hapus SEMUA data transaksi tes di Firestore (absensi, cuti, lembur, reimburse, kasbon, tugas, spaces, pengumuman)?")) {
      return;
    }
    const cols = ["attendances", "leave_requests", "overtimes", "reimbursements", "loans_kasbon", "tasks", "spaces_bookings", "announcements"];
    let totalDeleted = 0;
    for (const c of cols) {
      const snap = await getDocs(collection(state.db, c));
      for (const d of snap.docs) {
        await deleteDoc(doc(state.db, c, d.id));
        totalDeleted++;
      }
    }
    showToast(`Berhasil membersihkan ${totalDeleted} dokumen transaksi tes di Firestore.`);
    await loadAllData();
  });
}

bindEvents();
initFirebase();
