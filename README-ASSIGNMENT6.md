## Assignment 6 – Data-Driven and Cross-Browser Automated Testing

**Primary website under test**: SauceDemo login page (`https://www.saucedemo.com/`)

### 1. Data-Driven Testing (DDT)

- **Excel file**: `src/test/resources/login-data.xlsx` (automatically created on first test run)
- **Sheet**: `LoginTests`
- **Test Cases**: 2 test cases (both use DDT):
  1. **TCLOGIN_001_validLogin** – Valid credentials → expects SUCCESS
  2. **TCLOGIN_002_invalidLogin** – Invalid password → expects ERROR

- **Excel Columns**:
  - `testCaseId` – Unique ID (e.g., `TCLOGIN_001_validLogin`)
  - `username` – Input username
  - `password` – Input password
  - `expectedResult` – `SUCCESS` or `ERROR`
  - `expectedError` – Expected error description (for documentation; assertion checks that an error is shown)

- **Code**:
  - Excel reading utility: `utils.ExcelUtil` (auto-generates Excel file if missing)
  - Data provider: `tests.LoginTests#loginData` (reads from Excel)
  - Test method: `tests.LoginTests#loginDDT` (single test method, runs for both cases via DDT)

The `loginDDT` test:
- Reads both test cases dynamically from the Excel sheet.
- Executes the same login flow with multiple data sets (2 cases).
- Uses TestNG assertions to compare actual vs expected outcome.
- Logs **PASSED/FAILED** per dataset via ExtentReports (`ExtentTestManager`).

### 2. Cross-Browser and Cloud Execution

- **Local browsers supported** (via `utils.DriverFactory`):
  - `chrome` (default)
  - `firefox`
  - `edge`

- **Cloud platform**: BrowserStack (RemoteWebDriver)
  - Mode controlled by system property: `-DrunMode=BROWSERSTACK`
  - Browser controlled by: `-Dbrowser=chrome|firefox|edge`
  - Required system properties:
    - `-Dbs.username=YOUR_USERNAME`
    - `-Dbs.accessKey=YOUR_ACCESS_KEY`
  - Optional overrides:
    - `-Dbs.os=Windows`
    - `-Dbs.osVersion=11`
    - `-Dbs.browserVersion=latest`

Driver creation logic:
- Implemented in `utils.DriverFactory#createDriver`.
- `base.BaseTest` uses TestNG `@Parameters({"browser"})` and `testng.xml` to pass the browser value; system properties can also override.

### 3. How to Run Tests

**Local (default Chrome)**:
```bash
mvn test
```

**Local Firefox**:
```bash
mvn test -Dbrowser=firefox
```

**Local Edge**:
```bash
mvn test -Dbrowser=edge
```

**BrowserStack – Chrome & any other browser**:
```bash
mvn test ^
  -DrunMode=BROWSERSTACK ^
  -Dbrowser=chrome ^
  -Dbs.username=YOUR_USERNAME ^
  -Dbs.accessKey=YOUR_ACCESS_KEY
```

Repeat with `-Dbrowser=firefox` (or other) to satisfy the "two different browsers" requirement.

### 4. Reports and Artifacts

- **Extent report**: `target/extent-report.html`
- **Screenshots**: `target/screenshots` (captured per test case ID, e.g. `TCLOGIN_001_validLogin.png`)
- **Execution logs**: `target/logs/test-execution.log`

For submission, you should export from BrowserStack:
- Screenshots
- Video recordings
- Execution logs or dashboard results

