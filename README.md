# MistriGo - घर का हर काम, एक टैप में

A revenue-generating home-services marketplace for **Uttar Pradesh** (Lucknow, Kanpur, Varanasi, Prayagraj, Gorakhpur, Agra, Meerut, Noida). Built with Kotlin and Jetpack Compose (Material 3).

Upgraded from the semester project "FixMate" (a UI-only demo) into a working business model with three connected portals.

## The idea in one line
Customers in Tier-2/3 UP cities cannot easily find trusted plumbers, electricians, AC and appliance experts. MistriGo connects them with verified professionals and **earns a share of every job**.

## Who pays and why
| Payer | What they pay | Why they pay |
|---|---|---|
| Customer | Service price + Rs 29 platform fee (free with Plus) | Trusted pros, upfront price, 30-day warranty, saved time |
| Professional | 15% commission, only on completed jobs (10% on Pro plan) | Free daily customers, instant payouts, digital reputation |
| Emergency customer | Rs 149 priority dispatch | Pro at the door in ~30 minutes |
| Customer (Plus) | Rs 149 / month | Zero fees + 5% off every booking |
| Professional (Pro) | Rs 399 / month | Lower commission + shown first |
| Professional (instant payout) | 2% of amount | Money in minutes instead of 2 days |

## Revenue streams
1. Commission on completed jobs
2. Customer platform fee
3. Emergency dispatch fee
4. Subscriptions (Plus and Pro)
5. Instant payout fee

The Admin portal shows all of these live, with a **Business model** screen made for presenting in class.

## Database and accounts (Room / SQLite)
All data is stored in a local Room database (`mistrigo.db`), so it survives closing the app.
- **Accounts**: real sign up and log in. Passwords are stored as a salted, iterated SHA-256 hash, never as plain text. Duplicate emails, wrong password and wrong portal are all rejected with clear messages.
- **Session**: stays logged in after the app restarts (DataStore keeps the user id).
- **Tables**: `users`, `pros`, `bookings`, `settings` (commission rate, subscriber counts, payout fees).
- **Professionals** who sign up start *unverified*. They only receive bookings after the Admin approves them.
- **Flow**: customer books, professional accepts / starts / completes, balance and admin revenue update, and everything is written to the database.
- New customers get a Rs 100 welcome wallet credit.

Demo accounts (password `demo1234`): `aarav@mistrigo.in` (customer), `admin@mistrigo.in` (admin), `rohit.pro@mistrigo.in` (plumber), plus `suresh.pro@` (electrician), `anita.pro@` (cleaning), `sanjay.pro@` (AC) and others, all `@mistrigo.in`.

Limitation: the database lives on one phone, so customers and professionals on different phones cannot yet see each other. The next step is moving the same tables to Firebase or a server (the app already talks to one `AppState` layer, so UI code will not change).

## Portals (demo credentials are pre-filled, just tap Log in)
- **Customer**: browse 8 categories and 19 services, search, book with date/time slot, promo codes (`FIRST20`, `UP10`, `MISTRI15`), UPI / Card / Wallet / Cash, bill with GST, SOS emergency booking, Plus membership, wallet, bookings with cancel / rate / rebook.
- **Professional** (choose your trade at login): online toggle, accept/decline requests, start and complete jobs, earnings chart, commission breakdown, withdraw (standard or instant), Pro plan upgrade.
- **Admin**: revenue overview, GMV and take rate, daily chart, revenue-stream split, commission slider, monthly revenue simulator, approve/suspend professionals, all bookings.

All portals share one live state: a customer booking appears in the professional's Requests; completing it credits the professional and grows admin revenue.

## Demo script (2 minutes)
1. Customer: Home > Tap & Leak Repair > Book now > Pay. Note the bill (platform fee + GST).
2. Log out, choose Professional (Plumbing). Accept the new request > Start > Mark completed.
3. Earnings tab: see take-home after commission.
4. Log out, choose Admin: revenue and streams updated. Open Business model.

## Run
Open the `SRK` folder in Android Studio, sync Gradle, run on an emulator or device (API 24+).

## Structure
```
com.fixmate.app
  data/        AppState (state + database writes), Pricing (revenue rules), Catalog, Models
  data/db/     Room database, DAOs, password hashing
  navigation/  Routes and NavGraph
  ui/theme/    Colors, typography, theme
  ui/components/  Reusable components, charts
  ui/screens/  common, auth, customer, provider, admin
  utils/       Notifications
```
Note: the code package is still `com.fixmate.app` (the old project name); the app name shown on the phone is MistriGo.
