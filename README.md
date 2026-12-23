# Tatva Connect UI automation

This project uses Selenium WebDriver, Java 17 or newer, Maven, and TestNG.

## Project layout

- `src/test/java/ai/withtatva/connect/base/` — browser lifecycle and configuration.
- `src/test/java/ai/withtatva/connect/pages/` — page objects (`BasePage` for shared browser helpers; one class per application page/flow).
- `src/test/java/ai/withtatva/connect/tests/` — TestNG test scenarios.
- `src/test/resources/config.properties` — non-secret defaults such as the base URL and timeouts.

## Login and credentials

The current tests open the configured base URL and exercise the public home page. There is no login page object or credential configuration in this project, so credentials are not needed for the current tests.

Add `LoginPage.java` under `src/test/java/ai/withtatva/connect/pages/` only when a tested application flow actually presents a login page. Put its locators and login actions there. Add a corresponding login test under `src/test/java/ai/withtatva/connect/tests/` when there is a suitable test account and an agreed login scenario.

Do not put real usernames or passwords in `config.properties` or commit them. If authenticated tests are introduced, load credentials from environment variables or pass them as protected CI secrets, then expose them to the test process without storing them in source control.

## Run

Install Java 17 or newer, Maven, and Google Chrome, then run:

```sh
mvn test
```

Run Chrome headlessly with:

```sh
mvn test -Dheadless=true
```

`base.url`, `headless`, `timeout.seconds`, and `first.load.seconds` can be overridden with Java system properties, for example `mvn test -Dbase.url=https://devconnect.withtatva.ai/ -Dheadless=true`.
