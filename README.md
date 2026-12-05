# QTrip QA Automation – Selenium + TestNG

Test automation framework for **QTrip**, a travel/adventure booking website, built with **Java, Selenium WebDriver, TestNG and Apache POI**.

## What it covers

**TestCase01 – User registration → login → logout** (data-driven, runs once per row of test data)

1. Open the QTrip home page and go to **Register**
2. Register a new user (username is made unique with a `UUID`, so reruns never hit "user already exists")
3. Log in with the newly created user and verify the **Logout** button is shown
4. Log out and verify the user is logged out

Result: **3/3 data sets passing** (`./gradlew test`).

## Framework design

| Concept | How it is used |
|---|---|
| **Page Object Model** | One class per page: `HomePage`, `RegisterPage`, `LoginPage` |
| **Page Factory** | Locators declared with `@FindBy`, initialised via `PageFactory.initElements` + `AjaxElementLocatorFactory` |
| **Singleton WebDriver** | `DriverSingleton` keeps exactly one `RemoteWebDriver` session for the whole run |
| **Data-driven testing** | `DP` reads `DatasetsforQTrip.xlsx` with Apache POI – the sheet named after the test method feeds the `@DataProvider` |
| **TestNG** | `@Test` with `description`, `priority`, `groups = "Login Flow"`, `dataProvider`; `@BeforeClass` / `@AfterClass` for driver setup and teardown |

## Project structure

```
app/src/test/java/qtriptest/
├── DriverSingleton.java      # single RemoteWebDriver instance
├── DP.java                   # Excel DataProvider (Apache POI)
├── pages/
│   ├── HomePage.java
│   ├── RegisterPage.java     # registerUser(name, password, confirmPassword, generateRandomUsername)
│   └── LoginPage.java
└── tests/
    ├── testCase_01.java      # TestCase01: register → login → logout
    └── TestCases.java        # unit tests for each page action (disabled by default)
```

## Running

```bash
./gradlew test
```

- The driver connects to a Selenium Grid at `http://localhost:8082/wd/hub` – change the URL in `DriverSingleton.java` for your own grid.
- Test data goes in `app/src/test/resources/DatasetsforQTrip.xlsx`: one sheet per test method (e.g. `TestCase01`), header in row 1, serial number in column A, then `username`, `password`.

## Tech stack

Java · Selenium WebDriver 4 · TestNG 7 · Apache POI 5 · Gradle
