# QTrip QA Automation – Selenium + TestNG

End-to-end test automation framework for **QTrip**, a travel/adventure booking website – **UI tests** with Java, Selenium WebDriver, TestNG, Apache POI and Extent Reports, plus **API tests** with Rest Assured.

**Result: 4 test cases × 3 data sets = 12/12 passing**, with a single HTML Extent report (screenshots attached) per run.

## Test cases

| # | Flow | TestNG group | What it verifies |
|---|---|---|---|
| 01 | Register → Login → Logout | Login Flow | A new user (unique `UUID` username) can register, log in and log out |
| 02 | Search & filters | Search and Filter flow | "No City found" for an unknown city, autocomplete for a valid one, duration + category filter counts, and full count after clearing filters |
| 03 | Booking & cancellation | Booking and Cancellation Flow | Book an adventure, find the transaction on the Reservations page, cancel it and confirm it is gone after refresh |
| 04 | Booking history | Reliability Flow | Book 3 different adventures and verify all 3 appear in the booking history |

Each test runs once per row of its Excel sheet (`@DataProvider`), with `priority` 1–4 and a `description`.

## API tests (Rest Assured)

Package `qtriptest.APITests`, TestNG group **`API Tests`**, backend `https://qtrip-backend.labs.crio.do/api/v1`. **4/4 passing.**

| Test | Type | What it verifies |
|---|---|---|
| `testCase_API_01` | Positive | Register a unique user (201), log in (201), response has `success = true`, `token` and user `id` |
| `testCase_API_02` | Positive | `GET /cities?q=beng` → 200, exactly 1 result, description contains "100+ Places", **JSON schema validation** (`jsonSchemas/TestCase_02_Schema.json`) |
| `testCase_API_03` | E2E | Register + login → `POST /reservations/new` with Bearer token (200) → `GET /reservations` contains the new booking |
| `testCase_API_04` | Negative | Registering the same email twice → 400 with `"Email already exists"` |

`ApiBase` holds the base URI and reusable `register` / `login` helpers; every run uses a UUID-based email, so tests are repeatable. Bookings use a future date (the API rejects past dates).

Run only the API tests:

```bash
./gradlew test --tests 'qtriptest.APITests.*'
```

## Framework design

| Concept | How it is used |
|---|---|
| **Page Object Model + Page Factory** | `HomePage`, `RegisterPage`, `LoginPage`, `AdventurePage`, `AdventureDetailsPage`, `HistoryPage` – locators via `@FindBy` |
| **Singleton WebDriver** | `DriverSingleton` – one `RemoteWebDriver` session shared by all tests, quit once in `@AfterSuite` |
| **Wrapper methods** | `SeleniumWrapper` – `click` (exists check + scroll into view), `sendKeys` (clear first), `navigate` (only if URL differs), `findElementWithRetry` (up to 3 retries); all page classes use these instead of raw Selenium calls |
| **Data-driven testing** | `DP` reads `DatasetsforQTrip.xlsx` with Apache POI – sheet name = test method name |
| **Extent Reports** | `ReportSingleton` (one report for the whole suite) + `ReportListener` (TestNG `ITestListener`): logs every iteration, attaches the final-page screenshot, and the error + screenshot on failure |
| **Report customization** | `extent_customization_configs.xml` – title *QTrip Regression Suite*, report name *Regression test for QTrip*, standard theme |
| **Waits** | `Waits.until(...)` polling helper, independent of Selenium version |

### Handling real-world issues
- **Past booking dates** – QTrip rejects past dates ("Can't book for a past date!"). If the Excel date has already passed, `AdventureDetailsPage` shifts it to the same day/month in the next future year, so the suite keeps working over time.
- **Booking failures** surface QTrip's own alert message in the assertion, instead of a generic timeout.
- **`<input type=date>`** is set via JavaScript in ISO format, so it does not depend on the browser locale.

## Project structure

```
app/
├── extent_customization_configs.xml
└── src/test/java/qtriptest/
    ├── DriverSingleton.java   ReportSingleton.java   ReportListener.java
    ├── SeleniumWrapper.java   Waits.java              DP.java
    ├── testng.xml
    ├── pages/   HomePage, RegisterPage, LoginPage, AdventurePage,
    │            AdventureDetailsPage, HistoryPage
    ├── tests/   testCase_01 … testCase_04, TestCases (unit tests, disabled)
    └── APITests/ ApiBase, testCase_API_01 … testCase_API_04
```

## Running

```bash
./gradlew test
```

- The driver connects to a Selenium Grid at `http://localhost:8082/wd/hub` – change it in `DriverSingleton.java` for your own grid.
- Report: `app/reports/QTripReport.html` (screenshots in `app/reports/screenshots/`).
- Test data: `app/src/test/resources/DatasetsforQTrip.xlsx` – one sheet per test method, header in row 1, serial number in column A.

## Tech stack

Java · Selenium WebDriver 4 · TestNG 7 · Rest Assured 5 · JSON Schema Validator · Apache POI 5 · Extent Reports 2 · Gradle
