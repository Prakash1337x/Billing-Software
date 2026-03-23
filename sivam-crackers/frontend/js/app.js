// ============================================================
// Shared utilities: sidebar rendering, nav highlighting, helpers
// ============================================================

const NAV = [
  { group: 'MAIN', items: [
    { label: 'Dashboard',    href: '/index.html',              icon: '⊞' },
    { label: 'New Invoice',  href: '/pages/new-invoice.html',  icon: '🧾' },
    { label: 'Invoice List', href: '/pages/invoice-list.html', icon: '≡'  },
  ]},
  { group: 'MANAGE', items: [
    { label: 'Customers',      href: '/pages/customers.html',      icon: '👤' },
    { label: 'Inventory',      href: '/pages/inventory.html',      icon: '📦' },
    { label: 'WhatsApp Blast', href: '/pages/whatsapp-blast.html', icon: '💬' },
  ]},
  { group: 'SETTINGS', items: [
    { label: 'Admin Panel', href: '/pages/admin.html', icon: '⚙' },
  ]},
];

function renderSidebar(activePage) {
  const profile = JSON.parse(localStorage.getItem('bizProfile') || '{}');
  const bizName  = profile.businessName || 'Sivam Crackers';
  const tagline  = profile.tagline      || 'Sivakasi, TN';
  const color    = profile.brandColor   || '#E8472A';
  const icon     = profile.logoIcon     || '✦';

  // Update CSS variable
  document.documentElement.style.setProperty('--brand', color);
  document.documentElement.style.setProperty('--brand-dark', shadeColor(color, -20));

  const sidebar = document.getElementById('sidebar');
  if (!sidebar) return;

  let html = `
    <div class="sidebar-logo">
      <div class="logo-icon" style="background:${color}">${icon}</div>
      <div class="logo-text">
        <strong>${bizName}</strong>
        <span>${tagline}</span>
      </div>
    </div>
    <nav class="sidebar-nav">`;

  NAV.forEach(g => {
    html += `<div class="nav-group-label">${g.group}</div>`;
    g.items.forEach(item => {
      const isActive = location.pathname.endsWith(item.href.replace('/', '')) ||
                       (item.href === '/index.html' && (location.pathname === '/' || location.pathname.endsWith('index.html')));
      html += `<a href="${item.href}" class="nav-item${isActive ? ' active' : ''}">
        <span>${item.icon}</span><span>${item.label}</span>
      </a>`;
    });
  });
  html += `</nav>`;
  sidebar.innerHTML = html;
}

function shadeColor(color, percent) {
  const num = parseInt(color.replace('#',''), 16);
  const amt = Math.round(2.55 * percent);
  const R = Math.min(255, Math.max(0, (num >> 16) + amt));
  const G = Math.min(255, Math.max(0, (num >> 8 & 0x00FF) + amt));
  const B = Math.min(255, Math.max(0, (num & 0x0000FF) + amt));
  return '#' + (0x1000000 + R*0x10000 + G*0x100 + B).toString(16).slice(1);
}

function fmt(n) {
  return '₹' + Number(n || 0).toLocaleString('en-IN', { minimumFractionDigits: 0, maximumFractionDigits: 0 });
}

function fmtFull(n) {
  return '₹' + Number(n || 0).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function statusBadge(s) {
  const map = { PAID:'badge-paid', PENDING:'badge-pending', OVERDUE:'badge-overdue' };
  return `<span class="badge ${map[s]||'badge-pending'}">${s}</span>`;
}

function gstBadge(t) {
  return t === 'INTERSTATE'
    ? `<span class="badge badge-inter">Inter</span>`
    : `<span class="badge badge-intra">Intra</span>`;
}

function showToast(msg, type='success') {
  const el = document.getElementById('toast');
  if (!el) return;
  el.textContent = msg;
  el.className = `alert alert-${type}`;
  el.style.display = 'block';
  setTimeout(() => { el.style.display = 'none'; }, 3000);
}

function openModal(id) {
  document.getElementById(id).classList.add('open');
}
function closeModal(id) {
  document.getElementById(id).classList.remove('open');
}

// Load profile from API on start
async function loadProfile() {
  try {
    const p = await API.getProfile();
    localStorage.setItem('bizProfile', JSON.stringify(p));
  } catch(e) { /* use cached */ }
}
