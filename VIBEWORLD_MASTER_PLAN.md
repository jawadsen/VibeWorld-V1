# VibeWorld — Master Project Plan (V1)

## 1. Visual Identity
- **App Name:** VibeWorld
- **Palette:** Ocean Teal (`#009688` / `#00897B`), Crisp White (`#FFFFFF`), Warm Coral (`#FF5A5F`).
- **Logo:** Official transparent logo #1 (`logo_vibeworld.png`).
- **Default Login Background:** `bg_login_default.jpg` (replaceable seasonally via Firebase / `admin.html` without rebuilding APK).
- **Languages:** Arabic (RTL), English (LTR), French (LTR) — all strings stored in `res/values*/strings.xml`.

## 2. Monetization & Unit Economics (Zero Public Group Video in V1)
- **1-on-1 Paid Video Call:** Host sets price; server-enforced red line **≥ $0.20/min** (20 Coins/min).
- **1-on-1 Paid Voice Call:** Server-enforced red line **≥ $0.05/min** (5 Coins/min).
- **Virtual Gifts & Paid Messages:** Highest profit margin.
- **20-Second Free Trial:** Once per device (`ANDROID_ID` + active VPN check + Firebase UID + Play Integrity later). Note: RTC providers round partial minutes up (2 participant-minutes per trial).
- **Split (Draft for review):** 40% Host / 60% Management after store fees & SDK cost.

## 3. Tech Stack
- **Android:** Lightweight native Kotlin (ViewBinding + Material Components), built via **GitHub Actions** → published to **GitHub Releases**.
- **Auth & Database:** Firebase Authentication (`Sign in with Google`, zero SMS OTP cost), Cloud Firestore, Cloud Functions (Blaze free quota + budget alert).
- **Video/Voice SDK:** Isolated behind `RtcCallManager` interface (ready for **ZEGOCLOUD** — 10,000 free min/month).
- **Admin Panel:** `admin.html` on GitHub Pages backed by Firebase security rules & Audit Log.

## 4. Phase 1 (V1) Checklist
- [x] Project skeleton, GitHub Actions workflow, Releases auto-publish
- [x] Official Logo #1 & timeless login background
- [x] AR / EN / FR string resources (RTL/LTR)
- [x] Login, Home (#8), Search, Gifts, Chats, Account, Profile, Wallet, Host Earnings, 1-on-1 Call (20s trial UI + VPN check)
- [ ] Firebase project link (`google-services.json` + Firestore Rules + Cloud Functions Ledger)
- [ ] ZEGOCLOUD token generation in Cloud Functions & SDK hookup
- [ ] `admin.html` panel on GitHub Pages
