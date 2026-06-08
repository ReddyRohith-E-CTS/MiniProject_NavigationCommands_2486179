package com.selenium.miniproject;

import java.io.File;
import java.io.FileInputStream;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.io.FileHandler;
import org.openqa.selenium.support.ui.*;
import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;

public class NavigationCommandsTest {

    WebDriver driver;
    WebDriverWait wait;
    Properties prop;
    SoftAssert softAssert;
    boolean orangeHrmOpened = false;
    boolean contactSalesOpened = false;

    @BeforeTest
    @Parameters("browser")
    public void setUp(@Optional String browser) throws Exception {

        // Load properties file
        prop = new Properties();
        try (FileInputStream fis = new FileInputStream("src/test/resources/config.properties")) {
            prop.load(fis);
        }

        String selectedBrowser = (browser != null && !browser.isBlank())
                ? browser
                : prop.getProperty("browser", "chrome");

        // Browser setup - Windows
        if (selectedBrowser.equalsIgnoreCase("chrome")) {
            driver = new ChromeDriver();
        } else if (selectedBrowser.equalsIgnoreCase("firefox")) {
            driver = new FirefoxDriver();
        } else if (selectedBrowser.equalsIgnoreCase("edge")) {
            driver = new EdgeDriver();
        } else {
            throw new Exception("Unsupported browser: " + selectedBrowser);
        }

        driver.manage().window().maximize();

        // Implicit wait setup - NoSuchElementException
        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(Integer.parseInt(prop.getProperty("timeoutSeconds"))));

        // Page load timeout setup - PageLoadTimeoutException
        driver.manage().timeouts().pageLoadTimeout(
                Duration.ofSeconds(Integer.parseInt(prop.getProperty("timeoutSeconds"))));

        // Clear cookies to ensure a clean session
        driver.manage().deleteAllCookies();

        // SoftAssert
        softAssert = new SoftAssert();

        // Explicit wait setup - NullPointerException for wait object
        wait = new WebDriverWait(driver, Duration.ofSeconds(Integer.parseInt(prop.getProperty("timeoutSeconds"))));
    }

    @Test(priority = 1, description = "Open Google and verify that the page loaded correctly.")
    public void launchGoogle() {

        // 1. Launch Google
        driver.get(prop.getProperty("baseUrl"));
        softAssert.assertFalse(driver.getCurrentUrl().contains("/sorry"),
                "Google blocked automation traffic with CAPTCHA page");

        softAssert.assertAll();
    }

    @Test(priority = 2, dependsOnMethods = {"launchGoogle"}, description = "Open Demo OrangeHRM from Google and confirm the site opened.")
    public void navigateToDemoOrangeHrm() {

        // 2. Navigate to OrangeHRM site
        driver.navigate().to(prop.getProperty("demoOrangeHrmUrl"));
        wait.until(ExpectedConditions.or(
                ExpectedConditions.titleContains("OrangeHRM"),
                ExpectedConditions.urlContains("opensource-demo.orangehrmlive.com")));

        orangeHrmOpened = true;

        softAssert.assertTrue(driver.getCurrentUrl().contains("opensource-demo.orangehrmlive.com"),
                "OrangeHRM site was not opened");
        softAssert.assertAll();
    }

    @Test(priority = 3, dependsOnMethods = {"navigateToDemoOrangeHrm"}, description = "Check back and forward navigation in the browser.")
    public void verifyBackAndForwardNavigation() {

        softAssert.assertTrue(orangeHrmOpened, "OrangeHRM must be opened before navigation checks");

        // 3. Backward navigation (to baseUrl)
        driver.navigate().back();
        softAssert.assertTrue(driver.getCurrentUrl().contains("google.")
                || driver.getCurrentUrl().startsWith(prop.getProperty("baseUrl")),
                "Backward navigation failed");

        // 4. Forward navigation (to OrangeHRM)
        driver.navigate().forward();
        wait.until(ExpectedConditions.urlContains("opensource-demo.orangehrmlive.com"));
        softAssert.assertTrue(driver.getCurrentUrl().contains("opensource-demo.orangehrmlive.com"),
                "Forward navigation failed");

        softAssert.assertAll();
    }

    @Test(priority = 4, description = "Open the Contact Sales page in OrangeHRM website.")
    public void openContactSalesForm() {

        // 5. Open OrangeHRM site
        driver.get(prop.getProperty("orangeHrmUrl"));
        wait.until(ExpectedConditions.titleContains("OrangeHRM"));

        // 6. Click CONTACT SALES
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("a[href='/contact-sales']"))).click();

        contactSalesOpened = true;

        softAssert.assertTrue(driver.getCurrentUrl().contains("contact-sales")
                || driver.getPageSource().contains("Contact Sales"),
                "Contact Sales page was not opened");

        softAssert.assertAll();
    }

    @Test(priority = 5, dependsOnMethods = {"openContactSalesForm"}, description = "Fill the Contact Sales form and handle the manual CAPTCHA step.")
    public void fillContactSalesFormAndHandleCaptcha() throws Exception {

        softAssert.assertTrue(contactSalesOpened, "Contact Sales form must be opened before filling it");

        // 7. Fill Contact Sales form
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("Form_getForm_FullName")))
                .sendKeys(prop.getProperty("fullName"));

        driver.findElement(By.id("Form_getForm_Email"))
                .sendKeys(prop.getProperty("businessEmail"));

        driver.findElement(By.id("Form_getForm_Contact"))
                .sendKeys(prop.getProperty("phoneNumber"));

        new Select(driver.findElement(By.id("Form_getForm_Country")))
                .selectByVisibleText(prop.getProperty("country"));

        driver.findElement(By.id("Form_getForm_CompanyName"))
                .sendKeys(prop.getProperty("companyName"));

        driver.findElement(By.id("Form_getForm_JobTitle"))
                .sendKeys(prop.getProperty("jobTitle"));

        new Select(driver.findElement(By.id("Form_getForm_NoOfEmployees")))
                .selectByVisibleText(prop.getProperty("employees"));

        takeScreenshot("BeforeEmptyCommentSubmit");

        System.out.println("Please verify CAPTCHA manually and submit with empty Comment field.");
        submitFormAfterCaptchaVerification();

        WebElement commentField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("Form_getForm_Comment")));

        String validationMessage = showValidationPopupAndCapture(commentField, "EmptyCommentValidationPopup");
        softAssert.assertTrue(validationMessage.toLowerCase().contains("fill out this field")
                || !validationMessage.isBlank(),
                "Expected required-field validation message for empty Comment");

        commentField.sendKeys(prop.getProperty("messageText"));
        takeScreenshot("BeforeValidFormSubmit");

        System.out.println("Please verify CAPTCHA manually (if required) and submit valid form data.");
        submitFormAfterCaptchaVerification();

        if (waitForSubmissionConfirmation("manualPauseSeconds")) {
            System.out.println("Submission confirmation detected.");
            takeScreenshot("AfterSuccessfulSubmission");
        } else {
            System.out.println("No stable confirmation message was detected within the wait time.");
            takeScreenshot("AfterValidSubmitAttempt");
        }

        softAssert.assertAll();
    }

    private String showValidationPopupAndCapture(WebElement field, String screenshotName) throws Exception {
        ((JavascriptExecutor) driver).executeScript("arguments[0].reportValidity();", field);
        takeScreenshot(screenshotName);
        Object message = ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].validationMessage;", field);
        return message == null ? "" : message.toString().trim();
    }

    public void takeScreenshot(String name) throws Exception {

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));

        File screenshotDir = new File("screenshots");
        if (!screenshotDir.exists() && !screenshotDir.mkdirs()) {
            throw new Exception("Unable to create screenshot directory: " + screenshotDir.getAbsolutePath());
        }

        File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        File dest = new File(screenshotDir, name + "_" + timestamp + ".png");
        // FileUtils.copyFile(src, dest); // Using Apache Commons IO
        FileHandler.copy(src, dest);
    }

    /**
     * Wait for CAPTCHA checkbox to be clicked and verified, then click the submit
     * button.
     * This method uses explicit WebDriverWait to handle reCAPTCHA
     * verification
     * for both form submission scenarios (with and without message).
     * 
     * CAPTCHA Verification Strategy:
     * 1. Wait for reCAPTCHA element to be present on the page
     * 2. Wait for reCAPTCHA checkbox to be marked as checked (aria-checked='true')
     * 3. Wait for the specific submit button (id: Form_getForm_action_submitForm)
     * to be clickable
     * 4. Click the submit button only after CAPTCHA verification is confirmed
     */
    private void submitFormAfterCaptchaVerification() {

        long timeoutSeconds = Long.parseLong(prop.getProperty("captchaTimeoutSeconds",
                prop.getProperty("manualPauseSeconds", "180")));

        try {
            System.out.println("Starting CAPTCHA verification process...");

            // Create explicit wait with specified timeout
            WebDriverWait explicitWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));

            // Step 1: Wait for reCAPTCHA Element to be Present
            System.out.println("Waiting for reCAPTCHA element to load...");
            explicitWait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector("div.g-recaptcha")));
            System.out.println("reCAPTCHA element found on the page");

            // Step 2: Explicit Wait for CAPTCHA Verification Token
            // Monitor hidden g-recaptcha-response value using JavaScript until non-empty
            System.out.println("Waiting for user to complete CAPTCHA verification...");
            explicitWait.until(d -> {
                try {
                    Object captchaResponse = ((JavascriptExecutor) d).executeScript(
                            "var el=document.getElementById('g-recaptcha-response');"
                                    + "return el ? el.value : '';\n");
                    boolean verified = captchaResponse != null
                            && !captchaResponse.toString().trim().isEmpty();
                    if (verified) {
                        System.out.println("reCAPTCHA token detected");
                    }
                    return verified;
                } catch (Exception ex) {
                    return false;
                }
            });

            System.out.println("CAPTCHA verification completed. Waiting for submit button...");

            // Step 3: Explicit Wait for Submit Button to be Clickable
            // Uses standard ExpectedConditions.elementToBeClickable with WebDriverWait
            WebElement submitButton = explicitWait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.id("Form_getForm_action_submitForm")));

            System.out.println("Submit button is now visible and clickable");

            // Step 4: Click the Submit Button
            submitButton.click();
            System.out.println("Submit button clicked successfully");

        } catch (TimeoutException e) {
            System.out.println("Timeout: CAPTCHA verification did not complete within " +
                    timeoutSeconds + " seconds");
            System.out.println("Please complete the reCAPTCHA manually and try again");
        } catch (NoSuchElementException e) {
            System.out.println("Error: Required element not found - " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error during CAPTCHA verification: " +
                    e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }

    private boolean waitForSubmissionConfirmation(String timeoutProperty) {

        long timeoutSeconds = Long.parseLong(prop.getProperty(timeoutProperty, "15"));

        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                    .until(d -> d.getPageSource().contains("Thank")
                            || d.getCurrentUrl().toLowerCase().contains("thank")
                            || d.getCurrentUrl().toLowerCase().contains("success"));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    @AfterTest
    public void tearDown() {
        if (driver != null) {
            driver.manage().deleteAllCookies();
            driver.quit();
        }
    }
}