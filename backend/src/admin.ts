export const ADMIN_HTML = `<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>RUBINA KITCHEN — Admin Dashboard</title>
  <script src="https://cdn.tailwindcss.com"></script>
  <link href="https://fonts.googleapis.com/css2?family=Instrument+Serif&family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@500;600&display=swap" rel="stylesheet">
  <style>
    body { font-family: 'Inter', sans-serif; background: #FFFFFF; color: #0A0A0A; }
    .serif { font-family: 'Instrument Serif', serif; }
    .mono { font-family: 'JetBrains Mono', monospace; font-variant-numeric: tabular-nums; }
  </style>
</head>
<body class="min-h-screen">
  <div id="loginView" class="min-h-screen flex items-center justify-center p-4 bg-[#F7F7F5]">
    <div class="w-full max-w-md bg-white rounded-2xl p-6 border border-[#E4E4E7]">
      <div class="mb-4">
        <span class="text-xs font-semibold text-[#6F6F78] uppercase tracking-wider">RUBINA KITCHEN</span>
        <h1 class="serif text-3xl mt-1">Admin Web Dashboard</h1>
        <p class="text-sm text-[#6F6F78]">Sign in with your kitchen account to manage orders, menu &amp; settings.</p>
      </div>
      <form id="loginForm" class="space-y-3">
        <div>
          <label class="block text-xs font-semibold mb-1">Phone</label>
          <input id="loginPhone" type="tel" placeholder="+91 98765 43210" class="w-full rounded-xl border border-[#E4E4E7] bg-[#F7F7F5] px-3 py-2.5 text-sm focus:bg-white focus:border-[#0A0A0A] focus:outline-none" required />
        </div>
        <div>
          <label class="block text-xs font-semibold mb-1">Password</label>
          <input id="loginPassword" type="password" placeholder="Enter password" class="w-full rounded-xl border border-[#E4E4E7] bg-[#F7F7F5] px-3 py-2.5 text-sm focus:bg-white focus:border-[#0A0A0A] focus:outline-none" required />
        </div>
        <p id="loginErr" class="text-xs text-[#DC2626] hidden"></p>
        <button type="submit" class="w-full bg-[#0A0A0A] text-white font-semibold py-3 rounded-full hover:opacity-90">Sign In</button>
      </form>
    </div>
  </div>

  <div id="appView" class="hidden max-w-6xl mx-auto p-4 md:p-6 space-y-6">
    <header class="flex flex-wrap items-center justify-between gap-3 bg-white rounded-2xl p-4 border border-[#E4E4E7]">
      <div>
        <div class="flex items-center gap-2">
          <h1 class="serif text-2xl text-[#0A0A0A]">Rubina Kitchen</h1>
          <span id="openBadge" class="text-xs font-semibold px-2.5 py-0.5 rounded-full bg-[#F4F4F5] text-[#0A0A0A] border border-[#E4E4E7]">Open</span>
        </div>
        <p class="text-xs text-[#6F6F78]">Ghar jaisa khana · Live Kitchen Admin</p>
      </div>
      <div class="flex items-center gap-2">
        <button onclick="switchTab('orders')" id="tabBtnOrders" class="px-4 py-2 rounded-full text-sm font-semibold bg-[#0A0A0A] text-white">Orders</button>
        <button onclick="switchTab('menu')" id="tabBtnMenu" class="px-4 py-2 rounded-full text-sm font-semibold bg-[#F4F4F5] text-[#0A0A0A]">Menu</button>
        <button onclick="switchTab('customers')" id="tabBtnCustomers" class="px-4 py-2 rounded-full text-sm font-semibold bg-[#F4F4F5] text-[#0A0A0A]">Customers</button>
        <button onclick="switchTab('settings')" id="tabBtnSettings" class="px-4 py-2 rounded-full text-sm font-semibold bg-[#F4F4F5] text-[#0A0A0A]">Settings</button>
        <button onclick="logout()" class="px-3.5 py-2 rounded-full text-sm font-semibold bg-[#FEE2E2] text-[#991B1B]">Logout</button>
      </div>
    </header>

    <!-- ORDERS -->
    <section id="tabOrders" class="space-y-4">
      <div class="flex items-center justify-between">
        <h2 class="text-lg font-semibold">Live Orders</h2>
        <button onclick="loadOrders()" class="text-sm font-semibold text-[#0A0A0A] underline">Refresh</button>
      </div>
      <div id="ordersList" class="grid md:grid-cols-2 gap-4"></div>
    </section>

    <!-- MENU -->
    <section id="tabMenu" class="hidden space-y-4">
      <div class="bg-white rounded-2xl p-5 border border-[#E4E4E7]">
        <h2 class="text-lg font-semibold mb-3">Add New Dish</h2>
        <form id="addDishForm" class="grid md:grid-cols-2 gap-3">
          <input id="dishName" placeholder="Dish name" class="rounded-xl border border-[#E4E4E7] px-3 py-2 text-sm" required />
          <input id="dishPrice" type="number" placeholder="Price (₹)" class="rounded-xl border border-[#E4E4E7] px-3 py-2 text-sm" required />
          <select id="dishCat" class="rounded-xl border border-[#E4E4E7] px-3 py-2 text-sm"></select>
          <select id="dishVeg" class="rounded-xl border border-[#E4E4E7] px-3 py-2 text-sm">
            <option value="1">Veg</option>
            <option value="0">Non-Veg</option>
          </select>
          <input id="dishDesc" placeholder="Description" class="md:col-span-2 rounded-xl border border-[#E4E4E7] px-3 py-2 text-sm" />
          <div class="md:col-span-2 flex flex-wrap items-center gap-3">
            <input id="dishFile" type="file" accept="image/*" class="text-sm" />
            <button type="submit" class="bg-[#0A0A0A] text-white font-semibold px-5 py-2.5 rounded-xl text-sm">Add Dish</button>
          </div>
        </form>
      </div>
      <div id="menuList" class="grid md:grid-cols-2 gap-4"></div>
    </section>

    <!-- CUSTOMERS -->
    <section id="tabCustomers" class="hidden space-y-4">
      <div class="flex items-center justify-between">
        <h2 class="text-lg font-semibold">Signed-Up Customers</h2>
        <button onclick="loadCustomers()" class="text-sm font-semibold text-[#0A0A0A] underline">Refresh</button>
      </div>
      <div id="customersList" class="grid md:grid-cols-2 gap-4"></div>
    </section>

    <!-- SETTINGS -->
    <section id="tabSettings" class="hidden grid md:grid-cols-2 gap-4">
      <div class="bg-white rounded-2xl p-5 border border-[#E4E4E7] space-y-3">
        <div class="flex items-center justify-between">
          <h2 class="text-lg font-semibold">Kitchen Status &amp; Rules</h2>
          <button id="toggleOpenBtn" onclick="toggleOpen()" class="px-4 py-1.5 rounded-full text-xs font-semibold bg-[#F4F4F5] text-[#0A0A0A]">Toggle Open/Closed</button>
        </div>
        <form id="settingsForm" class="space-y-3">
          <div><label class="text-xs font-semibold">Kitchen Home Address / Area</label><input id="setArea" placeholder="e.g. Andheri West, Mumbai" class="w-full rounded-xl border border-[#E4E4E7] px-3 py-2 text-sm" /></div>
          <div class="p-3 rounded-xl bg-[#F4F4F5] space-y-2">
            <div class="flex items-center justify-between">
              <span class="text-xs font-semibold text-[#0A0A0A]">Kitchen Base GPS (used for km radius)</span>
              <button type="button" onclick="useBrowserLocation()" class="text-xs font-semibold px-2.5 py-1 rounded-lg bg-[#0A0A0A] text-white">Use My Current Location</button>
            </div>
            <div class="grid grid-cols-2 gap-2">
              <div><label class="text-[11px] font-semibold">Latitude</label><input id="setLat" type="number" step="0.000001" class="w-full rounded-xl border border-[#E4E4E7] bg-white px-3 py-1.5 text-sm" /></div>
              <div><label class="text-[11px] font-semibold">Longitude</label><input id="setLng" type="number" step="0.000001" class="w-full rounded-xl border border-[#E4E4E7] bg-white px-3 py-1.5 text-sm" /></div>
            </div>
            <p class="text-[11px] text-[#6F6F78]">Browser location is approximate (WiFi/cell based) and can be a few km off. For accuracy, paste the exact coordinates from Google Maps.</p>
          </div>
          <div class="grid grid-cols-2 gap-2">
            <div><label class="text-xs font-semibold">Min Order (₹)</label><input id="setMin" type="number" class="w-full rounded-xl border border-[#E4E4E7] px-3 py-2 text-sm" /></div>
            <div><label class="text-xs font-semibold">Delivery Fee (₹)</label><input id="setFee" type="number" class="w-full rounded-xl border border-[#E4E4E7] px-3 py-2 text-sm" /></div>
          </div>
          <div class="grid grid-cols-2 gap-2">
            <div><label class="text-xs font-semibold">Free Delivery Above (₹)</label><input id="setFree" type="number" class="w-full rounded-xl border border-[#E4E4E7] px-3 py-2 text-sm" /></div>
            <div><label class="text-xs font-semibold">Delivery Radius (km)</label><input id="setRadius" type="number" step="0.5" class="w-full rounded-xl border border-[#E4E4E7] px-3 py-2 text-sm" /></div>
          </div>
          <div><label class="text-xs font-semibold">Kitchen Phone</label><input id="setPhone" class="w-full rounded-xl border border-[#E4E4E7] px-3 py-2 text-sm" /></div>
          <button type="submit" class="w-full bg-[#0A0A0A] text-white font-semibold py-2.5 rounded-xl text-sm">Save Settings</button>
        </form>
      </div>

      <div class="bg-white rounded-2xl p-5 border border-[#E4E4E7] space-y-3 h-fit">
        <h2 class="text-lg font-semibold">Reset Customer Password</h2>
        <p class="text-xs text-[#6F6F78]">Help a customer reset their password without SMS OTP.</p>
        <form id="resetPwdForm" class="space-y-3">
          <input id="resetPhone" placeholder="Customer phone (+91...)" class="w-full rounded-xl border border-[#E4E4E7] px-3 py-2 text-sm" required />
          <input id="resetPwd" placeholder="New password (min 6 chars)" class="w-full rounded-xl border border-[#E4E4E7] px-3 py-2 text-sm" required />
          <button type="submit" class="w-full border border-[#0A0A0A] text-[#0A0A0A] font-semibold py-2.5 rounded-xl text-sm">Update Password</button>
        </form>
      </div>
    </section>
  </div>

  <script>
    const API = location.origin;
    let token = localStorage.getItem('rk_admin_token') || '';
    let settings = {};

    function esc(value) {
      return String(value ?? '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
    }

    function safeImageUrl(value) {
      const s = String(value ?? '').trim();
      if (s.startsWith('https://') || s.startsWith('http://') || s.startsWith('/')) return s;
      return '';
    }

    async function api(path, opts = {}) {
      const headers = { 'Content-Type': 'application/json', ...(opts.headers || {}) };
      if (token) headers['Authorization'] = 'Bearer ' + token;
      const res = await fetch(API + path, { cache: 'no-store', ...opts, headers });
      const data = await res.json();
      if (!res.ok) throw new Error(data.error || 'Request failed');
      return data;
    }

    function showApp() {
      document.getElementById('loginView').classList.add('hidden');
      document.getElementById('appView').classList.remove('hidden');
      loadAll();
      connectWs();
    }

    if (token) showApp();

    document.getElementById('loginForm').onsubmit = async (e) => {
      e.preventDefault();
      const err = document.getElementById('loginErr');
      err.classList.add('hidden');
      try {
        const res = await api('/auth/login', {
          method: 'POST',
          body: JSON.stringify({
            phone: document.getElementById('loginPhone').value,
            password: document.getElementById('loginPassword').value,
          }),
        });
        if (res.user.role === 'customer') throw new Error('Kitchen or Driver account required');
        token = res.token;
        localStorage.setItem('rk_admin_token', token);
        showApp();
      } catch (ex) {
        err.textContent = ex.message;
        err.classList.remove('hidden');
      }
    };

    function logout() {
      localStorage.removeItem('rk_admin_token');
      location.reload();
    }

    function switchTab(name) {
      ['orders', 'menu', 'customers', 'settings'].forEach(t => {
        document.getElementById('tab' + t[0].toUpperCase() + t.slice(1)).classList.toggle('hidden', t !== name);
        const btn = document.getElementById('tabBtn' + t[0].toUpperCase() + t.slice(1));
        btn.className = t === name
          ? 'px-4 py-2 rounded-full text-sm font-semibold bg-[#0A0A0A] text-white'
          : 'px-4 py-2 rounded-full text-sm font-semibold bg-[#F4F4F5] text-[#0A0A0A]';
      });
      if (name === 'customers') loadCustomers();
    }

    async function loadAll() {
      await Promise.all([loadOrders(), loadMenu(), loadCustomers()]);
    }

    async function loadCustomers() {
      const { customers } = await api('/kitchen/customers');
      const el = document.getElementById('customersList');
      if (!customers.length) {
        el.innerHTML = '<p class="text-sm text-[#6F6F78]">No customers signed up yet.</p>';
        return;
      }
      el.innerHTML = customers.map(c => \`
        <div class="bg-white rounded-2xl p-4 border border-[#E4E4E7] space-y-2">
          <div class="flex justify-between items-center">
            <span class="font-semibold text-sm">\${esc(c.name)}</span>
            <span class="text-xs px-2.5 py-0.5 rounded-full bg-[#F4F4F5] text-[#0A0A0A]">\${esc(c.order_count)} order(s)</span>
          </div>
          <div class="mono text-xs text-[#6F6F78]">\${esc(c.phone)} · Joined \${esc((c.created_at || '').slice(0, 10))}</div>
          <div class="flex gap-2 pt-1">
            <button data-action="reset-pwd" data-phone="\${esc(c.phone)}" class="text-xs px-2.5 py-1 rounded-lg border border-[#0A0A0A] text-[#0A0A0A] font-semibold">Reset Password</button>
            <button data-action="delete-customer" data-id="\${esc(c.id)}" class="text-xs px-2.5 py-1 rounded-lg bg-[#FEE2E2] text-[#991B1B] font-semibold">Delete</button>
          </div>
        </div>
      \`).join('');
    }

    document.getElementById('customersList').addEventListener('click', (e) => {
      const btn = e.target.closest('button[data-action]');
      if (!btn) return;
      if (btn.dataset.action === 'reset-pwd') quickResetPwd(btn.dataset.phone);
      else if (btn.dataset.action === 'delete-customer') deleteCustomer(btn.dataset.id);
    });

    async function quickResetPwd(phone) {
      const pwd = prompt('New password for ' + phone + ' (min 6 chars):');
      if (!pwd || pwd.length < 6) return;
      await api('/kitchen/reset-customer-password', { method: 'POST', body: JSON.stringify({ phone, new_password: pwd }) });
      alert('Password updated for ' + phone);
    }

    async function deleteCustomer(id) {
      if (!confirm('Delete this customer account?')) return;
      await api('/kitchen/customers/' + id, { method: 'DELETE' });
      loadCustomers();
    }

    async function loadOrders() {
      const { orders } = await api('/orders');
      const el = document.getElementById('ordersList');
      if (!orders.length) {
        el.innerHTML = '<p class="text-sm text-[#6F6F78]">No orders yet.</p>';
        return;
      }
      el.innerHTML = orders.map(o => \`
        <div class="bg-white rounded-2xl p-4 border border-[#E4E4E7] space-y-2">
          <div class="flex justify-between items-center">
            <span class="mono font-bold">\${esc(o.order_code)} · ₹\${esc(o.total_inr)} COD</span>
            <span class="text-xs font-semibold px-2.5 py-0.5 rounded-full bg-[#F4F4F5] text-[#0A0A0A]">\${esc(String(o.status || '').replace(/_/g, ' '))}</span>
          </div>
          <div class="text-sm font-medium">\${esc(o.customer_name)} (\${esc(o.customer_phone)})</div>
          <div class="text-xs text-[#6F6F78]">\${esc(o.address_snapshot)}</div>
          \${o.cooking_note ? \`<div class="text-xs text-[#0A0A0A]">Note: \${esc(o.cooking_note)}</div>\` : ''}
          <div class="border-t border-[#E8ECE6] pt-2 text-xs space-y-0.5">
            \${(o.items || []).map(i => \`<div>• \${esc(i.quantity)}× \${esc(i.name_snapshot)} (\${esc(i.spice_level)})</div>\`).join('')}
          </div>
          <div class="flex flex-wrap gap-2 pt-2">
            \${o.status === 'PENDING' ? \`<button data-action="set-status" data-id="\${esc(o.id)}" data-status="ACCEPTED" class="px-3 py-1.5 rounded-lg bg-[#0A0A0A] text-white text-xs font-semibold">Accept</button><button data-action="set-status" data-id="\${esc(o.id)}" data-status="CANCELLED" class="px-3 py-1.5 rounded-lg bg-[#FEE2E2] text-[#991B1B] text-xs font-semibold">Reject</button>\` : ''}
            \${o.status === 'ACCEPTED' ? \`<button data-action="set-status" data-id="\${esc(o.id)}" data-status="PREPARING" class="px-3 py-1.5 rounded-lg bg-[#0A0A0A] text-white text-xs font-semibold">Start Preparing</button>\` : ''}
            \${o.status === 'PREPARING' ? \`<button data-action="set-status" data-id="\${esc(o.id)}" data-status="OUT_FOR_DELIVERY" class="px-3 py-1.5 rounded-lg bg-[#0A0A0A] text-white text-xs font-semibold">Out for Delivery</button>\` : ''}
            \${o.status === 'OUT_FOR_DELIVERY' ? \`<button data-action="set-status" data-id="\${esc(o.id)}" data-status="DELIVERED" class="px-3 py-1.5 rounded-lg bg-[#0A0A0A] text-white text-xs font-semibold">Mark Delivered</button>\` : ''}
          </div>
        </div>
      \`).join('');
    }

    document.getElementById('ordersList').addEventListener('click', (e) => {
      const btn = e.target.closest('button[data-action="set-status"]');
      if (!btn) return;
      setStatus(btn.dataset.id, btn.dataset.status, btn);
    });

    async function setStatus(id, status, btn) {
      if (btn) { btn.disabled = true; btn.textContent = 'Updating...'; }
      try {
        await api('/orders/' + id + '/status', { method: 'PATCH', body: JSON.stringify({ status }) });
        await loadOrders();
      } catch (ex) {
        alert(ex.message);
        if (btn) btn.disabled = false;
      }
    }

    let menuItemsCache = [];
    function renderMenuItems(items) {
      menuItemsCache = items;
      document.getElementById('menuList').innerHTML = items.map(m => \`
        <div class="bg-white rounded-2xl p-4 border border-[#E4E4E7] flex items-center gap-3">
          <img src="\${esc(safeImageUrl(m.image_url))}" class="w-16 h-16 rounded-xl object-cover" />
          <div class="flex-1 min-w-0">
            <div class="font-semibold text-sm truncate">\${esc(m.name)}</div>
            <div class="text-xs text-[#0A0A0A] font-semibold">₹\${esc(m.price_inr)}</div>
            <div class="flex gap-2 mt-2">
              <button data-action="toggle-stock" data-id="\${esc(m.id)}" data-stock="\${m.in_stock ? 0 : 1}" class="text-xs px-2.5 py-1 rounded-lg \${m.in_stock ? 'bg-[#F4F4F5] text-[#0A0A0A]' : 'bg-[#FEE2E2] text-[#991B1B]'}">\${m.in_stock ? 'In Stock' : 'Out of Stock'}</button>
              <button data-action="delete-dish" data-id="\${esc(m.id)}" class="text-xs px-2.5 py-1 rounded-lg bg-[#F4F4F5] text-[#991B1B]">Delete</button>
            </div>
          </div>
        </div>
      \`).join('');
    }

    document.getElementById('menuList').addEventListener('click', (e) => {
      const btn = e.target.closest('button[data-action]');
      if (!btn) return;
      if (btn.dataset.action === 'toggle-stock') toggleStock(btn.dataset.id, Number(btn.dataset.stock), btn);
      else if (btn.dataset.action === 'delete-dish') delDish(btn.dataset.id, btn);
    });

    async function loadMenu() {
      const data = await api('/menu');
      settings = data.settings;
      document.getElementById('openBadge').textContent = settings.is_open ? 'Open' : 'Closed';
      document.getElementById('setArea').value = settings.area_name || '';
      document.getElementById('setLat').value = settings.kitchen_lat ?? '';
      document.getElementById('setLng').value = settings.kitchen_lng ?? '';
      document.getElementById('setMin').value = settings.min_order_inr;
      document.getElementById('setFee').value = settings.delivery_fee_inr;
      document.getElementById('setFree').value = settings.free_delivery_above_inr;
      document.getElementById('setRadius').value = settings.delivery_radius_km;
      document.getElementById('setPhone').value = settings.kitchen_phone;

      document.getElementById('dishCat').innerHTML = data.categories.map(c => \`<option value="\${esc(c.id)}">\${esc(c.name)}</option>\`).join('');
      renderMenuItems(data.items);
    }

    async function toggleStock(id, in_stock, btn) {
      if (btn) { btn.disabled = true; btn.textContent = 'Saving...'; }
      menuItemsCache = menuItemsCache.map(m => m.id === id ? { ...m, in_stock } : m);
      renderMenuItems(menuItemsCache);
      try {
        await api('/menu/' + id, { method: 'PATCH', body: JSON.stringify({ in_stock }) });
      } catch (ex) {
        alert(ex.message);
        loadMenu();
      }
    }

    async function delDish(id, btn) {
      if (btn) { btn.disabled = true; btn.textContent = 'Deleting...'; }
      menuItemsCache = menuItemsCache.filter(m => m.id !== id);
      renderMenuItems(menuItemsCache);
      try {
        await api('/menu/' + id, { method: 'DELETE' });
      } catch (ex) {
        alert(ex.message);
        loadMenu();
      }
    }

    async function compressImageToBase64(file) {
      return new Promise((resolve, reject) => {
        const img = new Image();
        const url = URL.createObjectURL(file);
        img.onload = () => {
          URL.revokeObjectURL(url);
          const maxDim = 800;
          let w = img.width, h = img.height;
          if (w > maxDim || h > maxDim) {
            if (w > h) { h = Math.round(h * maxDim / w); w = maxDim; }
            else { w = Math.round(w * maxDim / h); h = maxDim; }
          }
          const canvas = document.createElement('canvas');
          canvas.width = w; canvas.height = h;
          canvas.getContext('2d').drawImage(img, 0, 0, w, h);
          const dataUrl = canvas.toDataURL('image/jpeg', 0.8);
          resolve(dataUrl.split(',')[1]);
        };
        img.onerror = reject;
        img.src = url;
      });
    }

    document.getElementById('addDishForm').onsubmit = async (e) => {
      e.preventDefault();
      const submitBtn = e.target.querySelector('button[type="submit"]');
      if (submitBtn) { submitBtn.disabled = true; submitBtn.textContent = 'Adding...'; }
      try {
        let image_url = 'https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=600&q=80';
        const file = document.getElementById('dishFile').files[0];
        if (file) {
          const b64 = await compressImageToBase64(file);
          const media = await api('/media', { method: 'POST', body: JSON.stringify({ mime_type: 'image/jpeg', data_base64: b64 }) });
          image_url = media.url;
        }
        await api('/menu', {
          method: 'POST',
          body: JSON.stringify({
            category_id: document.getElementById('dishCat').value,
            name: document.getElementById('dishName').value,
            description: document.getElementById('dishDesc').value,
            price_inr: Number(document.getElementById('dishPrice').value),
            is_veg: Number(document.getElementById('dishVeg').value),
            image_url,
          }),
        });
        e.target.reset();
        await loadMenu();
      } catch (ex) {
        alert(ex.message);
      } finally {
        if (submitBtn) { submitBtn.disabled = false; submitBtn.textContent = 'Add Dish'; }
      }
    };

    function useBrowserLocation() {
      if (!navigator.geolocation) return alert('Geolocation not supported in this browser');
      navigator.geolocation.getCurrentPosition(
        (pos) => {
          const lat = pos.coords.latitude;
          const lng = pos.coords.longitude;
          const acc = Math.round(pos.coords.accuracy || 0);
          const ok = confirm(
            'Browser location is approximate (±' + acc + ' m) and can be several km off.\n\n' +
            'Lat: ' + lat.toFixed(6) + '\nLng: ' + lng.toFixed(6) + '\n\n' +
            'Use this only after verifying the point on Google Maps. Fill these values in?'
          );
          if (!ok) return;
          document.getElementById('setLat').value = lat.toFixed(6);
          document.getElementById('setLng').value = lng.toFixed(6);
        },
        (err) => alert('Could not get location: ' + err.message),
        { enableHighAccuracy: true, timeout: 15000, maximumAge: 0 }
      );
    }

    async function toggleOpen() {
      const next = settings.is_open ? 0 : 1;
      settings.is_open = next;
      document.getElementById('openBadge').textContent = next ? 'Open' : 'Closed';
      await api('/kitchen/settings', { method: 'PATCH', body: JSON.stringify({ is_open: next }) });
    }

    document.getElementById('settingsForm').onsubmit = async (e) => {
      e.preventDefault();
      const latRaw = document.getElementById('setLat').value.trim();
      const lngRaw = document.getElementById('setLng').value.trim();
      const lat = Number(latRaw);
      const lng = Number(lngRaw);
      if (!latRaw || !lngRaw || !Number.isFinite(lat) || !Number.isFinite(lng) || lat < -90 || lat > 90 || lng < -180 || lng > 180) {
        return alert('Enter valid kitchen latitude (-90..90) and longitude (-180..180).');
      }
      await api('/kitchen/settings', {
        method: 'PATCH',
        body: JSON.stringify({
          area_name: document.getElementById('setArea').value,
          kitchen_lat: lat,
          kitchen_lng: lng,
          min_order_inr: Number(document.getElementById('setMin').value),
          delivery_fee_inr: Number(document.getElementById('setFee').value),
          free_delivery_above_inr: Number(document.getElementById('setFree').value),
          delivery_radius_km: Number(document.getElementById('setRadius').value),
          kitchen_phone: document.getElementById('setPhone').value,
        }),
      });
      alert('Settings saved. Kitchen base set to ' + lat.toFixed(6) + ', ' + lng.toFixed(6) + '.\nOpen Google Maps to verify this point.');
      loadMenu();
    };

    document.getElementById('resetPwdForm').onsubmit = async (e) => {
      e.preventDefault();
      await api('/kitchen/reset-customer-password', {
        method: 'POST',
        body: JSON.stringify({
          phone: document.getElementById('resetPhone').value,
          new_password: document.getElementById('resetPwd').value,
        }),
      });
      alert('Customer password updated!');
      e.target.reset();
    };

    function connectWs() {
      if (!token) return;
      try {
        const wsBase = API.replace(/^http/, 'ws');
        const ws = new WebSocket(wsBase + '/ws/kitchen?token=' + encodeURIComponent(token));
        ws.onmessage = () => loadOrders();
        ws.onclose = () => setTimeout(connectWs, 4000);
      } catch {}
    }
  </script>
</body>
</html>`;
