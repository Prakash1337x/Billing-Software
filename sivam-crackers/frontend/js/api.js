// ============================================================
// API Client — all backend calls go through here
// ============================================================
const BASE_URL = 'http://localhost:8080/api';

async function apiFetch(path, options = {}) {
  try {
    const res = await fetch(BASE_URL + path, {
      headers: { 'Content-Type': 'application/json', ...options.headers },
      ...options,
    });
    if (!res.ok) {
      const err = await res.text();
      throw new Error(err || `HTTP ${res.status}`);
    }
    if (res.status === 204) return null;
    return res.json();
  } catch (e) {
    console.error('API Error:', e);
    throw e;
  }
}

// ---- Customers ----
const API = {
  // Customers
  getCustomers:   ()        => apiFetch('/customers'),
  getCustomer:    id        => apiFetch(`/customers/${id}`),
  searchCustomers:q         => apiFetch(`/customers/search?name=${encodeURIComponent(q)}`),
  createCustomer: data      => apiFetch('/customers', { method:'POST', body:JSON.stringify(data) }),
  updateCustomer: (id,data) => apiFetch(`/customers/${id}`, { method:'PUT', body:JSON.stringify(data) }),
  deleteCustomer: id        => apiFetch(`/customers/${id}`, { method:'DELETE' }),

  // Products
  getProducts:    ()        => apiFetch('/products'),
  getProduct:     id        => apiFetch(`/products/${id}`),
  getLowStock:    ()        => apiFetch('/products/low-stock'),
  createProduct:  data      => apiFetch('/products', { method:'POST', body:JSON.stringify(data) }),
  updateProduct:  (id,data) => apiFetch(`/products/${id}`, { method:'PUT', body:JSON.stringify(data) }),
  deleteProduct:  id        => apiFetch(`/products/${id}`, { method:'DELETE' }),

  // Invoices
  getInvoices:    (status)  => apiFetch('/invoices' + (status ? `?status=${status}` : '')),
  getInvoice:     id        => apiFetch(`/invoices/${id}`),
  createInvoice:  data      => apiFetch('/invoices', { method:'POST', body:JSON.stringify(data) }),
  updateStatus:   (id,s)    => apiFetch(`/invoices/${id}/status?status=${s}`, { method:'PATCH' }),
  deleteInvoice:  id        => apiFetch(`/invoices/${id}`, { method:'DELETE' }),
  getDashboard:   ()        => apiFetch('/invoices/dashboard'),

  // Admin
  getProfile:     ()        => apiFetch('/admin/profile'),
  updateProfile:  data      => apiFetch('/admin/profile', { method:'PUT', body:JSON.stringify(data) }),
};
