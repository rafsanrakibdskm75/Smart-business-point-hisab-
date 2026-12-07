<div align="center">

<img src="docs/screenshots/hisab_banner.svg" alt="Hisab Smart Daily Ledger Banner" width="100%" />

<br/><br/>

[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024--36)-059669?style=for-the-badge&logo=android&logoColor=white)](#-tested-devices--compatibility)
[![Gradle](https://img.shields.io/badge/Gradle-9.3.1-02303A?style=for-the-badge&logo=gradle&logoColor=white)](#-requirements--toolchain-highlights)
[![AGP](https://img.shields.io/badge/AGP-9.1.1-3DDC84?style=for-the-badge&logo=androidstudio&logoColor=white)](#-requirements--toolchain-highlights)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](#-requirements--toolchain-highlights)
[![Download APK](https://img.shields.io/badge/Download-APK%20(20%20MB)-059669?style=for-the-badge&logo=android&logoColor=white)](releases/Hisab-v1.0.apk?raw=true)

<br/><br/>
<img src="docs/screenshots/app_icon.png" alt="Hisab App Icon" width="88" />

<h3>Smart Small-Business Point, Telecom/MFS Profit &amp; Loss, Daily Ledger &amp; Monthly PDF Statements</h3>
<p><i>সহজ ভাষায় ছোট ব্যবসা, মোবাইল রিচার্জ, বিকাশ/নগদ এজেন্ট ও দৈনিক আয়-ব্যয় এবং লাভ-লসের স্মার্ট হিসাব অ্যাপ</i></p>

<p>
  <a href="#-download-apk">Download APK</a> •
  <a href="#-requirements--toolchain-highlights">Requirements &amp; Gradle</a> •
  <a href="#-app-walkthrough-animation">Live Animation</a> •
  <a href="#-screenshots">Screenshots</a> •
  <a href="#-tested-devices--compatibility">Tested Devices</a>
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
- **Custom Adaptive App Icon & Branded Splash Screen**:
  - Custom adaptive launcher icon across all screen densities (`mdpi` to `xxxhdpi`) with emerald ledger & Taka emblem.
  - Native Android 12+ (`windowSplashScreen`) cold-start theme paired with an animated Compose splash screen that transitions into the dashboard or PIN lock.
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

Anyone can download and install the ready-to-use Android APK directly from this repository or via automated GitHub Actions / Releases:

| Artifact | Package ID | Min Android | Size | Direct Download |
| :--- | :--- | :--- | :--- | :--- |
| **Hisab v1.0 APK (Direct)** | `com.nstudio.smarthisabapp` | Android 7.0 (API 24+) | `20 MB` | [![Download APK](https://img.shields.io/badge/Download%20Now-Hisab--v1.0.apk-059669?style=flat-square&logo=android&logoColor=white)](releases/Hisab-v1.0.apk?raw=true) |
| **SHA-256 Checksum** | `releases/SHA256SUMS.txt` | Verify integrity | `65ac8c...7ed67` | [View Checksum](releases/SHA256SUMS.txt) |
| **GitHub Releases / CI** | `com.nstudio.smarthisabapp` | Android 7.0 (API 24+) | Auto-built | [![GitHub Releases](https://img.shields.io/badge/View-Releases%20%2F%20CI-0F172A?style=flat-square&logo=github&logoColor=white)](../../releases) |

### What's New in `v1.0`
- Added custom adaptive app icon (`hisab_app_icon`) across all launcher densities (`mdpi`–`xxxhdpi`)
- Added native Android 12+ splash window theme + animated Compose launch splash screen
- Added Start Balance (`শুরুর ব্যালেন্স`), End Balance (`শেষ ব্যালেন্স`), Expense & Income (`ব্যয় ও আয়`), and automatic Loss (`লস`) labeling on negative balances
- Added Monthly Summary Report viewer & multi-page shareable A4 PDF generator

### Installation Steps
1. Click **[Download Now (`Hisab-v1.0.apk`)](releases/Hisab-v1.0.apk?raw=true)** above on your Android phone or PC.
2. Open the downloaded `.apk` file on your Android device (Android 7.0+).
3. If prompted, allow **Install unknown apps** for your browser or file manager.
4. Launch **Hisab (হিসাব)**, set your **Start Balance**, and toggle between **English** and **বাংলা** anytime.

> [!NOTE]
> **Signing & Privacy:** `releases/Hisab-v1.0.apk` is pre-built and ready to install directly on Android devices. For Google Play Store upload builds (`./gradlew :app:assembleRelease`), supply your own upload keystore via `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD`. Hisab uses zero storage permissions via Android SAF & `FileProvider`.

---

## ⚙️ Requirements & Toolchain Highlights

> [!IMPORTANT]
> **Developer & Build Requirements:** Opening or building this project from source requires **Android Studio Panda / 2025.3+ (with AGP 9.1.1 support)**, **Gradle 9.3.1**, and **JDK 17 or JDK 21**. Older Android Studio versions that only support AGP 8.x will fail Gradle sync until updated.

| Component | Required / Configured Version | Notes |
| :--- | :--- | :--- |
| **Android Studio** | **Panda / 2025.3.1+** (or latest Canary/Beta supporting AGP 9.1) | Required for Android Gradle Plugin `9.1.1` compatibility |
| **Gradle Wrapper** | **Gradle `9.3.1`** (`gradle-9.3.1-bin.zip`) | Pre-configured in `gradle/wrapper/gradle-wrapper.properties` |
| **Android Gradle Plugin (AGP)** | **`9.1.1`** | Built-in Kotlin support enabled |
| **Java / JDK Runtime** | **JDK 21** (minimum **JDK 17**) | Required to run Gradle 9.3.1; compiles `Java 11` bytecode |
| **Kotlin & KSP** | Kotlin **`2.4.21`** • KSP **`2.3.14`** | Configured via `gradle/libs.versions.toml` |
| **Android SDK** | `compileSdk = 36` (`36.1`) • `targetSdk = 36` • `minSdk = 24` | Install Android 16 (API 36) Platform & Build-Tools via SDK Manager |
| **Jetpack Compose BOM** | **`2024.09.00`** (Material 3) | Edge-to-edge UI + `NavigationCompose 2.8.9` |
| **Local Database** | **Room `2.7.0`** + **DataStore `1.1.7`** | Offline-first SQLite with KSP annotation processing |

### Quick Requirements Checklist
- **Device Requirement (End Users):** Any Android phone, foldable, or tablet running **Android 7.0 Nougat (API 24)** or higher (~40 MB free storage).
- **Developer Machine:** Minimum **8 GB RAM** (16 GB recommended for Android Emulator + Gradle 9.3 daemon) and an active internet connection on first Gradle sync.
- **No Manual Keys Needed:** Runs 100% offline locally without requiring Firebase or external API keys to build and launch.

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

# Run all unit and Robolectric tests (macOS / Linux)
./gradlew :app:testDebugUnitTest

# Build Debug APK (macOS / Linux)
./gradlew :app:assembleDebug

# Build Release APK (requires KEYSTORE_PATH, STORE_PASSWORD, KEY_PASSWORD env vars)
./gradlew :app:assembleRelease
```

> [!TIP]
> On Windows, replace `./gradlew` with `gradlew.bat`. Automated builds are also configured in `.github/workflows/build-apk.yml` so pushing a commit or `v*` tag automatically compiles and attaches the APK on GitHub.

---

## 📄 License

Distributed under the **MIT License**. Built for small businesses, mobile recharge counters, and MFS agent points.
