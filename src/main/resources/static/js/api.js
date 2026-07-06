// =============================================
// CampusSync - API Utility
// =============================================

// Relative path — works locally AND once hosted, since the frontend
// is served by the same Spring Boot app as the backend API.
const API_BASE = '/api';

const Auth = {
  getToken: () => localStorage.getItem('cs_token'),
  getUser: () => JSON.parse(localStorage.getItem('cs_user') || 'null'),
  getRole: () => localStorage.getItem('cs_role'),

  setSession: (data) => {
    localStorage.setItem('cs_token', data.token);
    localStorage.setItem('cs_role', data.role);
    localStorage.setItem('cs_user', JSON.stringify({
      id: data.id, name: data.name, email: data.email,
      role: data.role, isApproved: data.isApproved,
      profilePhoto: data.profilePhoto
    }));
  },

  clearSession: () => {
    ['cs_token','cs_role','cs_user'].forEach(k => localStorage.removeItem(k));
  },

  isLoggedIn: () => !!localStorage.getItem('cs_token'),

  requireAuth: () => {
    if (!Auth.isLoggedIn()) {
      window.location.href = '/index.html';
      return false;
    }
    return true;
  },

  requireRole: (roles) => {
    if (!Auth.requireAuth()) return false;
    const role = Auth.getRole();
    if (!roles.includes(role)) {
      window.location.href = getDashboardUrl(role);
      return false;
    }
    return true;
  }
};

function getDashboardUrl(role) {
  const map = {
    SUPER_ADMIN: '/api/pages/admin/dashboard.html',
    SCHOOL_DEAN: '/api/pages/dean/dashboard.html',
    HOD: '/api/pages/hod/dashboard.html',
    CLASS_INCHARGE: '/api/pages/classincharge/dashboard.html',
    FACULTY: '/api/pages/faculty/dashboard.html',
    STUDENT: '/api/pages/student/dashboard.html'
};

return map[role] || '/api/index.html';
}
async function api(method, endpoint, data = null, isFormData = false) {
  const headers = {};
  const token = Auth.getToken();
  if (token) headers['Authorization'] = `Bearer ${token}`;
  if (!isFormData) headers['Content-Type'] = 'application/json';

  const config = {
    method,
    headers,
    body: isFormData ? data : (data ? JSON.stringify(data) : undefined)
  };

  try {
    const res = await fetch(`${API_BASE}${endpoint}`, config);
    const json = await res.json();

    if (res.status === 401) {
      Auth.clearSession();
      window.location.href = '/index.html';
      return null;
    }

    if (!res.ok) {
      showToast(json.message || 'An error occurred', 'error');
      return null;
    }
    return json;
  } catch (err) {
    showToast('Network error. Is the server running?', 'error');
    return null;
  }
}

const GET = (url) => api('GET', url);
const POST = (url, data) => api('POST', url, data);
const PUT = (url, data) => api('PUT', url, data);
const PATCH = (url, data) => api('PATCH', url, data);
const DELETE = (url) => api('DELETE', url);
const UPLOAD = (url, formData) => api('POST', url, formData, true);

// ---- Toast Notifications ----
function showToast(message, type = 'info', duration = 4000) {
  let container = document.getElementById('toast-container');
  if (!container) {
    container = document.createElement('div');
    container.id = 'toast-container';
    document.body.appendChild(container);
  }

  const icons = { success: '✅', error: '❌', warning: '⚠️', info: 'ℹ️' };
  const toast = document.createElement('div');
  toast.className = `toast ${type}`;
  toast.innerHTML = `
    <span>${icons[type] || 'ℹ️'}</span>
    <span class="toast-msg">${message}</span>
    <span class="toast-close" onclick="this.parentElement.remove()">✕</span>
  `;
  container.appendChild(toast);
  setTimeout(() => toast.remove(), duration);
}

// ---- Avatar initials ----
function getInitials(name) {
  return (name || 'U').split(' ').map(w => w[0]).join('').toUpperCase().slice(0, 2);
}

// ---- Time ago ----
function timeAgo(dateStr) {
  const date = new Date(dateStr);
  const now = new Date();
  const diff = Math.floor((now - date) / 1000);
  if (diff < 60) return 'just now';
  if (diff < 3600) return `${Math.floor(diff/60)}m ago`;
  if (diff < 86400) return `${Math.floor(diff/3600)}h ago`;
  return `${Math.floor(diff/86400)}d ago`;
}

// ---- Format date ----
function formatDate(dateStr) {
  if (!dateStr) return '-';
  return new Date(dateStr).toLocaleDateString('en-IN', {day:'2-digit',month:'short',year:'numeric'});
}

function formatDateTime(dateStr) {
  if (!dateStr) return '-';
  return new Date(dateStr).toLocaleString('en-IN', {day:'2-digit',month:'short',year:'numeric',hour:'2-digit',minute:'2-digit'});
}

// ---- Progress color ----
function progressColor(pct) {
  if (pct >= 80) return 'var(--success)';
  if (pct >= 50) return 'var(--info)';
  if (pct >= 25) return 'var(--warning)';
  return 'var(--danger)';
}

// ---- Status badge ----
function statusBadge(status) {
  const map = {
    DRAFT: 'badge-muted',
    SUBMITTED: 'badge-info',
    UNDER_REVIEW: 'badge-warning',
    APPROVED: 'badge-success',
    REJECTED: 'badge-danger',
    REVISION_REQUESTED: 'badge-warning',
    COMPLETED: 'badge-primary',
  };
  return `<span class="badge ${map[status] || 'badge-muted'}">${status?.replace(/_/g,' ')}</span>`;
}

// ---- Role badge ----
function roleBadge(role) {
  const map = {
    SUPER_ADMIN: 'badge-danger',
    SCHOOL_DEAN: 'badge-primary',
    HOD: 'badge-warning',
    CLASS_INCHARGE: 'badge-info',
    FACULTY: 'badge-secondary',
    STUDENT: 'badge-muted'
  };
  return `<span class="badge ${map[role] || 'badge-muted'}">${role?.replace(/_/g,' ')}</span>`;
}

// ---- Render sidebar user ----
function renderSidebarUser() {
  const user = Auth.getUser();
  if (!user) return;
  const el = document.getElementById('sidebar-user');
  if (!el) return;
  const photo = user.profilePhoto
    ? `<img src="${API_BASE}/uploads/${user.profilePhoto}" alt="photo">`
    : getInitials(user.name);
  el.innerHTML = `
    <div class="user-avatar">${photo}</div>
    <div>
      <div class="user-name">${user.name}</div>
      <div class="user-role">${user.role?.replace(/_/g,' ')}</div>
    </div>
  `;
}

// ---- Load notification count ----
async function loadNotifCount() {
  const res = await GET('/notifications/unread-count');
  if (res?.data) {
    const count = res.data.count;
    document.querySelectorAll('.notif-badge').forEach(el => {
      el.textContent = count > 0 ? count : '';
      el.style.display = count > 0 ? 'flex' : 'none';
    });
  }
}

// ---- Load notifications dropdown ----
async function loadNotifications() {
  const res = await GET('/notifications');
  if (!res?.data) return;
  const list = document.getElementById('notif-list');
  if (!list) return;

  const iconMap = {
    DEADLINE_ALERT: '⏰', PROJECT_APPROVED: '✅', PROJECT_REJECTED: '❌',
    MEETING_SCHEDULED: '📅', TEAM_INVITATION: '👥', ACCOUNT_APPROVED: '🎉',
    REVIEW_REQUESTED: '🔍', REMARK_ADDED: '💬', FILE_UPLOADED: '📎', GENERAL: 'ℹ️'
  };
  const colorMap = {
    DEADLINE_ALERT: '#f97316', PROJECT_APPROVED: '#22c55e', PROJECT_REJECTED: '#ef4444',
    MEETING_SCHEDULED: '#6366f1', TEAM_INVITATION: '#14b8a6', ACCOUNT_APPROVED: '#22c55e',
    REVIEW_REQUESTED: '#f59e0b', REMARK_ADDED: '#3b82f6', FILE_UPLOADED: '#8b5cf6'
  };

  if (!res.data.length) {
    list.innerHTML = '<div style="padding:2rem;text-align:center;color:var(--text-muted)">No notifications</div>';
    return;
  }

  list.innerHTML = res.data.slice(0, 15).map(n => `
    <div class="notif-item ${!n.isRead ? 'unread' : ''}" onclick="markNotifRead(${n.id})">
      <div class="notif-icon" style="background:${colorMap[n.type] || '#6366f1'}22;color:${colorMap[n.type] || '#6366f1'}">
        ${iconMap[n.type] || 'ℹ️'}
      </div>
      <div>
        <div class="notif-title">${n.title}</div>
        <div class="notif-msg">${n.message}</div>
        <div class="notif-time">${timeAgo(n.createdAt)}</div>
      </div>
    </div>
  `).join('');
}

async function markNotifRead(id) {
  await PATCH(`/notifications/${id}/read`);
  loadNotifCount();
}

async function markAllNotifsRead() {
  await PATCH('/notifications/read-all');
  loadNotifCount();
  loadNotifications();
  showToast('All notifications marked as read', 'success');
}

// Toggle notif dropdown
document.addEventListener('click', (e) => {
  const btn = e.target.closest('#notif-btn');
  const dropdown = document.getElementById('notif-dropdown');
  if (!dropdown) return;
  if (btn) {
    dropdown.classList.toggle('show');
    if (dropdown.classList.contains('show')) loadNotifications();
  } else if (!e.target.closest('#notif-dropdown')) {
    dropdown.classList.remove('show');
  }
});

// ---- Logout ---
function logout() {
  Auth.clearSession();
  showToast('Logged out successfully', 'success');
  setTimeout(() => window.location.href = '/api/index.html', 500);
}

// ---- Sidebar toggle (mobile) ----
function toggleSidebar() {
  document.querySelector('.sidebar')?.classList.toggle('open');
}

// ---- Init on page load ----
document.addEventListener('DOMContentLoaded', () => {
  renderSidebarUser();
  if (Auth.isLoggedIn()) loadNotifCount();
});