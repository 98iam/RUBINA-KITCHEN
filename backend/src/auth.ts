import { Context, Next } from 'hono';
import { AuthUser, Env } from './types';

function getSecret(env: Env): string {
  const secret = env.JWT_SECRET?.trim();
  if (!secret) {
    throw new Error('JWT_SECRET environment secret is not configured');
  }
  return secret;
}

function toBase64Url(bytes: Uint8Array): string {
  let binary = '';
  for (let i = 0; i < bytes.length; i++) {
    binary += String.fromCharCode(bytes[i]);
  }
  return btoa(binary).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
}

function fromBase64Url(str: string): Uint8Array {
  const padded = str.replace(/-/g, '+').replace(/_/g, '/') + '==='.slice((str.length + 3) % 4);
  const binary = atob(padded);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) {
    bytes[i] = binary.charCodeAt(i);
  }
  return bytes;
}

export async function hashPassword(password: string): Promise<string> {
  const salt = crypto.getRandomValues(new Uint8Array(16));
  const key = await crypto.subtle.importKey(
    'raw',
    new TextEncoder().encode(password),
    'PBKDF2',
    false,
    ['deriveBits']
  );
  const derived = await crypto.subtle.deriveBits(
    { name: 'PBKDF2', salt, iterations: 100_000, hash: 'SHA-256' },
    key,
    256
  );
  return `${toBase64Url(salt)}.${toBase64Url(new Uint8Array(derived))}`;
}

export async function verifyPassword(password: string, stored: string): Promise<boolean> {
  const [saltStr, hashStr] = stored.split('.');
  if (!saltStr || !hashStr) return false;
  const salt = fromBase64Url(saltStr);
  const expected = fromBase64Url(hashStr);
  const key = await crypto.subtle.importKey(
    'raw',
    new TextEncoder().encode(password),
    'PBKDF2',
    false,
    ['deriveBits']
  );
  const derived = new Uint8Array(
    await crypto.subtle.deriveBits(
      { name: 'PBKDF2', salt, iterations: 100_000, hash: 'SHA-256' },
      key,
      256
    )
  );
  if (derived.length !== expected.length) return false;
  let diff = 0;
  for (let i = 0; i < derived.length; i++) {
    diff |= derived[i] ^ expected[i];
  }
  return diff === 0;
}

export async function signJwt(user: AuthUser, env: Env): Promise<string> {
  const header = toBase64Url(new TextEncoder().encode(JSON.stringify({ alg: 'HS256', typ: 'JWT' })));
  const exp = Math.floor(Date.now() / 1000) + 60 * 60 * 24 * 30; // 30 days
  const payload = toBase64Url(new TextEncoder().encode(JSON.stringify({ ...user, exp })));
  const data = `${header}.${payload}`;
  const key = await crypto.subtle.importKey(
    'raw',
    new TextEncoder().encode(getSecret(env)),
    { name: 'HMAC', hash: 'SHA-256' },
    false,
    ['sign']
  );
  const sig = new Uint8Array(await crypto.subtle.sign('HMAC', key, new TextEncoder().encode(data)));
  return `${data}.${toBase64Url(sig)}`;
}

export async function verifyJwt(token: string, env: Env): Promise<AuthUser | null> {
  const parts = token.split('.');
  if (parts.length !== 3) return null;
  const [header, payload, sigStr] = parts;
  const key = await crypto.subtle.importKey(
    'raw',
    new TextEncoder().encode(getSecret(env)),
    { name: 'HMAC', hash: 'SHA-256' },
    false,
    ['verify']
  );
  const valid = await crypto.subtle.verify(
    'HMAC',
    key,
    fromBase64Url(sigStr),
    new TextEncoder().encode(`${header}.${payload}`)
  );
  if (!valid) return null;
  try {
    const parsed = JSON.parse(new TextDecoder().decode(fromBase64Url(payload))) as AuthUser & { exp?: number };
    if (parsed.exp && parsed.exp < Math.floor(Date.now() / 1000)) return null;
    return { sub: parsed.sub, name: parsed.name, phone: parsed.phone, role: parsed.role };
  } catch {
    return null;
  }
}

export async function optionalAuth(c: Context<{ Bindings: Env; Variables: { user: AuthUser | null } }>, next: Next) {
  const authHeader = c.req.header('Authorization');
  if (authHeader?.startsWith('Bearer ')) {
    const user = await verifyJwt(authHeader.slice(7).trim(), c.env);
    c.set('user', user);
  } else {
    c.set('user', null);
  }
  await next();
}

export async function requireAuth(c: Context<{ Bindings: Env; Variables: { user: AuthUser | null } }>, next: Next) {
  const authHeader = c.req.header('Authorization');
  if (!authHeader?.startsWith('Bearer ')) {
    return c.json({ error: 'Unauthorized' }, 401);
  }
  const user = await verifyJwt(authHeader.slice(7).trim(), c.env);
  if (!user) {
    return c.json({ error: 'Invalid or expired token' }, 401);
  }
  c.set('user', user);
  await next();
}

export async function requireKitchen(c: Context<{ Bindings: Env; Variables: { user: AuthUser | null } }>, next: Next) {
  const user = c.get('user');
  if (!user || (user.role !== 'kitchen' && user.role !== 'driver')) {
    return c.json({ error: 'Kitchen or driver role required' }, 403);
  }
  await next();
}
