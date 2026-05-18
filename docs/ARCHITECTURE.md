# Architecture

This document explains the runtime architecture and design choices behind the
ICICI iMobile mobile automation framework.

## Layered View

```
+------------------------------------------------------------+
|                Feature files (Gherkin)                     |
|         src/test/resources/features/**/*.feature           |
+----------------------+-------------------------------------+
                       |
+----------------------v-------------------------------------+
|                Step Definitions  (Java)                    |
|          stepdefinitions/  +  hooks/  +  context/          |
+----------------------+-------------------------------------+
                       |
+----------------------v-------------------------------------+
|                       Page Objects                         |
|     pages/<area>/*Page  -- one class per screen            |
+----------------------+-------------------------------------+
                       |
+----------------------v-------------------------------------+
|                    Action helpers                          |
|  ElementActions  WaitActions  GestureActions  AppActions   |
+----------------------+-------------------------------------+
                       |
+----------------------v-------------------------------------+
|                     Driver layer                           |
|         DriverFactory  ->  DriverManager (ThreadLocal)     |
|         CapabilityBuilder (UiAutomator2 / XCUITest)        |
+----------------------+-------------------------------------+
                       |
+----------------------v-------------------------------------+
|                  Configuration layer                       |
|          ConfigManager  +  *.properties files              |
|  Locators: LocatorRepository  +  locators/*.json           |
+------------------------------------------------------------+
```

## Driver Lifecycle

```
@Before(order=0)  Hooks#startScenario  -> log scenario meta
@Before(order=1)  Hooks#initDriver     -> DriverFactory.initDriver()
                                          -> CapabilityBuilder.build()
                                          -> AndroidDriver / IOSDriver
                                          -> DriverManager.set(driver)

  ... step definitions use DriverManager.getDriver() ...

@After (order=1)  Hooks#captureArtifactsOnFailure
                   -> screenshot bytes -> Cucumber + Allure
                   -> page source     -> Allure
@After (order=0)  Hooks#endScenario    -> DriverFactory.quitDriver()
                                          -> DriverManager.unload()
```

## Why ThreadLocal driver?
Cucumber + TestNG can run scenarios in parallel. A `ThreadLocal<AppiumDriver>`
guarantees that each thread gets its own driver and there is no cross-talk.

## Why JSON locators?
- Same `LoginPage` class targets both Android & iOS.
- Devs/QAs without Java skills can update selectors.
- Locators can be regenerated/audited from Appium Inspector outputs.

## Cloud execution
`DriverFactory.buildServerUrl(...)` switches the Appium hub URL based on
`execution.mode`:

| Mode            | Hub URL                                                              |
|-----------------|----------------------------------------------------------------------|
| `local`         | `appium.server.url` (default `http://127.0.0.1:4723`)                |
| `browserstack`  | `https://USER:KEY@hub-cloud.browserstack.com/wd/hub`                 |
| `saucelabs`     | `https://USER:KEY@ondemand.saucelabs.com:443/wd/hub`                 |

`CapabilityBuilder#applyCloudCapabilities` injects vendor-specific options
(`bstack:options`, `sauce:options`).

## Reporting flow
1. Cucumber emits events.
2. Plugins (`pretty`, `html`, `json`, `junit`, AllureCucumber7Jvm,
   ExtentCucumberAdapter) consume those events.
3. Hooks attach screenshots + page source on failure.
4. Allure binds attachments to scenario steps.

## Extension points
- **New page** — drop a JSON locator + page object class.
- **New screen-specific gesture** — add to `GestureActions` or compose in page.
- **New report** — add a Cucumber plugin in the runner's `plugin = { ... }`.
- **New test data source** — implement a method on `TestDataReader`.
