-- RUBINA KITCHEN D1 Schema

CREATE TABLE IF NOT EXISTS users (
  id TEXT PRIMARY KEY,
  name TEXT NOT NULL,
  phone TEXT NOT NULL UNIQUE,
  password_hash TEXT NOT NULL,
  role TEXT NOT NULL DEFAULT 'customer' CHECK (role IN ('customer', 'kitchen', 'driver')),
  created_at TEXT NOT NULL DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS fcm_tokens (
  id TEXT PRIMARY KEY,
  user_id TEXT NOT NULL,
  token TEXT NOT NULL,
  app_type TEXT NOT NULL CHECK (app_type IN ('customer', 'kitchen')),
  updated_at TEXT NOT NULL DEFAULT (datetime('now')),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS addresses (
  id TEXT PRIMARY KEY,
  user_id TEXT NOT NULL,
  label TEXT NOT NULL DEFAULT 'Home',
  flat_no TEXT NOT NULL,
  area TEXT NOT NULL,
  landmark TEXT DEFAULT '',
  pincode TEXT DEFAULT '',
  lat REAL,
  lng REAL,
  is_default INTEGER NOT NULL DEFAULT 0,
  created_at TEXT NOT NULL DEFAULT (datetime('now')),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS categories (
  id TEXT PRIMARY KEY,
  name TEXT NOT NULL,
  sort_order INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS menu_items (
  id TEXT PRIMARY KEY,
  category_id TEXT NOT NULL,
  name TEXT NOT NULL,
  description TEXT NOT NULL,
  price_inr INTEGER NOT NULL,
  image_url TEXT NOT NULL,
  is_veg INTEGER NOT NULL DEFAULT 1,
  is_special INTEGER NOT NULL DEFAULT 0,
  special_note TEXT DEFAULT '',
  in_stock INTEGER NOT NULL DEFAULT 1,
  stock_note TEXT DEFAULT '',
  prep_mins INTEGER NOT NULL DEFAULT 25,
  is_popular INTEGER NOT NULL DEFAULT 0,
  created_at TEXT NOT NULL DEFAULT (datetime('now')),
  FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE IF NOT EXISTS add_ons (
  id TEXT PRIMARY KEY,
  menu_item_id TEXT NOT NULL,
  name TEXT NOT NULL,
  price_inr INTEGER NOT NULL,
  FOREIGN KEY (menu_item_id) REFERENCES menu_items(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS offers (
  id TEXT PRIMARY KEY,
  badge TEXT NOT NULL,
  title TEXT NOT NULL,
  subtitle TEXT NOT NULL,
  active INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS favorites (
  user_id TEXT NOT NULL,
  menu_item_id TEXT NOT NULL,
  created_at TEXT NOT NULL DEFAULT (datetime('now')),
  PRIMARY KEY (user_id, menu_item_id),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (menu_item_id) REFERENCES menu_items(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS orders (
  id TEXT PRIMARY KEY,
  order_code TEXT NOT NULL UNIQUE,
  customer_id TEXT NOT NULL,
  customer_name TEXT NOT NULL,
  customer_phone TEXT NOT NULL,
  address_snapshot TEXT NOT NULL,
  lat REAL,
  lng REAL,
  delivery_slot TEXT NOT NULL DEFAULT 'ASAP (25-30 min)',
  cooking_note TEXT DEFAULT '',
  subtotal_inr INTEGER NOT NULL,
  delivery_fee_inr INTEGER NOT NULL,
  total_inr INTEGER NOT NULL,
  status TEXT NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ACCEPTED', 'PREPARING', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED')),
  rider_name TEXT DEFAULT 'Ramesh Kumar',
  rider_phone TEXT DEFAULT '+91 98765 00001',
  rider_lat REAL,
  rider_lng REAL,
  eta_mins INTEGER DEFAULT 25,
  created_at TEXT NOT NULL DEFAULT (datetime('now')),
  updated_at TEXT NOT NULL DEFAULT (datetime('now')),
  FOREIGN KEY (customer_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS order_items (
  id TEXT PRIMARY KEY,
  order_id TEXT NOT NULL,
  menu_item_id TEXT NOT NULL,
  name_snapshot TEXT NOT NULL,
  unit_price_inr INTEGER NOT NULL,
  quantity INTEGER NOT NULL,
  spice_level TEXT NOT NULL DEFAULT 'Medium',
  addons_json TEXT NOT NULL DEFAULT '[]',
  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS kitchen_settings (
  id INTEGER PRIMARY KEY CHECK (id = 1),
  kitchen_name TEXT NOT NULL DEFAULT 'RUBINA KITCHEN',
  tagline TEXT NOT NULL DEFAULT 'Ghar jaisa khana',
  is_open INTEGER NOT NULL DEFAULT 1,
  open_hours_text TEXT NOT NULL DEFAULT '11 AM–10 PM',
  area_name TEXT NOT NULL DEFAULT 'Indiranagar',
  min_order_inr INTEGER NOT NULL DEFAULT 150,
  delivery_fee_inr INTEGER NOT NULL DEFAULT 25,
  free_delivery_above_inr INTEGER NOT NULL DEFAULT 250,
  delivery_radius_km REAL NOT NULL DEFAULT 3.0,
  kitchen_lat REAL NOT NULL DEFAULT 12.9784,
  kitchen_lng REAL NOT NULL DEFAULT 77.6408,
  kitchen_phone TEXT NOT NULL DEFAULT '+91 98765 43210',
  rider_name TEXT NOT NULL DEFAULT 'Ramesh Kumar',
  rider_phone TEXT NOT NULL DEFAULT '+91 98765 00001'
);

CREATE TABLE IF NOT EXISTS media (
  id TEXT PRIMARY KEY,
  mime_type TEXT NOT NULL,
  data_base64 TEXT NOT NULL,
  created_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- Seed default kitchen settings
INSERT OR IGNORE INTO kitchen_settings (id) VALUES (1);

-- Seed categories
INSERT OR IGNORE INTO categories (id, name, sort_order) VALUES
  ('cat_thali', 'Thali', 1),
  ('cat_curries', 'Curries', 2),
  ('cat_breads', 'Breads', 3),
  ('cat_rice', 'Rice', 4),
  ('cat_snacks', 'Snacks', 5),
  ('cat_desserts', 'Desserts', 6);

-- Seed offers
INSERT OR IGNORE INTO offers (id, badge, title, subtitle, active) VALUES
  ('offer_1', 'FRESH LUNCH', 'Free 2 Phulka Rotis', 'On home-style thalis above ₹250', 1),
  ('offer_2', 'CASH ON DELIVERY', 'Zero Delivery Fee', 'Orders above ₹250 within 3 km', 1);

-- Seed menu items (from Stitch prototypes)
INSERT OR IGNORE INTO menu_items (id, category_id, name, description, price_inr, image_url, is_veg, is_special, special_note, in_stock, stock_note, prep_mins, is_popular) VALUES
  ('item_thali_1', 'cat_thali', 'Rubina Special Ghar Ka Thali', 'Dal tadka, paneer butter masala, 3 ghee phulka rotis, jeera rice, boondi raita & pickle.', 160, 'https://lh3.googleusercontent.com/aida/ALJJyrDEH4yJYsiHVTkyn7RkIx2tleZBFFKnNQf3-dKxgbalDPIS3uo8RoVJVLk70HnJOc4siEYAPw51d6RL11nXsE0C19yMwsSKjgp9jwFu2hXjxCbUOWKJ7DBIf_YGVWo9zCVRfnZ6GT_YnTI3CSdIKpgNstifDQ7bWrkZgHhJ9kDCF_tl8P0RaT1Otp-_WxUGUao9kbu6RfiR5XPxWjglPgyhS0qH3HeKR_dC6olYSMTh4cBn', 1, 1, 'Made fresh at 12:30 PM', 1, '', 25, 1),
  ('item_dal_1', 'cat_curries', 'Dal Tadka', 'Yellow lentils tempered with desi ghee & cumin', 120, 'https://lh3.googleusercontent.com/aida/ALJJyrCbwOWcEh3gkzU69lNI_wvbmCblXELYD6P9kPIKpZamVIxnxE5PftQJONx31wVMoLavfzgsAOWUHYOSQ8Fe-m2-mHUkJCEfMVOEr8r6SXtQecZbbJV54uUkOUaC0XH9asOxVNgprnuWEgJRsC_aocZSKIFLKb30IMpc1FPSzQ2XpxTm4gWj8yBBGqrYQm_JzDHwxkm41xL1JI2QCrlj84Txd4Bb0H4qg_buKI4QQhRqB-SMkBs_MDD-', 1, 0, '', 1, '', 20, 1),
  ('item_paneer_1', 'cat_curries', 'Paneer Butter Masala', 'Fresh homemade paneer cubes simmered in slow-cooked tomato, cashew, and aromatic kasuri methi gravy (300g, serves 1–2).', 180, 'https://lh3.googleusercontent.com/aida/ALJJyrCSOlIIHZKNTmIUFULofJzvDddhw9tHYhbvW6smUGvlwkxIUAh09db95teHWqP7su4-QRUdASwS3EoMkdyXgJ10E0hF_88DPNeGJixbV45_Q4ubrTr_dKQ23FJrOGbwyFrCu5PVmRv8Sw_fJUdTzRPpHmRpSiF7mZ7yvjuAv25d-JOTvTqKmw-6Znj6VGKur_ytgX0IBlLJ3adAS-FtRYrwQnrPpA_AYp8IGnLTVIMiFWiKMSXfpUjMxvFAJDg', 1, 0, '', 1, '', 25, 1),
  ('item_roti_1', 'cat_breads', 'Ghee Phulka Roti (4 pcs)', 'Soft whole-wheat rotis brushed with pure cow ghee', 60, 'https://lh3.googleusercontent.com/aida/ALJJyrDtCcB6OEDnLBW5ufmtz0ql-llsHQnOaLePZz2xIAT8Nz3rch6sjRcKy2CAVxYRJ1Ggfgds7yxWDiiBdIyh6x6gU0sPO8g09_Spq_OAE004bHS9Ph0sMJcd1qH_ZO61--jqDQQe4w0B4uqvWETKF65yabapSbSy3lK_1lg3kgQUaDlGgHDGfy7VRwe4qxgKbDgc4WvU9x12bJdjgW9pL00gl6-glKGfsR-1_nZJ3_23ntTdimWDw1elydHB', 1, 0, '', 1, '', 15, 0),
  ('item_chicken_1', 'cat_curries', 'Chicken Curry', 'Slow-cooked homestyle spiced gravy', 220, 'https://lh3.googleusercontent.com/aida/ALJJyrD9DsElIqou9ozZJjCHsGcEFYf_3bzvW_BB9oGgsls_LzuDuhVIhMkacGYXNDogRvWTgMShWFlbbUOlA7HKanYbduCv9iIZAHAAklX_cjI-Lekv07_tJziq9EmonKoYAvzv9vSkdle0F2DZg1rBVoNGi4EQt7i8EAYF8JOmOZNyZ7gl6ZE1RmLJW3p1d7z5FOJ-PMW-a-HJ2jhK5ATo2xZ2anrVuxmQNIQmJaB4QSx2ViV67Lh0Ud5DRr5yJDk', 0, 0, '', 1, 'Fresh batch ready at 7:00 PM', 30, 1);

-- Seed add-ons
INSERT OR IGNORE INTO add_ons (id, menu_item_id, name, price_inr) VALUES
  ('addon_1', 'item_paneer_1', 'Extra Ghee Phulka Roti (2 pcs)', 30),
  ('addon_2', 'item_paneer_1', 'Extra Gravy Bowl', 40),
  ('addon_3', 'item_dal_1', 'Extra Jeera Rice Bowl', 50),
  ('addon_4', 'item_thali_1', 'Extra Gulab Jamun (2 pcs)', 40);
