# Hosting Your Privacy Policy for Google Play

Google Play Console requires a **public HTTPS URL** for both your **Privacy Policy** and (because the app uses Google Sign-In) your **Account & Data Deletion** instructions.

Two ready-to-host static pages are included in this folder:
- `index.html` — Full Privacy Policy (zero external scripts or trackers)
- `data-deletion.html` — Dedicated Account & Data Deletion page

## Quickest Free Hosting Options (Under 2 Minutes)

### Option 1: GitHub Pages (Free, Permanent)
1. Create a public GitHub repository (for example, `astral-horizon-privacy`).
2. Upload `index.html` and `data-deletion.html` to the root of the repository.
3. Go to **Settings → Pages → Source**, select `main` branch and `/ (root)`, then click **Save**.
4. Your public URLs will be:
   - Privacy Policy: `https://<your-username>.github.io/astral-horizon-privacy/`
   - Data Deletion: `https://<your-username>.github.io/astral-horizon-privacy/data-deletion.html`

### Option 2: Netlify Drop (Drag & Drop)
1. Go to [app.netlify.com/drop](https://app.netlify.com/drop).
2. Drag the `privacy-policy` folder onto the page.
3. Copy the generated `https://...netlify.app` URL (and `/data-deletion.html`).

---

## Google Play Console Quick Reference (Data Safety Form)

When filling out **App content → Data safety** in Google Play Console, these disclosures match what Astral Horizon Tarot currently uses:

- **Encrypted in transit?** Yes (HTTPS/TLS).
- **Account deletion provided?** Yes — link to `data-deletion.html`.
- **Personal info collected:**
  - *Name* & *Email address* (Google Sign-In / Firebase Auth) — Account management, App functionality.
  - *User IDs* (Firebase Auth UID) — Account management, App functionality, Fraud prevention.
  - *Other info* (optional birthdate & zodiac sign, optional tarot questions) — App functionality, Personalization.
- **Financial info:**
  - *Purchase history* (Google Play Billing product IDs/receipts; no card numbers) — App functionality.
- **Device or other IDs:**
  - *Advertising ID* (Google AdMob) — Advertising or marketing, Fraud prevention.
- **Approximate location:**
  - IP-derived coarse location (Google AdMob only; no GPS permission) — Advertising or marketing.
- **App activity:**
  - Ad interactions / rewarded video completion (Google AdMob) — Advertising or marketing.
