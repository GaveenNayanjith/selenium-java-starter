# Selenium Java Starter Framework

[![UI tests](../../actions/workflows/ui-tests.yml/badge.svg)](../../actions/workflows/ui-tests.yml)

A production-style UI test automation framework built with **Selenium 4, Java 17, TestNG, Page Objects and Allure**, with CI for **GitHub Actions** and **Jenkins**.

It runs a 48-test suite (42 UI tests plus 6 framework unit checks) against [Swag Labs](https://www.saucedemo.com), Sauce Labs' public demo shop for practising test automation. The same structure is what I set up for clients as a **Framework starter**: point it at your web app, replace the demo pages and tests, and you have a maintainable suite with reporting and CI from day one.

---

## What a client gets

| You get | Why it matters |
| --- | --- |
| Page Object Model with one class per page and a shared header component | Locator changes are a one-line fix in one place, not a hunt across tests |
| Explicit waits only, no `Thread.sleep`, implicit wait fixed at zero | The most common cause of flaky Selenium tests is removed by design |
| Thread-safe driver handling (`ThreadLocal`), fresh browser per test | Tests run in parallel and never leak cookies or cart state into each other |
| Config from properties, system properties or env vars | Same code runs locally, on any environment and in CI; secrets stay out of git |
| Allure report with steps, severity, features and environment info | Stakeholders can read results without reading code |
| Screenshot, URL and page source captured on every failure | Failures can be diagnosed from the report without re-running |
| Smoke and regression suites via TestNG groups | Fast gate on every pull request, full regression nightly |
| GitHub Actions workflow and Jenkinsfile | Works with the CI you already have |
| Local, Selenium Grid or cloud execution, Chrome, Firefox or Edge | One setting (`grid.url`, `browser`) switches where and on what tests run |
| Negative, boundary and data-driven tests as working examples | Your team has a pattern to copy, not just a happy-path demo |

## Test coverage in this demo

| Area | Tests |
| --- | --- |
| Authentication | Valid login, locked-out user, logout, dismissable errors, 11 data-driven invalid cases: empty fields, wrong password, unknown user, case sensitivity, trailing space, one-char-short password, 256-char username, SQL-injection style input |
| Access control | 5 protected pages redirect anonymous users with the right message; back button after logout does not re-enter |
| Product catalogue | All products and prices shown; default sort; all four sort orders verified by comparing values, not just order of clicks |
| Cart | Add and remove from catalogue and cart page, badge count, empty cart, cart persists across navigation, boundary: every product in the cart |
| Checkout | End-to-end order, subtotal/tax/total calculated and checked with `BigDecimal`, required-field validation (4 cases), boundary inputs (1 char, 100 chars, unicode and punctuation), cancel keeps cart |
| Framework | Config precedence and error messages, money parsing, locator slug logic (no browser needed) |

## Architecture

```
src/main/java/io/qastarter
├── config/        Config (layered lookup), BrowserType
├── driver/        DriverFactory (local/grid, browser options), DriverManager (ThreadLocal lifecycle)
├── pages/         BasePage (waits + helpers) and one page object per screen
│   └── components/  Header (cart badge, cart link, menu, logout)
├── model/         Customer test-data record
├── data/          Users, Products (test data in one place)
└── reporting/     Evidence (failure screenshot/URL/source), AllureEnvironment

src/test/java/io/qastarter
├── tests/         BaseTest (lifecycle) and feature test classes
├── config/        Framework unit checks
└── pages/

src/test/resources
├── config/        default.properties, local.properties (env overlay example)
└── suites/        regression.xml, smoke.xml (TestNG, parallel settings)
```

Flow of a test: `BaseTest` starts a browser for the current thread, the test talks only to page objects, page objects wait explicitly before every action, and `BaseTest` captures evidence on failure and always quits the browser.

## Running the tests

Requirements: JDK 17+, Maven 3.9+, and Chrome (or Firefox/Edge). Selenium Manager, bundled with Selenium 4, downloads the matching driver automatically.

```bash
# Full regression, headless Chrome, 4 parallel threads
mvn clean test

# Smoke suite only
mvn clean test -Dsuite=smoke

# Watch it run in a visible browser
mvn clean test -Dheadless=false

# Another browser, another environment, or a Selenium Grid
mvn clean test -Dbrowser=firefox
mvn clean test -Dbase.url=https://staging.example.com
mvn clean test -Dgrid.url=http://localhost:4444/wd/hub

# Open the Allure report
mvn allure:serve          # or: mvn allure:report  -> target/site/allure-maven-plugin/index.html
```

Failure screenshots are also saved to `target/screenshots/` so they are available without Allure.

## Configuration

Every key in `src/test/resources/config/default.properties` can be overridden, highest priority first:

1. JVM system property: `-Dbase.url=...`
2. Environment variable: `BASE_URL=...` (upper case, dots become underscores)
3. `config/<env>.properties`, chosen with `-Denv=<env>`
4. `config/default.properties`

| Key | Default | Purpose |
| --- | --- | --- |
| `base.url` | `https://www.saucedemo.com` | App under test |
| `browser` | `chrome` | `chrome`, `firefox` or `edge` |
| `headless` | `true` | Run without a visible window |
| `grid.url` | empty | Remote Grid or cloud hub; empty means local browser |
| `wait.explicit.seconds` | `10` | Maximum wait for any element condition |
| `wait.pageload.seconds` | `30` | Page load timeout |
| `browser.binary` | unset | Pin a specific browser executable |
| `test.password` | demo value | Inject real values from CI secrets as `TEST_PASSWORD` |

**Secrets.** The demo password is the public one printed on the demo site's own login page. For a real application, leave it out of the file and provide `TEST_PASSWORD` from GitHub Actions secrets or Jenkins credentials; both pipelines include the commented line to do this.

## Design decisions

- **TestNG over JUnit 5.** TestNG gives suite XML files for parallel settings, groups for smoke/regression, and parallel data providers out of the box, and it is still what most Selenium Java teams and job posts use. JUnit 5 would also work; the page objects and driver code do not depend on the runner.
- **`data-test` attributes as locators.** They exist for testing and do not change when styling changes. Where the app forces a different locator (the menu button), the reason is commented.
- **No automatic retries.** Retrying failed tests hides real flakiness and real bugs. The framework aims to make tests stable instead: explicit waits, no shared state, a fresh browser per test. If a client needs retries for a known-unstable environment, it is a small, visible addition rather than a default.
- **Fresh browser per test.** Costs a second or two per test but removes order-dependent failures. Parallel execution wins the time back.
- **Money as `BigDecimal`.** Totals and tax are compared exactly; `double` rounding errors are a classic source of false failures in fintech and e-commerce tests.
- **Screenshots in `@AfterMethod`, not a listener.** This guarantees the screenshot is taken before the browser is closed.
- **Fail fast on bad config.** A missing key or unknown browser stops the run with a message that says how to fix it.
- **Surefire pinned to 3.5.x.** Surefire 3.6+ runs TestNG on the JUnit Platform and no longer reads TestNG suite XML files.

## CI

**GitHub Actions** (`.github/workflows/ui-tests.yml`): smoke suite on every pull request, full regression on pushes to `main`, nightly at 01:00 UTC, and on demand with a choice of suite and base URL. The Allure report is uploaded as a build artifact, plus screenshots when something fails.

**Jenkins** (`Jenkinsfile`): parameterised declarative pipeline (suite, base URL, browser), nightly trigger, JUnit results, Allure report and archived screenshots. It expects JDK and Maven tools named `jdk17` and `maven3`, Chrome on the agent and the Allure Jenkins plugin.

## Adapting it to your application

1. Set `base.url` to your app.
2. Replace the classes in `pages/` with your screens, keeping `BasePage` and the wait helpers.
3. Replace the tests in `tests/`, tagging the critical paths with `groups = "smoke"`.
4. Put test accounts in config and secrets in CI, never in code.
5. Point `grid.url` at your Grid or cloud provider if you need more browsers or more parallelism.

## About the app under test

Swag Labs (saucedemo.com) is a demo store published by Sauce Labs for practising web test automation; its source is available under the MIT licence at [saucelabs/sample-app-web](https://github.com/saucelabs/sample-app-web). This project is not affiliated with Sauce Labs. Please keep runs to normal functional testing and do not use it for load testing.

## Licence

MIT, see [LICENSE](LICENSE).
