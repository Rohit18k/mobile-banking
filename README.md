# ICICI iMobile - Mobile Automation Framework

[![Java](https://img.shields.io/badge/Java-17-orange)](https://openjdk.org/projects/jdk/17/)
[![Appium](https://img.shields.io/badge/Appium-2.x-purple)](https://appium.io/)
[![Cucumber](https://img.shields.io/badge/Cucumber-7.x-23D96C)](https://cucumber.io/)
[![Maven](https://img.shields.io/badge/Maven-3.9+-blue)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

Enterprise-grade mobile automation framework for the **ICICI iMobile** banking application,
supporting both **Android** (UiAutomator2) and **iOS** (XCUITest) using **Appium 2**, **Cucumber 7**,
**Java 17**, **TestNG**, and **Gherkin** BDD.

---

## Highlights

- **Single codebase, two platforms** — feature files and step defs are shared; only locators differ
- **JSON-driven locators** — one file per screen with android/ios variants, no platform `if/else` in code
- **Page Object Model** with action helpers (`ElementActions`, `WaitActions`, `GestureActions`, `AppActions`)
- **Layered config** — `config.properties` -> `<platform>.properties` -> `<env>.properties` -> `-Dkey` system props
- **Cloud-ready** — drop-in support for BrowserStack, Sauce Labs, Perfecto, AWS Device Farm
- **Rich reporting** — Allure + ExtentReports + Cucumber HTML, with screenshots/page-source on failure
- **CI/CD** — GitHub Actions workflow runs Android (always) and iOS (on demand)
- **Banking-focused features** — Login, MPIN, OTP, biometric, funds transfer (intra/NEFT/UPI), bill pay

---

## Project Structure

```
mobile-banking/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/icici/imobile/
│   │   │   ├── core/
│   │   │   │   ├── config/         # ConfigManager
│   │   │   │   ├── driver/         # DriverFactory, DriverManager, CapabilityBuilder
│   │   │   │   ├── enums/          # Platform, Environment, ExecutionMode
│   │   │   │   ├── locators/       # LocatorRepository (JSON -> By)
│   │   │   │   ├── actions/        # Element / Wait / Gesture / App actions
│   │   │   │   └── utils/          # Screenshot, TestDataReader, ...
│   │   │   ├── pages/              # Page Objects
│   │   │   │   ├── onboarding/
│   │   │   │   ├── login/
│   │   │   │   ├── dashboard/
│   │   │   │   ├── transactions/
│   │   │   │   └── common/
│   │   │   └── testdata/           # POJOs (User, Account, Beneficiary)
│   │   └── resources/
│   │       └── locators/           # *.json (one per screen, cross-platform)
│   └── test/
│       ├── java/com/icici/imobile/
│       │   ├── runners/            # Cucumber TestNG runners
│       │   ├── hooks/              # Cucumber Before/After
│       │   ├── context/            # ScenarioContext (Picocontainer DI)
│       │   └── stepdefinitions/    # Gherkin step glue code
│       └── resources/
│           ├── config/             # config.properties, android/ios, env/*
│           ├── features/           # Gherkin .feature files
│           ├── suites/             # TestNG xml suites
│           ├── testdata/           # users.json, accounts.json, ...
│           ├── log4j2.xml
│           ├── extent.properties
│           └── allure.properties
└── .github/workflows/
    └── mobile-tests.yml
```

---

## Prerequisites

| Tool          | Version       | Notes                                               |
|---------------|---------------|-----------------------------------------------------|
| Java          | 17 (Temurin)  | `JAVA_HOME` must be set                             |
| Maven         | 3.9+          | `mvn -v` to verify                                  |
| Node.js       | 20+           | required to install Appium                         |
| Appium        | 2.x           | `npm i -g appium`                                   |
| UiAutomator2  | latest        | `appium driver install uiautomator2`                |
| XCUITest      | latest        | `appium driver install xcuitest` (macOS only)       |
| Android SDK   | API 30+       | emulator or real device with USB debugging         |
| Xcode         | 14+           | iOS only, with command line tools                   |

Drop the build artefacts here:
- `apps/imobile-android.apk`
- `apps/imobile-ios.app` (or `.ipa` for real devices)

---

## Getting Started

```bash
# 1. Clone
git clone https://github.com/Rohit18k/mobile-banking.git
cd mobile-banking

# 2. Install deps
mvn -B clean install -DskipTests

# 3. Start Appium server (separate terminal)
appium --base-path /wd/hub

# 4. Boot a device/emulator
emulator -avd Pixel_6_API_33                    # Android
# or
xcrun simctl boot "iPhone 14"                   # iOS

# 5. Run smoke tests
mvn clean test -Pandroid,smoke
```

---

## Running Tests

### By platform
```bash
mvn clean test -Pandroid    # Android
mvn clean test -Pios        # iOS
```

### By suite
```bash
mvn clean test -Pandroid,smoke
mvn clean test -Pandroid,sanity
mvn clean test -Pandroid,regression
```

### By environment
```bash
mvn clean test -Pandroid,smoke -Denv=qa
mvn clean test -Pandroid,smoke -Denv=uat
```

### By tag
```bash
mvn clean test -Dcucumber.filter.tags="@smoke and @critical"
mvn clean test -Dcucumber.filter.tags="@funds_transfer or @bill_pay"
mvn clean test -Dcucumber.filter.tags="@regression and not @wip"
```

### On the cloud
```bash
mvn clean test -Pandroid,regression \
  -Dexecution.mode=browserstack \
  -Dcloud.username=$BS_USER \
  -Dcloud.accessKey=$BS_KEY
```

---

## Reporting

| Report           | Generation                                        | Location                                              |
|------------------|---------------------------------------------------|-------------------------------------------------------|
| Cucumber HTML    | Generated on every run                           | `test-output/cucumber-html-reports/`                  |
| ExtentReports    | Generated on every run                           | `test-output/extent-reports/SparkReport.html`         |
| Allure           | `mvn allure:serve` after a test run              | `target/site/allure-maven-plugin/`                    |

Failure artefacts are auto-attached:
- Screenshot (PNG)
- Page source (XML)

---

## Adding a new screen / feature

1. Create the **locator JSON** in `src/main/resources/locators/<screen>.json` with `android` & `ios` variants.
2. Create the **Page Object** in `src/main/java/com/icici/imobile/pages/...` extending `BasePage`.
3. Add **test data** to `src/test/resources/testdata/` if needed.
4. Write a **feature file** in `src/test/resources/features/<area>/...feature` using your steps.
5. Add or extend **step definitions** in `src/test/java/com/icici/imobile/stepdefinitions/...`.

Run it:
```bash
mvn clean test -Pandroid,smoke -Dcucumber.filter.tags="@your_new_tag"
```

---

## Configuration overrides

Any property can be overridden at runtime:
```bash
mvn test -Dplatform=ios -Denv=uat -Dno.reset=true -Dappium.server.url=http://10.0.0.5:4723
```

Override priority (highest wins):
1. `-Dkey=value` (system properties)
2. `config/env/<env>.properties`
3. `config/<platform>.properties`
4. `config/config.properties`

---

## License

Released under the MIT License — see `LICENSE`.

---

## Contributors

QA Engineering Team — ICICI iMobile.
