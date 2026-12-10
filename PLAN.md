# RUBINA KITCHEN — Project Plan

> **"Ghar jaisa khana"** — A single-cook home kitchen food delivery platform built for manual distribution (WhatsApp / Google Drive APKs, no Play Store) with **₹0 recurring infrastructure cost**.

- **GitHub Repository:** `https://github.com/98iam/RUBINA-KITCHEN`
- **Payment Model:** Cash on Delivery (COD) only
- **Distribution:** Two native Kotlin Android APKs distributed manually (uploaded to Google Drive)

---

## 1. System Architecture

| Layer | Technology | Purpose |
| :--- | :--- | :--- |
| **Customer App** | Kotlin + Jetpack Compose (Material 3) | Browse menu, customize dishes, cart, COD checkout, live tracking |
| **Kitchen & Driver App** | Kotlin + Jetpack Compose (Material 3) | Cook/admin mode (menu, photos, orders, settings) + Rider mode (navigation, live GPS, cash collection) |
| **Backend API** | Cloudflare Workers (Hono + TypeScript) | REST API, auth, order lifecycle, media upload |
| **Database** | Cloudflare D1 (SQLite) | Users, addresses, categories, menu items, add-ons, offers, orders, favorites, kitchen settings |
| **Media Storage** | Cloudflare R2 | Dish photos uploaded from the Kitchen app |
| **Real-Time Updates** | Cloudflare Durable Objects + WebSockets | Live order status updates & live rider GPS coordinates |
| **Push Notifications** | Firebase Cloud Messaging (FCM) | Free Android push notifications (new order ring for kitchen + status updates for customers) |
| **Maps & Navigation** | Android GPS + OpenStreetMap + Google Maps Deep-Link | Free GPS pin/tracking for customers; free `"Open in Google Maps"` turn-by-turn navigation for the rider |

---

## 2. Monorepo Structure

```text
RUBINA-KITCHEN/
├── PLAN.md
├── backend/                     # Cloudflare Workers (Hono + TypeScript)
│   ├── wrangler.jsonc           # D1, R2, Durable Objects bindings
│   ├── src/
│   │   ├── index.ts             # Hono app & routes
│   │   ├── auth.ts              # Phone + Password hashing & JWT
│   │   ├── db/schema.sql        # D1 schema + seed data
│   │   ├── durable/tracker.ts   # OrderTrackerDO (WebSockets for status + rider GPS)
│   │   └── fcm.ts               # FCM HTTP v1 push helper
│   └── package.json
├── android/                     # Multi-module Kotlin Gradle project
│   ├── core/
│   │   ├── design/              # Stitch Material 3 theme, colors, Poppins/JetBrains Mono, reusable UI
│   │   └── network/             # API client, WebSocket client, token & session store
│   ├── app-customer/            # Customer APK (com.rubinakitchen.customer)
│   └── app-kitchen/             # Kitchen & Driver APK (com.rubinakitchen.kitchen)
└── scripts/
    └── push_apks_to_gdrive.ps1  # Build & upload APKs to Google Drive
```

---

## 3. Design System (From Stitch Prototypes)

All Customer and Kitchen screens follow the Stitch design tokens:
- **Brand:** `RUBINA KITCHEN` · *"Ghar jaisa khana"*
- **Primary Colors:** Light `#00652C` / Dark `#79DB8D`
- **Diet Indicators:** Veg `#16A34A` / Non-Veg `#DC2626`
- **Surfaces:** Light `#F8FAF6` (surface), `#FFFFFF` (cards) · Dark `#0C0F0D` (surface), `#141815` (cards)
- **Typography:** `Poppins` (display/headline/title/body/label) + `JetBrains Mono` (order IDs `#AR-XXXX`)
- **Theme Support:** Full Light & Dark mode toggle

---

## 4. Backend Plan (`backend/`)

### 4.1 D1 Database Tables
1. `users` — `id`, `name`, `phone` (unique), `password_hash`, `role` (`customer` | `kitchen` | `driver`), `created_at`
2. `fcm_tokens` — `user_id`, `token`, `app_type` (`customer` | `kitchen`), `updated_at`
3. `addresses` — `id`, `user_id`, `label` (`Home` | `Work` | `Other`), `flat_no`, `area`, `landmark`, `pincode`, `lat`, `lng`, `is_default`
4. `categories` — `id`, `name`, `sort_order` (`Thali`, `Curries`, `Breads`, `Rice`, `Snacks`, `Desserts`)
5. `menu_items` — `id`, `category_id`, `name`, `description`, `price_inr`, `image_url`, `is_veg`, `is_special`, `special_note`, `in_stock`, `stock_note`, `prep_mins`
6. `add_ons` — `id`, `menu_item_id`, `name`, `price_inr`
7. `offers` — `id`, `badge`, `title`, `subtitle`, `active`
8. `favorites` — `user_id`, `menu_item_id`
9. `orders` — `id`, `order_code` (`#AR-1042`), `customer_id`, `address_snapshot`, `lat`, `lng`, `delivery_slot` (`ASAP` | scheduled time), `cooking_note`, `subtotal_inr`, `delivery_fee_inr`, `total_inr`, `status` (`PENDING` | `ACCEPTED` | `PREPARING` | `OUT_FOR_DELIVERY` | `DELIVERED` | `CANCELLED`), `rider_name`, `rider_phone`, `created_at`
10. `order_items` — `id`, `order_id`, `menu_item_id`, `name_snapshot`, `unit_price_inr`, `quantity`, `spice_level`, `addons_json`
11. `kitchen_settings` — `is_open`, `open_hours_text`, `min_order_inr`, `delivery_fee_inr`, `free_delivery_above_inr`, `delivery_radius_km`, `kitchen_lat`, `kitchen_lng`, `kitchen_phone`, `rider_name`, `rider_phone`

### 4.2 Auth & Zero-Cost Password Reset
- **Phone + Password** login/signup with salted PBKDF2 hashing and JWT tokens (zero SMS/OTP cost).
- Kitchen Admin can reset any customer's password directly from the Kitchen App if a neighbor forgets it.

### 4.3 Real-Time & Notifications
- **Durable Object (`OrderTrackerDO`):**
  - Kitchen updates order status → broadcasts over WebSocket to the customer + triggers FCM push notification.
  - Driver broadcasts GPS (`lat`, `lng`, `eta_mins`) over WebSocket → customer's Order Tracking map updates live.
- **FCM HTTP v1:** Sends high-priority data/notification pushes when a new order arrives (Kitchen ring) or order status changes (Customer update).

---

## 5. Customer App (`:app-customer` — `com.rubinakitchen.customer`)

Implements all **16 Stitch screens** with full live backend integration:
1. **Splash Screen** — Brand emblem, *"100% Home Kitchen"*, auto-routes based on saved session.
2. **Onboarding** — 3-slide swipeable carousel (*Fresh Home-Cooked Food*, *Easy Ordering, Pay at Door*, *Live Delivery Tracking*) with Skip & Get Started.
3. **Login** — Phone + Password, show/hide toggle, COD trust note.
4. **Sign Up** — Full name, Phone, Password + Confirm Password, Terms agreement.
5. **Home** — Greeting, Dark/Light toggle, active location chip, Open/Closed badge, Search bar, Offer carousel, Category chips, *Today's Special* card, *Popular items*, Bottom Nav (`Home`, `Orders`, `Cart`, `Profile`).
6. **Menu** — Sticky category tabs (`All`, `Thali`, `Curries`, `Breads`, `Rice`, `Snacks`, `Desserts`), veg/non-veg badges, quantity steppers, out-of-stock state, sticky *View Cart* bar.
7. **Search** — Live search, filter chips (`Veg`, `Non-veg`, `Under ₹150`), recent searches, *No dishes found* empty state.
8. **Item Details** — Photo, veg/non-veg badge, description, Spice level (`Mild`, `Medium`, `Spicy`), Add-ons checkboxes, Special instructions, Favorite heart toggle, sticky quantity stepper + `Add to Cart`.
9. **Cart** — Minimum order & free-delivery progress banner, item steppers & delete, cooking/delivery note, COD bill summary, *Your tiffin is empty* state.
10. **Checkout** — Delivery address selector, Delivery time (`ASAP` or `Schedule later` slots), Order summary, fixed *Cash on Delivery* card, `Place Order (COD)` CTA.
11. **My Addresses** — Saved addresses (`Home`, `Work`, `Other`), GPS *"Use Current Location"* + OpenStreetMap pin picker, House/Flat, Area/Street, Landmark, Pincode.
12. **Order Placed** — Confirmation with `#AR-XXXX`, ETA, COD total, `Track Order` & `Back to Home`.
13. **Order Tracking** — Live OpenStreetMap with Kitchen, Rider, and Customer markers, live ETA pill, 4-step status stepper, Rider card with `Call` button, order summary.
14. **My Orders** — `Ongoing` and `Past Orders` tabs, `Track Order` and 1-tap `Reorder`.
15. **Order Details** — Status timeline, itemized bill, delivery address, `Cancel Order` (when `PENDING`), `Need help? Call kitchen`.
16. **Profile** — Dark mode toggle, user card with edit profile, `My Addresses`, `My Orders`, `Favorites`, `Notifications`, `About Us`, `Contact Kitchen`, `Logout`.

---

## 6. Kitchen & Driver App (`:app-kitchen` — `com.rubinakitchen.kitchen`)

Single APK with **Kitchen Mode** and **Driver Mode** switcher:
- **Kitchen Mode:**
  - **Orders Tab:** Incoming orders with loud alert chime + accept/reject, move through `Accepted → Preparing → Out for Delivery`, view customer address & cooking notes, call customer.
  - **Menu Tab:** Add/Edit/Delete dishes, capture/pick dish photo (uploads to Cloudflare R2), toggle `In Stock / Out of Stock` with custom batch time note, mark `Today's Special`.
  - **Offers & Settings Tab:** Toggle Kitchen `Open / Closed`, edit kitchen hours, minimum order (`₹`), delivery fee (`₹`), free-delivery threshold (`₹`), delivery radius (`km`), and reset a customer's password.
- **Driver Mode:**
  - **Active Deliveries:** Orders marked `Out for Delivery` (or ready for pickup).
  - **Navigation:** **"Open in Google Maps"** deep-link (`geo:lat,lng?q=lat,lng`) for ₹0 turn-by-turn directions.
  - **Live GPS Broadcast:** Streams rider location to `OrderTrackerDO` while delivering.
  - **Delivery Completion:** `Call Customer` + `Mark Delivered & Cash Collected (₹XXX)`.

---

## 7. Execution Phases

- [x] **Phase 0:** Read all 16 Stitch HTML prototypes & finalize architecture plan (`PLAN.md`).
- [ ] **Phase 1:** Initialize Git repo in `c:\Users\hzran\Documents\RUBINA KITHEN` and push initial `PLAN.md` to `https://github.com/98iam/RUBINA-KITCHEN`.
- [ ] **Phase 2:** Create Firebase project for `RUBINA KITCHEN`, register `com.rubinakitchen.customer` and `com.rubinakitchen.kitchen`, and fetch `google-services.json` + FCM credentials.
- [ ] **Phase 3:** Build & deploy Cloudflare backend (`Workers + D1 + R2 + Durable Objects`) with schema, seed menu data, and verify endpoints.
- [ ] **Phase 4:** Scaffold Kotlin multi-module Android project (`:core:design`, `:core:network`, `:app-customer`, `:app-kitchen`).
- [ ] **Phase 5:** Implement all 16 Customer App screens & flows wired to live backend + FCM + OpenStreetMap.
- [ ] **Phase 6:** Implement Kitchen & Driver App (orders + ring alert, menu + R2 photo upload, settings, driver GPS + Google Maps deep-link).
- [ ] **Phase 7:** Build both APKs, verify end-to-end flows, upload APKs to Google Drive (`push_apks_to_gdrive.ps1`), and push all code to GitHub.
