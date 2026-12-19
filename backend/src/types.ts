export interface Env {
  DB: D1Database;
  ORDER_TRACKER: DurableObjectNamespace;
  JWT_SECRET: string;
  FCM_SERVICE_ACCOUNT_JSON?: string;
  GOOGLE_CLIENT_ID?: string;
  KITCHEN_BOOTSTRAP_PHONE?: string;
  KITCHEN_BOOTSTRAP_PASSWORD?: string;
}

export interface AuthUser {
  sub: string;
  name: string;
  phone: string;
  role: 'customer' | 'kitchen' | 'driver';
}
