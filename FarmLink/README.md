# FarmLink project

## Project folders
```
FarmLink/
|-- index.html              website entry page
|-- Start FarmLink.bat      starts the website
|-- css/                    style.css
|-- js/                     main.js, login.js, farmer.js, consumer.js, injo.js
|-- images/                 logo.png, background.jpg
|-- data/                   users.properties (messages.txt / tour_seen.txt are created here when the Java app runs)
|-- database/               supabase-schema.sql, SUPABASE_SETUP.md
`-- FarmLinkJava/           Java desktop app (all Java files in one folder)
    |-- FarmLink.java           starts the app (main)
    |-- LoginPage.java          login / sign up / forgot password window
    |-- UserStore.java          accounts (users.properties) and email/role helpers
    |-- BackgroundPanel.java, GlassPanel.java, RoundedBox.java, PasswordBox.java, RoundButton.java   login screen parts
    |-- Theme.java              colors and fonts
    |-- ImageLoader.java        loads logo and background from images/
    |-- Ui.java                 shared buttons, fields, labels
    |-- LogoSplash.java         logo animation after login
    |-- FarmerPage.java, ConsumerPage.java    the two dashboards
    |-- Product.java, Store.java              products and messages
    |-- ChatDialog.java, SettingsDialog.java, InfoNoteDialog.java, FarmLinkNoticeDialog.java
    `-- TourHost.java, TourStep.java, TourState.java, TourOverlay.java, TourLanguageDialog.java, HowToUseDialog.java   guided tour
```

## Run the Java app
Open a terminal inside the `FarmLink` folder, then:
```
javac -d out FarmLinkJava/*.java
java -cp out FarmLink
```
(Run it from the `FarmLink` folder so `images/` and `data/` are found.)

## Run the website
1. Extract the ZIP.
2. On Windows, double-click `Start FarmLink.bat`.
3. Open `http://127.0.0.1:8000` in your browser.

Keep using the same browser profile and address. Opening `index.html` directly with `file://`, changing the folder path, or switching browsers can make browser storage appear empty.

## Latest revisions
- Removed duplicate Quick Actions panels from the farmer statistics and stocks pages. Dashboard navigation stays on the left; the right side contains contextual information only.
- Redesigned the statistics page to match the main farmer dashboard with sales trend, business insights, best-selling products, inventory health, order metrics, and stock metrics.
- Added six-month sales performance bars and business indicators derived from existing order data.
- Added quantity selection to consumer product details. Buyers can adjust quantity before adding to cart or checking out directly.
- Added an optional save-delivery-information prompt after checkout.
- Added editable saved delivery details under Settings → Account Information for Buyer accounts.
- Saved delivery information is included in Settings → Data & Backup exports because it uses the FarmLink local data namespace.
- Kept the main dashboard's orange Add Product button as the primary route to add listings.
- Pending orders are rendered as a single `0` when empty.

## Current data persistence status
The current app still uses browser `localStorage` for accounts, products, orders, carts, messages, and saved buyer delivery information. This means:
- Replacing the website files while keeping the same browser profile and origin preserves data.
- Moving the project to another laptop does **not** automatically sync the data.
- Use Settings → Data & Backup → Download Backup on the old laptop, then Restore Backup on the new laptop.
- Automatic cross-device synchronization is not enabled yet. The included Supabase schema is prepared for a future cloud migration, but the website is not connected to Supabase Auth or database queries.

## Supabase setup status
`supabase-schema.sql` includes tables and row-level security policies for profiles, buyer delivery profiles, products, orders, order items, messages, and product images. The website still requires a configured Supabase Project URL and anon/public key plus a migration of its current local account and data logic before cloud synchronization will work. Never place a Supabase `service_role` key in browser code.

## Validation
The embedded JavaScript in `index.html` is synchronized with `main.js`, `injo.js`, `login.js`, `farmer.js`, and `consumer.js`. The separate files in `js/` and `css/` are included for easier editing. The Java source in `FarmLinkJava/` is not used to launch the website.
