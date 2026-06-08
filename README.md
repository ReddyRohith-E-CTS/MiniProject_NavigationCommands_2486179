# MiniProject_NavigationCommands_2486179

## Overview

Implements the "Navigation Commands" case study: open Google, perform back/forward/refresh/navigation, then open OrangeHRM, fill the Contact Sales form (with manual CAPTCHA handling), take screenshots, and verify tab/window behavior.

## Implementation

- Test implementation: [`com.selenium.miniproject.NavigationCommandsTest`](src/test/java/com/selenium/miniproject/NavigationCommandsTest.java) — see [src/test/java/com/selenium/miniproject/NavigationCommandsTest.java](src/test/java/com/selenium/miniproject/NavigationCommandsTest.java).
- Configuration: [src/test/resources/config.properties](src/test/resources/config.properties) (also present in [target/test-classes/config.properties](target/test-classes/config.properties)).
- Test suite: [testng.xml](testng.xml).
- Build: [pom.xml](pom.xml).

## Key automated behaviors (mapped to problem statement)

- Launch browser, open Google and OrangeHRM, perform Back / Forward / Refresh via browser navigation — implemented in [`NavigationCommandsTest`](src/test/java/com/selenium/miniproject/NavigationCommandsTest.java).
- Form filling for Contact Sales (fields read from [config.properties](src/test/resources/config.properties)).
- Manual reCAPTCHA handling with explicit waits and screenshots saved to `screenshots/`.
- Window/tab close and verification, and clean teardown.

## Prerequisites

- Java 21 SDK
- Browser drivers accessible on PATH (ChromeDriver, EdgeDriver, etc.) matching installed browsers
- Maven

## Run tests

- From command line (runs TestNG suite):  
  mvn -Dsurefire.suiteXmlFiles=testng.xml test

- Or run the TestNG suite file directly from your IDE: [testng.xml](testng.xml).

## Run Commands

- **Run full test suite (TestNG via suite file):** `mvn -Dsurefire.suiteXmlFiles=testng.xml test`
- **Run all tests (default):** `mvn test`
- **Run a single test class by simple name:** `mvn -Dtest=NavigationCommandsTest test`
- **Run a single test class by fully-qualified name:** `mvn -Dtest=com.selenium.miniproject.NavigationCommandsTest test`
- **Run tests and pass browser/system properties (example):** `mvn -Dsurefire.suiteXmlFiles=testng.xml -Dbrowser=chrome test`
- **Run with debug output:** `mvn -X -Dsurefire.suiteXmlFiles=testng.xml test`
- **Run tests but don't fail build when no tests found:** `mvn -DfailIfNoTests=false test`
- **Run a single test method:** `mvn -Dtest=NavigationCommandsTest#testMethodName test`

Use the above commands from the project root (where `pom.xml` is located). Adjust `-Dbrowser` or other system properties if your tests read them from `config.properties` or system properties.

## Repository structure

Project layout (top-level):

```
pom.xml
README.md
testng.xml
src/
  main/
    java/
    resources/
  test/
    java/
      com/selenium/miniproject/NavigationCommandsTest.java
    resources/
      config.properties
target/
  classes/
  test-classes/
  surefire-reports/
    emailable-report.html
    index.html
screenshots/
```

See the `src/test/java` and `src/test/resources` folders for the test implementation and test data.

## Where to inspect results

- Screenshots: screenshots/ (created at runtime)
- Test reports: target/surefire-reports/ (emailable-report.html, index.html)

## Notes

- Edit test data or timeouts in [src/test/resources/config.properties](src/test/resources/config.properties).
- See [`NavigationCommandsTest`](src/test/java/com/selenium/miniproject/NavigationCommandsTest.java) for implementation details and explicit CAPTCHA handling logic.
