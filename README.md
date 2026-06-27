# Selenium Java E2E Framework

Production-grade test automation framework built with **Selenium 4**, **Java 11**, and **TestNG** targeting the [OrangeHRM](https://opensource-demo.orangehrmlive.com) HR management demo.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 11 |
| Build tool | Maven |
| Browser automation | Selenium 4.27 |
| Driver management | WebDriverManager 5.x (zero config) |
| Test framework | TestNG 7.10 |
| Primary report | Allure Report |
| Secondary report | ExtentReports 5 (dark theme) |
| Logging | Log4j2 |
| Test data | Java Faker |
| Assertions | AssertJ (fluent) |
| Config | Owner (typed properties) |
| CI/CD | GitHub Actions |

---

## Project Structure

```
selenium-java-framework/
├── src/
│   ├── main/java/com/orangehrm/framework/
│   │   ├── base/
│   │   │   ├── DriverManager.java       # ThreadLocal WebDriver factory
│   │   │   ├── BasePage.java            # Shared page utilities
│   │   │   └── BaseTest.java            # TestNG lifecycle hooks
│   │   ├── config/
│   │   │   ├── ConfigReader.java        # Typed properties interface (Owner)
│   │   │   └── ConfigManager.java       # Thread-safe singleton accessor
│   │   ├── listeners/
│   │   │   ├── TestListener.java        # Screenshot on failure + Extent logging
│   │   │   └── ExtentReportManager.java # Thread-safe ExtentReports manager
│   │   ├── pages/
│   │   │   ├── LoginPage.java
│   │   │   ├── DashboardPage.java
│   │   │   ├── PimPage.java             # Employee list
│   │   │   ├── AddEmployeePage.java
│   │   │   ├── PersonalDetailsPage.java
│   │   │   ├── LeavePage.java
│   │   │   ├── RecruitmentPage.java
│   │   │   └── AddCandidatePage.java
│   │   └── utils/
│   │       ├── WaitUtils.java           # Explicit wait wrappers
│   │       ├── ScreenshotUtils.java     # PNG capture + file save
│   │       └── FakerUtils.java          # Random test data factory
│   └── test/
│       ├── java/com/orangehrm/tests/
│       │   ├── LoginTest.java           # 5 tests
│       │   ├── DashboardTest.java       # 6 tests
│       │   ├── EmployeeTest.java        # 6 tests
│       │   ├── LeaveTest.java           # 4 tests
│       │   └── RecruitmentTest.java     # 4 tests
│       └── resources/
│           ├── config.properties        # All configurable values
│           ├── log4j2.xml               # Console + rolling file log
│           ├── testng-regression.xml    # Full suite (parallel=classes)
│           └── testng-smoke.xml         # Smoke suite (sequential)
├── .github/workflows/selenium.yml       # CI pipeline
├── logs/                                # Runtime log files (gitignored)
├── screenshots/                         # Failure screenshots (gitignored)
├── reports/                             # ExtentReports HTML (gitignored)
└── pom.xml
```

---

## Prerequisites

| Requirement | Version |
|------------|---------|
| Java JDK | 11 or higher |
| Maven | 3.8+ |
| Chrome | Latest (auto-managed by WebDriverManager) |

---

## Quick Start

```bash
# 1. Clone
git clone https://github.com/sahookrushna391-source/selenium-java-framework.git
cd selenium-java-framework

# 2. Install dependencies
mvn dependency:resolve

# 3. Run smoke tests
mvn test -Psmoke

# 4. Run full regression suite
mvn test -Pregression

# 5. Generate and open Allure report
mvn allure:serve
```

---

## Configuration

All settings live in `src/test/resources/config.properties`:

```properties
base.url=https://opensource-demo.orangehrmlive.com
admin.username=Admin
admin.password=admin123
browser=chrome          # chrome | firefox | edge
headless=false          # true for CI
explicit.wait=20        # seconds
screenshot.on.failure=true
```

Override any property at runtime without editing the file:

```bash
mvn test -Psmoke -Dheadless=true -Dbrowser=firefox
```

---

## Running Tests

| Command | Description |
|---------|-------------|
| `mvn test -Psmoke` | Critical happy paths only |
| `mvn test -Pregression` | Full regression suite (3 parallel threads) |
| `mvn test -Psmoke -Dheadless=true` | Headless (for CI) |
| `mvn test -Dgroups=regression` | By TestNG group name |

---

## Reports

### Allure (primary)
```bash
mvn test -Pregression       # runs tests, writes allure-results/
mvn allure:report           # generates HTML into target/allure-report/
mvn allure:serve            # generates + opens live in browser
```

### ExtentReports (secondary)
Generated automatically at `reports/extent/ExtentReport_<timestamp>.html` — open in any browser.

### Failure Artifacts
On test failure, the framework automatically:
- Takes a full-page screenshot → `screenshots/<testName>_<timestamp>.png`
- Attaches the screenshot to the Allure report
- Attaches the screenshot to the ExtentReports entry
- Logs the full stack trace via Log4j2

---

## Design Principles

### 1. Page Object Model (POM)
Every application page has one dedicated class. Selectors never appear in test code.

```java
// Test — reads like a user story
loginPage.open()
         .loginAsAdmin()
         .expectDashboardLoaded();

// Page object — owns all selectors
@FindBy(name = "username")
private WebElement usernameInput;
```

### 2. Thread-safe WebDriver via ThreadLocal
Each test thread gets its own `WebDriver` instance. Safe for parallel execution.

```java
// DriverManager — one driver per thread
private static final ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();
```

### 3. Typed Configuration
Properties are read through a type-safe interface — no string keys scattered across the codebase.

```java
ConfigManager.getInstance().explicitWait()  // returns int, not String
ConfigManager.getInstance().headless()      // returns boolean, not String
```

### 4. Fluent API
Page methods return `this` (or the next page) to support method chaining:

```java
pimPage.clickAddEmployee()
       .fillEmployeeDetails(firstName, null, lastName)
       .save()
       .expectEmployeeName(firstName, lastName);
```

### 5. Allure `@Step` Annotations
Every page method is annotated with `@Step` so Allure reports show a clear, human-readable execution trace — no additional test-level step wrappers needed.

---

## CI/CD Pipeline

Three jobs defined in `.github/workflows/selenium.yml`:

```
push/PR
   │
   ▼
compile & validate (~30s)
   │
   ├─── smoke tests (PRs only, headless Chrome)
   │
   └─── regression suite (push to main, headless Chrome)
             └── upload Allure report + screenshots as artifacts
```

---

## Test Coverage

| Module | Test Class | Tests | Groups |
|--------|-----------|-------|--------|
| Login | `LoginTest` | 7 | smoke, regression |
| Dashboard | `DashboardTest` | 6 | smoke, regression |
| Employee (PIM) | `EmployeeTest` | 6 | smoke, regression |
| Leave | `LeaveTest` | 4 | smoke, regression |
| Recruitment | `RecruitmentTest` | 4 | smoke, regression |
| **Total** | | **27** | |
