import { Hono } from 'hono';
import { cors } from 'hono/cors';
import { ADMIN_HTML } from './admin';
import { hashPassword, optionalAuth, requireAuth, requireKitchen, signJwt, verifyJwt, verifyPassword } from './auth';
import { sendPushNotification } from './fcm';
import { APP_RELEASES } from './releases';
import { AuthUser, Env } from './types';

export { OrderTrackerDO } from './durable/tracker';

type AppContext = {
  Bindings: Env;
  Variables: { user: AuthUser | null };
};

const app = new Hono<AppContext>();
app.use('*', cors());

async function broadcastRoom(env: Env, room: string, payload: unknown) {
  try {
    const id = env.ORDER_TRACKER.idFromName(room);
    const stub = env.ORDER_TRACKER.get(id);
    await stub.fetch('https://do.internal/broadcast', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  } catch (err) {
    console.error('Broadcast error:', err);
  }
}

function normalizePhone(raw: string): string {
  const cleaned = raw.replace(/[\s\-()]+/g, '').trim();
  if (/^\d{10}$/.test(cleaned)) return `+91${cleaned}`;
  return cleaned;
}

function runBg(c: { executionCtx?: { waitUntil: (p: Promise<unknown>) => void } }, p: Promise<unknown>) {
  try {
    c.executionCtx?.waitUntil(p);
  } catch {
    // ignore outside Worker runtime
  }
}

function haversineKm(lat1: number, lng1: number, lat2: number, lng2: number): number {
  const toRad = (deg: number) => (deg * Math.PI) / 180;
  const R = 6371;
  const dLat = toRad(lat2 - lat1);
  const dLng = toRad(lng2 - lng1);
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLng / 2) ** 2;
  return 2 * R * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
}

app.get('/health', (c) => c.json({ ok: true, service: 'rubina-kitchen-api' }));
app.get('/app/version', (c) => {
  const appName = c.req.query('app');
  if (appName !== 'customer' && appName !== 'kitchen') {
    return c.json({ error: 'Unknown app' }, 400, { 'Cache-Control': 'no-store' });
  }
  const release = APP_RELEASES[appName];
  if (!release.sha256 || !/^[0-9a-f]{64}$/i.test(release.sha256)) {
    return c.json({ error: 'Release not yet published' }, 503, { 'Cache-Control': 'no-store' });
  }
  return c.json({ app: appName, ...release }, 200, { 'Cache-Control': 'no-store' });
});
app.get('/', (c) => c.redirect('/admin'));
app.get('/admin', (c) => c.html(ADMIN_HTML));

// -------------------- AUTH --------------------
app.post('/auth/signup', async (c) => {
  const body = await c.req.json<{ name?: string; phone?: string; password?: string }>();
  const name = body.name?.trim();
  const phone = body.phone ? normalizePhone(body.phone) : '';
  const password = body.password || '';

  if (!name || !phone || password.length < 6) {
    return c.json({ error: 'Name, phone, and password (min 6 chars) are required' }, 400);
  }

  const existing = await c.env.DB.prepare('SELECT id FROM users WHERE phone = ?').bind(phone).first();
  if (existing) {
    return c.json({ error: 'Phone number already registered' }, 409);
  }

  const id = `usr_${crypto.randomUUID()}`;
  const passwordHash = await hashPassword(password);
  await c.env.DB.prepare(
    'INSERT INTO users (id, name, phone, password_hash, role) VALUES (?, ?, ?, ?, ?)'
  )
    .bind(id, name, phone, passwordHash, 'customer')
    .run();

  const user: AuthUser = { sub: id, name, phone, role: 'customer' };
  const token = await signJwt(user, c.env);
  return c.json({ token, user: { id, name, phone, role: 'customer' } }, 201);
});

app.post('/auth/login', async (c) => {
  const body = await c.req.json<{ phone?: string; password?: string }>();
  const phone = body.phone ? normalizePhone(body.phone) : '';
  const password = body.password || '';

  if (!phone || !password) {
    return c.json({ error: 'Phone and password are required' }, 400);
  }

  // Bootstrap default kitchen owner only when no kitchen user exists yet and env secrets are configured
  const bootstrapPhone = c.env.KITCHEN_BOOTSTRAP_PHONE ? normalizePhone(c.env.KITCHEN_BOOTSTRAP_PHONE) : '';
  const bootstrapPassword = c.env.KITCHEN_BOOTSTRAP_PASSWORD || '';
  if (bootstrapPhone && bootstrapPassword) {
    const kitchenExists = await c.env.DB.prepare("SELECT id FROM users WHERE role = 'kitchen' LIMIT 1").first();
    if (!kitchenExists && phone === bootstrapPhone && password === bootstrapPassword) {
      const kId = 'usr_kitchen_owner';
      const hash = await hashPassword(bootstrapPassword);
      await c.env.DB.prepare(
        'INSERT OR IGNORE INTO users (id, name, phone, password_hash, role) VALUES (?, ?, ?, ?, ?)'
      )
        .bind(kId, 'Rubina Kitchen', bootstrapPhone, hash, 'kitchen')
        .run();
    }
  }

  const row = await c.env.DB.prepare(
    'SELECT id, name, phone, password_hash, role FROM users WHERE phone = ?'
  )
    .bind(phone)
    .first<{ id: string; name: string; phone: string; password_hash: string; role: 'customer' | 'kitchen' | 'driver' }>();

  if (!row || !(await verifyPassword(password, row.password_hash))) {
    return c.json({ error: 'Invalid phone number or password' }, 401);
  }

  const user: AuthUser = { sub: row.id, name: row.name, phone: row.phone, role: row.role };
  const token = await signJwt(user, c.env);
  return c.json({ token, user: { id: row.id, name: row.name, phone: row.phone, role: row.role } });
});

// Google account sign-up / sign-in. The Android app sends a Google ID token obtained
// through Credential Manager; we verify it with Google and issue the same app JWT.
app.post('/auth/google', async (c) => {
  const body = await c.req.json<{ id_token?: string }>().catch(() => ({ id_token: undefined }));
  const idToken = body.id_token?.trim();
  if (!idToken) {
    return c.json({ error: 'Google ID token is required' }, 400);
  }

  const configuredClientId = c.env.GOOGLE_CLIENT_ID?.trim();
  if (!configuredClientId) {
    return c.json({ error: 'Google sign-in is not configured on the server' }, 503);
  }

  const verifyRes = await fetch(
    `https://oauth2.googleapis.com/tokeninfo?id_token=${encodeURIComponent(idToken)}`
  );
  if (!verifyRes.ok) {
    return c.json({ error: 'Invalid or expired Google token' }, 401);
  }
  const info = await verifyRes.json<{
    aud?: string;
    sub?: string;
    email?: string;
    email_verified?: string | boolean;
    name?: string;
  }>();

  if (info.aud !== configuredClientId) {
    return c.json({ error: 'Google token was not issued for this app' }, 401);
  }
  const email = info.email?.trim().toLowerCase();
  const emailVerified = info.email_verified === true || info.email_verified === 'true';
  if (!email || !emailVerified) {
    return c.json({ error: 'Google account email is not verified' }, 401);
  }

  const name = (info.name?.trim() || email.split('@')[0]).slice(0, 80);
  let row = await c.env.DB.prepare(
    'SELECT id, name, phone, role FROM users WHERE phone = ?'
  )
    .bind(email)
    .first<{ id: string; name: string; phone: string; role: 'customer' | 'kitchen' | 'driver' }>();

  if (!row) {
    const id = `usr_${crypto.randomUUID()}`;
    // Google accounts have no kitchen phone/password; the email is stored in `phone`
    // as their unique login identifier and password_hash is a locked marker.
    await c.env.DB.prepare(
      'INSERT INTO users (id, name, phone, password_hash, role) VALUES (?, ?, ?, ?, ?)'
    )
      .bind(id, name, email, `google:${info.sub ?? id}:locked`, 'customer')
      .run();
    row = { id, name, phone: email, role: 'customer' };
  }

  const user: AuthUser = { sub: row.id, name: row.name, phone: row.phone, role: row.role };
  const token = await signJwt(user, c.env);
  return c.json({ token, user: { id: row.id, name: row.name, phone: row.phone, role: row.role } });
});

app.get('/auth/me', requireAuth, async (c) => {
  const u = c.get('user')!;
  const row = await c.env.DB.prepare('SELECT id, name, phone, role, created_at FROM users WHERE id = ?')
    .bind(u.sub)
    .first();
  return c.json({ user: row });
});

app.patch('/auth/me', requireAuth, async (c) => {
  const u = c.get('user')!;
  const body = await c.req.json<{ name?: string }>();
  if (!body.name?.trim()) return c.json({ error: 'Name is required' }, 400);
  await c.env.DB.prepare('UPDATE users SET name = ? WHERE id = ?').bind(body.name.trim(), u.sub).run();
  return c.json({ ok: true, name: body.name.trim() });
});

app.post('/auth/fcm-token', requireAuth, async (c) => {
  const u = c.get('user')!;
  let body: { token?: string; app_type?: string };
  try {
    body = await c.req.json<{ token?: string; app_type?: string }>();
  } catch {
    return c.json({ error: 'Invalid JSON body' }, 400);
  }
  if (!body.token) return c.json({ error: 'token is required' }, 400);
  const derivedAppType: 'customer' | 'kitchen' = u.role === 'customer' ? 'customer' : 'kitchen';
  if (body.app_type !== undefined) {
    if (body.app_type !== 'customer' && body.app_type !== 'kitchen') {
      return c.json({ error: 'app_type must be customer or kitchen' }, 400);
    }
    if (body.app_type !== derivedAppType) {
      return c.json({ error: 'app_type does not match authenticated user role' }, 403);
    }
  }
  await c.env.DB.prepare('DELETE FROM fcm_tokens WHERE user_id = ? AND app_type = ?')
    .bind(u.sub, derivedAppType)
    .run();
  await c.env.DB.prepare('INSERT INTO fcm_tokens (id, user_id, token, app_type) VALUES (?, ?, ?, ?)')
    .bind(`fcm_${crypto.randomUUID()}`, u.sub, body.token, derivedAppType)
    .run();
  return c.json({ ok: true });
});

// Kitchen resets a customer password (zero-cost support for neighborhood users)
app.post('/kitchen/reset-customer-password', requireAuth, requireKitchen, async (c) => {
  const body = await c.req.json<{ phone?: string; new_password?: string }>();
  const phone = body.phone ? normalizePhone(body.phone) : '';
  const pwd = body.new_password || '';
  if (!phone || pwd.length < 6) {
    return c.json({ error: 'Phone and new_password (min 6 chars) are required' }, 400);
  }
  const target = await c.env.DB.prepare("SELECT id FROM users WHERE phone = ? AND role = 'customer'")
    .bind(phone)
    .first();
  if (!target) return c.json({ error: 'Customer not found' }, 404);
  const hash = await hashPassword(pwd);
  await c.env.DB.prepare('UPDATE users SET password_hash = ? WHERE phone = ?').bind(hash, phone).run();
  return c.json({ ok: true });
});

app.get('/kitchen/customers', requireAuth, requireKitchen, async (c) => {
  const rows = await c.env.DB.prepare(
    `SELECT u.id, u.name, u.phone, u.created_at, COUNT(o.id) AS order_count
     FROM users u
     LEFT JOIN orders o ON o.customer_id = u.id
     WHERE u.role = 'customer'
     GROUP BY u.id
     ORDER BY u.created_at DESC`
  ).all();
  return c.json({ customers: rows.results });
});

app.delete('/kitchen/customers/:id', requireAuth, requireKitchen, async (c) => {
  const id = c.req.param('id');
  await c.env.DB.prepare("DELETE FROM users WHERE id = ? AND role = 'customer'").bind(id).run();
  return c.json({ ok: true });
});

// -------------------- KITCHEN SETTINGS --------------------
app.get('/kitchen/settings', async (c) => {
  const settings = await c.env.DB.prepare('SELECT * FROM kitchen_settings WHERE id = 1').first();
  return c.json({ settings });
});

app.patch('/kitchen/settings', requireAuth, requireKitchen, async (c) => {
  const body = await c.req.json<Record<string, unknown>>();
  const allowed = [
    'kitchen_name',
    'tagline',
    'is_open',
    'open_hours_text',
    'area_name',
    'min_order_inr',
    'delivery_fee_inr',
    'free_delivery_above_inr',
    'delivery_radius_km',
    'kitchen_lat',
    'kitchen_lng',
    'kitchen_phone',
    'rider_name',
    'rider_phone',
  ];
  const sets: string[] = [];
  const vals: unknown[] = [];
  for (const key of allowed) {
    if (key in body) {
      sets.push(`${key} = ?`);
      vals.push(body[key]);
    }
  }
  if (!sets.length) return c.json({ error: 'No valid fields provided' }, 400);
  await c.env.DB.prepare(`UPDATE kitchen_settings SET ${sets.join(', ')} WHERE id = 1`)
    .bind(...vals)
    .run();
  const updated = await c.env.DB.prepare('SELECT * FROM kitchen_settings WHERE id = 1').first();
  runBg(c, broadcastRoom(c.env, 'menu', { type: 'MENU_UPDATED' }));
  return c.json({ settings: updated });
});

// -------------------- MENU, OFFERS & MEDIA --------------------
app.get('/menu', optionalAuth, async (c) => {
  const user = c.get('user');
  const [cats, items, addons, offers, settings] = await Promise.all([
    c.env.DB.prepare('SELECT * FROM categories ORDER BY sort_order ASC').all(),
    c.env.DB.prepare('SELECT * FROM menu_items ORDER BY is_special DESC, is_popular DESC, created_at DESC').all(),
    c.env.DB.prepare('SELECT * FROM add_ons').all(),
    c.env.DB.prepare('SELECT * FROM offers WHERE active = 1').all(),
    c.env.DB.prepare('SELECT * FROM kitchen_settings WHERE id = 1').first(),
  ]);

  let favIds = new Set<string>();
  if (user) {
    const favs = await c.env.DB.prepare('SELECT menu_item_id FROM favorites WHERE user_id = ?')
      .bind(user.sub)
      .all<{ menu_item_id: string }>();
    favIds = new Set(favs.results.map((f) => f.menu_item_id));
  }

  const addonsByItem = new Map<string, unknown[]>();
  for (const a of addons.results as Array<{ menu_item_id: string }>) {
    const list = addonsByItem.get(a.menu_item_id) || [];
    list.push(a);
    addonsByItem.set(a.menu_item_id, list);
  }

  const enrichedItems = (items.results as Array<{ id: string }>).map((item) => ({
    ...item,
    add_ons: addonsByItem.get(item.id) || [],
    is_favorite: favIds.has(item.id),
  }));

  return c.json({
    settings,
    categories: cats.results,
    offers: offers.results,
    items: enrichedItems,
  });
});

app.get('/menu/:id', optionalAuth, async (c) => {
  const id = c.req.param('id');
  const item = await c.env.DB.prepare('SELECT * FROM menu_items WHERE id = ?').bind(id).first();
  if (!item) return c.json({ error: 'Item not found' }, 404);
  const addons = await c.env.DB.prepare('SELECT * FROM add_ons WHERE menu_item_id = ?').bind(id).all();
  return c.json({ item: { ...item, add_ons: addons.results } });
});

app.post('/menu', requireAuth, requireKitchen, async (c) => {
  const b = await c.req.json<{
    category_id: string;
    name: string;
    description: string;
    price_inr: number;
    image_url: string;
    is_veg?: number;
    is_special?: number;
    special_note?: string;
    in_stock?: number;
    stock_note?: string;
    prep_mins?: number;
    is_popular?: number;
    add_ons?: Array<{ name: string; price_inr: number }>;
  }>();
  const id = `item_${crypto.randomUUID().slice(0, 8)}`;
  await c.env.DB.prepare(
    `INSERT INTO menu_items (id, category_id, name, description, price_inr, image_url, is_veg, is_special, special_note, in_stock, stock_note, prep_mins, is_popular)
     VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`
  )
    .bind(
      id,
      b.category_id,
      b.name,
      b.description || '',
      b.price_inr,
      b.image_url,
      b.is_veg ?? 1,
      b.is_special ?? 0,
      b.special_note || '',
      b.in_stock ?? 1,
      b.stock_note || '',
      b.prep_mins ?? 25,
      b.is_popular ?? 0
    )
    .run();

  if (b.add_ons?.length) {
    for (const a of b.add_ons) {
      await c.env.DB.prepare('INSERT INTO add_ons (id, menu_item_id, name, price_inr) VALUES (?, ?, ?, ?)')
        .bind(`addon_${crypto.randomUUID().slice(0, 8)}`, id, a.name, a.price_inr)
        .run();
    }
  }
  runBg(c, broadcastRoom(c.env, 'menu', { type: 'MENU_UPDATED' }));
  return c.json({ id }, 201);
});

app.patch('/menu/:id', requireAuth, requireKitchen, async (c) => {
  const id = c.req.param('id');
  const body = await c.req.json<Record<string, unknown>>();
  const allowed = [
    'category_id',
    'name',
    'description',
    'price_inr',
    'image_url',
    'is_veg',
    'is_special',
    'special_note',
    'in_stock',
    'stock_note',
    'prep_mins',
    'is_popular',
  ];
  const sets: string[] = [];
  const vals: unknown[] = [];
  for (const key of allowed) {
    if (key in body) {
      sets.push(`${key} = ?`);
      vals.push(body[key]);
    }
  }
  if (!sets.length) return c.json({ error: 'No fields to update' }, 400);
  vals.push(id);
  await c.env.DB.prepare(`UPDATE menu_items SET ${sets.join(', ')} WHERE id = ?`).bind(...vals).run();
  runBg(c, broadcastRoom(c.env, 'menu', { type: 'MENU_UPDATED' }));
  return c.json({ ok: true });
});

app.delete('/menu/:id', requireAuth, requireKitchen, async (c) => {
  await c.env.DB.prepare('DELETE FROM menu_items WHERE id = ?').bind(c.req.param('id')).run();
  runBg(c, broadcastRoom(c.env, 'menu', { type: 'MENU_UPDATED' }));
  return c.json({ ok: true });
});

app.post('/offers', requireAuth, requireKitchen, async (c) => {
  const b = await c.req.json<{ badge: string; title: string; subtitle: string }>();
  const id = `offer_${crypto.randomUUID().slice(0, 8)}`;
  await c.env.DB.prepare('INSERT INTO offers (id, badge, title, subtitle, active) VALUES (?, ?, ?, ?, 1)')
    .bind(id, b.badge, b.title, b.subtitle)
    .run();
  return c.json({ id }, 201);
});

app.delete('/offers/:id', requireAuth, requireKitchen, async (c) => {
  await c.env.DB.prepare('DELETE FROM offers WHERE id = ?').bind(c.req.param('id')).run();
  return c.json({ ok: true });
});

// Media upload (stored in D1 so zero R2 billing/card is required)
const ALLOWED_MEDIA_MIME_TYPES = new Set(['image/jpeg', 'image/png', 'image/webp']);
const MAX_MEDIA_BASE64_LENGTH = 950_000; // ~700 KB decoded, safely within D1 1 MB row limit

app.post('/media', requireAuth, requireKitchen, async (c) => {
  let body: { mime_type?: string; data_base64?: string };
  try {
    body = await c.req.json<{ mime_type?: string; data_base64?: string }>();
  } catch {
    return c.json({ error: 'Invalid JSON body' }, 400);
  }
  if (!body.data_base64 || typeof body.data_base64 !== 'string') {
    return c.json({ error: 'data_base64 is required' }, 400);
  }
  const mime = (body.mime_type || 'image/jpeg').trim().toLowerCase();
  if (!ALLOWED_MEDIA_MIME_TYPES.has(mime)) {
    return c.json({ error: 'Unsupported mime_type. Allowed: image/jpeg, image/png, image/webp' }, 400);
  }
  if (body.data_base64.length > MAX_MEDIA_BASE64_LENGTH) {
    return c.json({ error: 'Image is too large (max ~700 KB)' }, 413);
  }
  const id = `img_${crypto.randomUUID().slice(0, 12)}`;
  await c.env.DB.prepare('INSERT INTO media (id, mime_type, data_base64) VALUES (?, ?, ?)')
    .bind(id, mime, body.data_base64)
    .run();
  const origin = new URL(c.req.url).origin;
  return c.json({ id, url: `${origin}/media/${id}` }, 201);
});

app.get('/media/:id', async (c) => {
  const row = await c.env.DB.prepare('SELECT mime_type, data_base64 FROM media WHERE id = ?')
    .bind(c.req.param('id'))
    .first<{ mime_type: string; data_base64: string }>();
  if (!row) return c.notFound();
  let bin: string;
  try {
    bin = atob(row.data_base64);
  } catch {
    return c.json({ error: 'Corrupt media data' }, 500);
  }
  const bytes = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
  return new Response(bytes, {
    headers: {
      'Content-Type': row.mime_type,
      'Cache-Control': 'public, max-age=31536000, immutable',
      'X-Content-Type-Options': 'nosniff',
    },
  });
});

// -------------------- FAVORITES --------------------
app.get('/favorites', requireAuth, async (c) => {
  const u = c.get('user')!;
  const rows = await c.env.DB.prepare(
    `SELECT m.* FROM menu_items m
     INNER JOIN favorites f ON f.menu_item_id = m.id
     WHERE f.user_id = ?`
  )
    .bind(u.sub)
    .all();
  return c.json({ items: rows.results });
});

app.post('/favorites/:itemId', requireAuth, async (c) => {
  const u = c.get('user')!;
  await c.env.DB.prepare('INSERT OR IGNORE INTO favorites (user_id, menu_item_id) VALUES (?, ?)')
    .bind(u.sub, c.req.param('itemId'))
    .run();
  return c.json({ ok: true });
});

app.delete('/favorites/:itemId', requireAuth, async (c) => {
  const u = c.get('user')!;
  await c.env.DB.prepare('DELETE FROM favorites WHERE user_id = ? AND menu_item_id = ?')
    .bind(u.sub, c.req.param('itemId'))
    .run();
  return c.json({ ok: true });
});

// -------------------- ADDRESSES --------------------
app.get('/addresses', requireAuth, async (c) => {
  const u = c.get('user')!;
  const rows = await c.env.DB.prepare('SELECT * FROM addresses WHERE user_id = ? ORDER BY is_default DESC, created_at DESC')
    .bind(u.sub)
    .all();
  return c.json({ addresses: rows.results });
});

app.post('/addresses', requireAuth, async (c) => {
  const u = c.get('user')!;
  const b = await c.req.json<{
    label?: string;
    flat_no: string;
    area: string;
    landmark?: string;
    pincode?: string;
    lat?: number;
    lng?: number;
    is_default?: boolean;
  }>();
  const id = `addr_${crypto.randomUUID().slice(0, 8)}`;
  if (b.is_default) {
    await c.env.DB.prepare('UPDATE addresses SET is_default = 0 WHERE user_id = ?').bind(u.sub).run();
  }
  await c.env.DB.prepare(
    `INSERT INTO addresses (id, user_id, label, flat_no, area, landmark, pincode, lat, lng, is_default)
     VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`
  )
    .bind(
      id,
      u.sub,
      b.label || 'Home',
      b.flat_no,
      b.area,
      b.landmark || '',
      b.pincode || '',
      b.lat ?? null,
      b.lng ?? null,
      b.is_default ? 1 : 0
    )
    .run();
  return c.json({ id }, 201);
});

app.delete('/addresses/:id', requireAuth, async (c) => {
  const u = c.get('user')!;
  await c.env.DB.prepare('DELETE FROM addresses WHERE id = ? AND user_id = ?')
    .bind(c.req.param('id'), u.sub)
    .run();
  return c.json({ ok: true });
});

// -------------------- ORDERS --------------------
app.post('/orders', requireAuth, async (c) => {
  const u = c.get('user')!;
  let b: {
    address_snapshot: string;
    lat?: number;
    lng?: number;
    delivery_slot?: string;
    cooking_note?: string;
    items: Array<{
      menu_item_id: string;
      quantity: number;
      spice_level?: string;
      addon_ids?: string[];
    }>;
  };
  try {
    b = await c.req.json();
  } catch {
    return c.json({ error: 'Invalid JSON body' }, 400);
  }

  if (!b.items?.length || !b.address_snapshot) {
    return c.json({ error: 'address_snapshot and items are required' }, 400);
  }

  const settings = await c.env.DB.prepare('SELECT * FROM kitchen_settings WHERE id = 1').first<{
    is_open: number;
    min_order_inr: number;
    delivery_fee_inr: number;
    free_delivery_above_inr: number;
    delivery_radius_km: number;
    kitchen_lat: number;
    kitchen_lng: number;
    rider_name: string;
    rider_phone: string;
  }>();

  if (!settings || !settings.is_open) {
    return c.json({ error: 'Kitchen is currently closed' }, 400);
  }

  if (b.lat != null && b.lng != null && settings.delivery_radius_km > 0) {
    const dist = haversineKm(settings.kitchen_lat, settings.kitchen_lng, b.lat, b.lng);
    if (dist > settings.delivery_radius_km) {
      return c.json(
        { error: `Delivery is only available within ${settings.delivery_radius_km} km of the kitchen` },
        400
      );
    }
  }

  let subtotal = 0;
  const resolvedItems: Array<{
    menu_item_id: string;
    name_snapshot: string;
    unit_price_inr: number;
    quantity: number;
    spice_level: string;
    addons_json: string;
  }> = [];

  for (const reqItem of b.items) {
    if (!Number.isInteger(reqItem.quantity) || reqItem.quantity < 1 || reqItem.quantity > 20) {
      return c.json({ error: 'Item quantity must be an integer between 1 and 20' }, 400);
    }

    const dbItem = await c.env.DB.prepare('SELECT id, name, price_inr, in_stock FROM menu_items WHERE id = ?')
      .bind(reqItem.menu_item_id)
      .first<{ id: string; name: string; price_inr: number; in_stock: number }>();
    if (!dbItem) return c.json({ error: `Item ${reqItem.menu_item_id} not found` }, 404);
    if (!dbItem.in_stock) return c.json({ error: `${dbItem.name} is currently out of stock` }, 400);

    let addonsTotal = 0;
    const chosenAddons: Array<{ id: string; name: string; price_inr: number }> = [];
    if (reqItem.addon_ids?.length) {
      for (const aId of reqItem.addon_ids) {
        const addon = await c.env.DB.prepare('SELECT id, name, price_inr FROM add_ons WHERE id = ? AND menu_item_id = ?')
          .bind(aId, dbItem.id)
          .first<{ id: string; name: string; price_inr: number }>();
        if (addon) {
          addonsTotal += addon.price_inr;
          chosenAddons.push(addon);
        }
      }
    }

    const unitPrice = dbItem.price_inr + addonsTotal;
    subtotal += unitPrice * reqItem.quantity;
    resolvedItems.push({
      menu_item_id: dbItem.id,
      name_snapshot: dbItem.name,
      unit_price_inr: unitPrice,
      quantity: reqItem.quantity,
      spice_level: reqItem.spice_level || 'Medium',
      addons_json: JSON.stringify(chosenAddons),
    });
  }

  if (subtotal < settings.min_order_inr) {
    return c.json({ error: `Minimum order is ₹${settings.min_order_inr}` }, 400);
  }

  const deliveryFee =
    settings.free_delivery_above_inr > 0 && subtotal >= settings.free_delivery_above_inr
      ? 0
      : settings.delivery_fee_inr;
  const total = subtotal + deliveryFee;
  if (total <= 0) {
    return c.json({ error: 'Invalid order total' }, 400);
  }

  const orderId = `ord_${crypto.randomUUID().slice(0, 10)}`;
  const codeNum = Math.floor(1000 + Math.random() * 9000);
  const orderCode = `#AR-${codeNum}`;

  await c.env.DB.prepare(
    `INSERT INTO orders (id, order_code, customer_id, customer_name, customer_phone, address_snapshot, lat, lng, delivery_slot, cooking_note, subtotal_inr, delivery_fee_inr, total_inr, status, rider_name, rider_phone)
     VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING', ?, ?)`
  )
    .bind(
      orderId,
      orderCode,
      u.sub,
      u.name,
      u.phone,
      b.address_snapshot,
      b.lat ?? null,
      b.lng ?? null,
      b.delivery_slot || 'ASAP (25-30 min)',
      b.cooking_note || '',
      subtotal,
      deliveryFee,
      total,
      settings.rider_name,
      settings.rider_phone
    )
    .run();

  for (const item of resolvedItems) {
    await c.env.DB.prepare(
      `INSERT INTO order_items (id, order_id, menu_item_id, name_snapshot, unit_price_inr, quantity, spice_level, addons_json)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?)`
    )
      .bind(
        `oi_${crypto.randomUUID().slice(0, 10)}`,
        orderId,
        item.menu_item_id,
        item.name_snapshot,
        item.unit_price_inr,
        item.quantity,
        item.spice_level,
        item.addons_json
      )
      .run();
  }

  // Notify Kitchen via WebSocket & FCM in background so order placement responds immediately
  runBg(
    c,
    (async () => {
      await broadcastRoom(c.env, 'kitchen', {
        type: 'NEW_ORDER',
        order_id: orderId,
        order_code: orderCode,
        total_inr: total,
        customer_name: u.name,
      });
      const kitchenTokens = await c.env.DB.prepare("SELECT token FROM fcm_tokens WHERE app_type = 'kitchen'")
        .all<{ token: string }>();
      await sendPushNotification(
        c.env,
        kitchenTokens.results.map((t) => t.token),
        `New Order ${orderCode} (₹${total})`,
        `${u.name} ordered ${resolvedItems.length} item(s) · COD`,
        { type: 'NEW_ORDER', order_id: orderId, channel: 'new_orders' }
      );
    })()
  );

  return c.json({ id: orderId, order_code: orderCode, total_inr: total, status: 'PENDING' }, 201);
});

app.get('/orders', requireAuth, async (c) => {
  const u = c.get('user')!;
  const rows =
    u.role === 'customer'
      ? await c.env.DB.prepare('SELECT * FROM orders WHERE customer_id = ? ORDER BY created_at DESC')
          .bind(u.sub)
          .all()
      : await c.env.DB.prepare('SELECT * FROM orders ORDER BY created_at DESC LIMIT 100').all();

  const ordersWithItems = await Promise.all(
    (rows.results as Array<{ id: string }>).map(async (ord) => {
      const items = await c.env.DB.prepare('SELECT * FROM order_items WHERE order_id = ?').bind(ord.id).all();
      return { ...ord, items: items.results };
    })
  );
  return c.json({ orders: ordersWithItems });
});

app.get('/orders/:id', requireAuth, async (c) => {
  const u = c.get('user')!;
  const id = c.req.param('id')!;
  const order = await c.env.DB.prepare('SELECT * FROM orders WHERE id = ?').bind(id).first<{ customer_id: string }>();
  if (!order) return c.json({ error: 'Order not found' }, 404);
  if (u.role === 'customer' && order.customer_id !== u.sub) {
    return c.json({ error: 'Forbidden' }, 403);
  }
  const items = await c.env.DB.prepare('SELECT * FROM order_items WHERE order_id = ?').bind(id).all();
  return c.json({ order: { ...order, items: items.results } });
});

app.patch('/orders/:id/status', requireAuth, requireKitchen, async (c) => {
  const id = c.req.param('id')!;
  const b = await c.req.json<{ status: string; eta_mins?: number }>();
  const valid = ['PENDING', 'ACCEPTED', 'PREPARING', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED'];
  if (!valid.includes(b.status)) return c.json({ error: 'Invalid status' }, 400);

  const existing = await c.env.DB.prepare('SELECT customer_id, order_code FROM orders WHERE id = ?')
    .bind(id)
    .first<{ customer_id: string; order_code: string }>();
  if (!existing) return c.json({ error: 'Order not found' }, 404);

  await c.env.DB.prepare(
    "UPDATE orders SET status = ?, eta_mins = COALESCE(?, eta_mins), updated_at = datetime('now') WHERE id = ?"
  )
    .bind(b.status, b.eta_mins ?? null, id)
    .run();

  runBg(
    c,
    (async () => {
      await broadcastRoom(c.env, id, {
        type: 'STATUS_UPDATE',
        order_id: id,
        status: b.status,
        eta_mins: b.eta_mins,
      });

      const custTokens = await c.env.DB.prepare(
        "SELECT token FROM fcm_tokens WHERE user_id = ? AND app_type = 'customer'"
      )
        .bind(existing.customer_id)
        .all<{ token: string }>();

      const statusLabels: Record<string, string> = {
        ACCEPTED: 'Kitchen accepted your order!',
        PREPARING: 'Rubina Kitchen is preparing your meal freshly.',
        OUT_FOR_DELIVERY: 'Your meal is out for delivery!',
        DELIVERED: 'Delivered! Enjoy your home-cooked meal.',
        CANCELLED: 'Your order was cancelled.',
      };

      if (statusLabels[b.status]) {
        await sendPushNotification(
          c.env,
          custTokens.results.map((t) => t.token),
          `Order ${existing.order_code}`,
          statusLabels[b.status],
          { type: 'STATUS_UPDATE', order_id: id, status: b.status }
        );
      }
    })()
  );

  return c.json({ ok: true, status: b.status });
});

app.post('/orders/:id/cancel', requireAuth, async (c) => {
  const u = c.get('user')!;
  const id = c.req.param('id')!;
  const ord = await c.env.DB.prepare('SELECT customer_id, status FROM orders WHERE id = ?')
    .bind(id)
    .first<{ customer_id: string; status: string }>();
  if (!ord) return c.json({ error: 'Order not found' }, 404);
  if (ord.customer_id !== u.sub && u.role === 'customer') return c.json({ error: 'Forbidden' }, 403);
  if (ord.status !== 'PENDING') return c.json({ error: 'Only pending orders can be cancelled' }, 400);

  await c.env.DB.prepare("UPDATE orders SET status = 'CANCELLED', updated_at = datetime('now') WHERE id = ?")
    .bind(id)
    .run();
  await broadcastRoom(c.env, id, { type: 'STATUS_UPDATE', order_id: id, status: 'CANCELLED' });
  await broadcastRoom(c.env, 'kitchen', { type: 'ORDER_CANCELLED', order_id: id });
  return c.json({ ok: true });
});

app.post('/orders/:id/location', requireAuth, requireKitchen, async (c) => {
  const id = c.req.param('id')!;
  const b = await c.req.json<{ lat: number; lng: number; eta_mins?: number }>();
  await c.env.DB.prepare(
    "UPDATE orders SET rider_lat = ?, rider_lng = ?, eta_mins = COALESCE(?, eta_mins), updated_at = datetime('now') WHERE id = ?"
  )
    .bind(b.lat, b.lng, b.eta_mins ?? null, id)
    .run();

  await broadcastRoom(c.env, id, {
    type: 'RIDER_LOCATION',
    order_id: id,
    lat: b.lat,
    lng: b.lng,
    eta_mins: b.eta_mins,
  });
  return c.json({ ok: true });
});

// -------------------- WEBSOCKETS --------------------
function extractWsToken(c: { req: { header: (name: string) => string | undefined; query: (name: string) => string | undefined } }): string | null {
  const authHeader = c.req.header('Authorization');
  if (authHeader?.startsWith('Bearer ')) {
    const t = authHeader.slice(7).trim();
    if (t) return t;
  }
  const qToken = c.req.query('token')?.trim();
  return qToken || null;
}

app.get('/ws/orders/:id', async (c) => {
  const token = extractWsToken(c);
  if (!token) return c.json({ error: 'Unauthorized' }, 401);
  const user = await verifyJwt(token, c.env);
  if (!user) return c.json({ error: 'Invalid or expired token' }, 401);

  const orderId = c.req.param('id')!;
  const order = await c.env.DB.prepare('SELECT customer_id FROM orders WHERE id = ?')
    .bind(orderId)
    .first<{ customer_id: string }>();
  if (!order) return c.json({ error: 'Order not found' }, 404);
  if (user.role !== 'kitchen' && order.customer_id !== user.sub) {
    return c.json({ error: 'Forbidden' }, 403);
  }

  const id = c.env.ORDER_TRACKER.idFromName(orderId);
  return c.env.ORDER_TRACKER.get(id).fetch(c.req.raw);
});

app.get('/ws/kitchen', async (c) => {
  const token = extractWsToken(c);
  if (!token) return c.json({ error: 'Unauthorized' }, 401);
  const user = await verifyJwt(token, c.env);
  if (!user) return c.json({ error: 'Invalid or expired token' }, 401);
  if (user.role !== 'kitchen') return c.json({ error: 'Kitchen role required' }, 403);

  const id = c.env.ORDER_TRACKER.idFromName('kitchen');
  return c.env.ORDER_TRACKER.get(id).fetch(c.req.raw);
});

app.get('/ws/menu', async (c) => {
  const id = c.env.ORDER_TRACKER.idFromName('menu');
  return c.env.ORDER_TRACKER.get(id).fetch(c.req.raw);
});

export default app;
