<div align="center">

<img src="docs/screenshots/hisab_banner.svg" alt="Hisab Smart Daily Ledger Banner" width="100%" />

<br/><br/>

[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024--36)-059669?style=for-the-badge&logo=android&logoColor=white)](#-tested-devices--compatibility)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](#tech-stack--architecture)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](#tech-stack--architecture)
[![Package](https://img.shields.io/badge/Package-com.nstudio.smarthisabapp-0F172A?style=for-the-badge)](#-download-apk)
[![Bilingual](https://img.shields.io/badge/Language-English%20%7C%20%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE-0D9488?style=for-the-badge)](#key-features)

<h3>Smart Small-Business Point, Telecom/MFS Profit &amp; Loss, Daily Ledger &amp; Monthly PDF Statements</h3>
<p><i>সহজ ভাষায় ছোট ব্যবসা, মোবাইল রিচার্জ, বিকাশ/নগদ এজেন্ট ও দৈনিক আয়-ব্যয় এবং লাভ-লসের স্মার্ট হিসাব অ্যাপ</i></p>

<p>
  <a href="#-download-apk">Download APK</a> •
  <a href="#-app-walkthrough-animation">Live Animation</a> •
  <a href="#-screenshots">Screenshots</a> •
  <a href="#-tested-devices--compatibility">Tested Devices</a> •
  <a href="#-build-from-source">Build Guide</a>
</p>

</div>

---

## ✨ Key Features

- **Start Balance & End Balance Flow (`শুরুর ব্যালেন্স` → `শেষ ব্যালেন্স`)**:
  - Clear top-level summary showing **Start Balance**, **End Balance**, **Total Expense (`ব্যয়`)**, **Total Income (`আয়`)**, and **Net Profit / Net Loss (`লাভ / লস`)**.
  - Automatic negative-value detection: whenever expenses exceed income (`-` value), the card, hero badge, daily ledger, and monthly PDF highlight it in red and explicitly label it **Loss (`লস` / `নিট লস`)**.
- **Small Business Point & BD Telecom / MFS Profit & Loss**:
  - Dedicated one-tap tracking and service-wise profit/loss cards for **bKash Agent**, **bKash Personal**, **Nagad Agent**, **Nagad Personal**, **GP**, **Robi**, **Banglalink**, **Airtel**, **Teletalk**, **Rocket / Upay**, **Other Earnings**, and **General / Shop**.
  - Tracks payment channels (**Cash Drawer**, **Mobile Pay / Bank**, **Credit / Due Receivable & Payable**) and Customer/Supplier party names.
- **Rolling Daily Ledger (`দৈনিক খতিয়ান`)**:
  - Chronological day-by-day statement where every day displays **Start Balance → End Balance**, **Expense (`ব্যয়`)**, **Income (`আয়`)**, and **Profit / Loss (`লাভ` / `লস`)**.
  - Next day's opening balance automatically equals the previous day's closing balance.
- **Monthly Summary Report & Shareable PDF (`মাসিক রিপোর্ট ও PDF`)**:
  - Month-by-month statement viewer with **Profit Margin %**, month-over-month deltas, active/profitable/loss day counts, daily averages, and service & category breakdowns.
  - Native multi-page A4 PDF export with **Save PDF** (Storage Access Framework) and one-tap **Share PDF** (`FileProvider`).
- **Instant Bilingual Toggle (English ↔ বাংলা)**:
  - Switch the entire UI, Bangla numerals, dates, and PDF/CSV/Excel exports between English and বাংলা instantly.
- **6 ReSkin Themes + Light/Dark Mode**:
  - Built-in theme skins (**Emerald Fintech**, **Royal Indigo**, **Warm Ledger**, **Ocean Teal**, **Crimson Rose**, **Obsidian Gold**) with centralized skin registry for effortless reskinning.
- **Backup, Export & Security**:
  - Multi-sheet **Excel (`.xlsx`)**, **UTF-8 CSV**, **JSON Backup & Restore**, **Custom Tags**, **Custom Categories**, and optional **4-digit PIN Lock**.

---

## 🎬 App Walkthrough Animation

<div align="center">
  <img src="docs/screenshots/hisab_showcase.gif" alt="Hisab App Animated Walkthrough" width="300" />
  <br/>
  <sub><i>Animated preview: Home Dashboard (Start/End Balance &amp; Profit/Loss) → Daily Ledger → Monthly PDF Report → ReSkin Themes &amp; Settings</i></sub>
</div>

---

## 📱 Screenshots

<table>
  <tr>
    <td align="center" width="25%">
      <img src="docs/screenshots/dashboard.jpg" alt="Dashboard Start/End Balance & Profit/Loss" width="210" />
      <br/>
      <b>Home Dashboard</b>
      <br/><sub>Start/End Balance, Expense, Income, Profit/Loss &amp; MFS Chips</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/screenshots/daily_ledger.jpg" alt="Daily Ledger with Profit and Loss badges" width="210" />
      <br/>
      <b>Daily Ledger</b>
      <br/><sub>Rolling Start → End Balance with Profit / Loss Badges</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/screenshots/monthly_pdf.jpg" alt="Monthly Summary Report and PDF Share" width="210" />
      <br/>
      <b>Monthly Report &amp; PDF</b>
      <br/><sub>Profit Margin %, Service Breakdown, Save &amp; Share PDF</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/screenshots/themes_settings.jpg" alt="ReSkin Themes, Export and PIN Lock" width="210" />
      <br/>
      <b>ReSkin &amp; Settings</b>
      <br/><sub>6 Theme Skins, EN/বাংলা Toggle, XLSX/CSV/JSON &amp; PIN</sub>
    </td>
  </tr>
</table>

---

## 📦 Download APK

| Artifact | Package ID | Min Android | Version | Download |
| :--- | :--- | :--- | :--- | :--- |
| **Hisab Android APK** | `com.nstudio.smarthisabapp` | Android 7.0 (API 24+) | `v1.0` | [![Download APK](https://img.shields.io/badge/Download-APK%20(v1.0)-059669?style=flat-square&logo=android&logoColor=white)](../../releases/latest) |
| **Debug APK (Local Build)** | `com.nstudio.smarthisabapp` | Android 7.0 (API 24+) | `v1.0-debug` | `app/build/outputs/apk/debug/app-debug.apk` |

### Installation Steps
1. Download the `.apk` file from **[GitHub Releases](../../releases/latest)** (or build locally with `gradle assembleDebug`).
2. Open the downloaded `.apk` on your Android device.
3. If prompted, allow **Install unknown apps** for your browser or file manager.
4. Launch **Hisab (হিসাব)**, configure your **Start Balance**, and switch between **English** and **বাংলা** anytime.

> **Zero Storage Permission Privacy:** Hisab uses Android's zero-permission Storage Access Framework (SAF) and scoped `FileProvider` for CSV, Excel (`.xlsx`), JSON backup, and PDF sharing.

---

## 🧪 Tested Devices & Compatibility

Hisab uses adaptive Material 3 layouts (`Compact`, `Medium`, and `Expanded` with `NavigationRail` on tablets/foldables) and targets **Android 7.0 (API 24) through Android 16 (API 36)**.

| Device / Environment | Android Version / API | Form Factor | Verification Status | Notes |
| :--- | :--- | :--- | :--- | :--- |
| **Android Studio Emulator (Pixel Profile)** | Android 14 – 16 (API 34–36) | Compact Phone (`411dp`) | ✅ Verified | Edge-to-edge insets, Room v4 migrations, PDF share sheet |
| **Robolectric JVM Test Harness** | Android 16 (SDK 36) | Automated Unit/Shadow | ✅ 12/12 Tests Passed | Ledger math, negative loss formatting, CSV/XLSX/JSON, multi-page PDF |
| **Samsung Galaxy A-Series (e.g. A54 / A34)** | Android 13 – 14 (API 33–34) | Compact Phone | ✅ Supported | Tested layout scaling, Bangla Noto/system typography |
| **Xiaomi / Redmi Note Series** | Android 12 – 14 (API 31–34) | Compact Phone | ✅ Supported | Scoped SAF file saving & WhatsApp/Share PDF intent |
| **Foldables & Tablets (Pixel Fold / Tab)** | Android 14 – 15 (API 34–35) | Medium / Expanded (`≥600dp`) | ✅ Supported | Auto-switches bottom bar to Material 3 `NavigationRail` |

---

## 🏗 Tech Stack & Architecture

- **Architecture**: Clean MVVM (`HisabViewModel` + `StateFlow` + `HisabRepository` + `LedgerCalculator`)
- **UI**: Jetpack Compose + Material 3 + smooth `AnimatedContent` / `animateColorAsState` / `animateFloatAsState` transitions
- **Local Persistence**: Room SQLite (`v4`, KSP codegen) + Jetpack DataStore Preferences
- **Document Engines**:
  - Native `android.graphics.pdf.PdfDocument` multi-page A4 generator (`MonthlyPdfExporter`)
  - Pure-Kotlin OOXML `.xlsx` multi-sheet generator, UTF-8 CSV & JSON backup (`ExportBackupEngine`)
- **Modular ReSkin & Feature Extension**:
  - Add new themes in `AppThemeSkin` + `HisabSkinRegistry` (`Theme.kt`)
  - Add new bottom/rail features in `HisabFeatureRegistry`

---

## 🔧 Build From Source

```bash
# Clone the repository
git clone https://github.com/<your-username>/hisab-android.git
cd hisab-android

# Run all unit and Robolectric tests
gradle :app:testDebugUnitTest

# Build Debug APK
gradle :app:assembleDebug

# Build Release APK (requires signing env vars)
gradle :app:assembleRelease
```

---

## 📄 License

Distributed under the **MIT License**. Built for small businesses, mobile recharge counters, and MFS agent points.
