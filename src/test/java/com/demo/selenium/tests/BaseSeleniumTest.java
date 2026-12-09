package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

public abstract class BaseSeleniumTest {
    protected static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:6060");
    private static final String REPORT_DIR = "target/extent-reports";
    private static final String SCREENSHOT_DIR = REPORT_DIR + "/screenshots";

    private static ExtentReports extent;
    protected WebDriver driver;
    protected ExtentTest extentTest;

    @RegisterExtension
    TestWatcher watcher = new TestWatcher() {
        @Override
        public void testSuccessful(ExtensionContext context) {
            if (extentTest != null) {
                String path = captureScreenshot(context.getRequiredTestMethod().getName() + "_pass");
                if (path != null) {
                    extentTest.pass("Test passed", MediaEntityBuilder.createScreenCaptureFromPath(path).build());
                } else {
                    extentTest.pass("Test passed");
                }
            }
            quitDriver();
        }

        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            if (extentTest != null) {
                String path = captureScreenshot(context.getRequiredTestMethod().getName() + "_fail");
                if (path != null) {
                    extentTest.fail(cause, MediaEntityBuilder.createScreenCaptureFromPath(path).build());
                } else {
                    extentTest.fail(cause);
                }
            }
            quitDriver();
        }
    };

    @BeforeAll
    static void initExtentReport() {
        if (extent == null) {
            new File(SCREENSHOT_DIR).mkdirs();
            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_DIR + "/selenium-report.html");
            spark.config().setDocumentTitle("Mini Shop - Selenium E2E Report");
            spark.config().setReportName("Selenium WebDriver UI Test Results");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Base URL", BASE_URL);
        }
    }

    @AfterAll
    static void flushExtentReport() {
        if (extent != null) {
            extent.flush();
        }
    }

    @BeforeEach
    void setUpDriver(TestInfo testInfo) {
        extentTest = extent.createTest(testInfo.getDisplayName());
        ChromeOptions options = new ChromeOptions();
        if (!"false".equalsIgnoreCase(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1366,900");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
    }

    @AfterEach
    void ensureDriverClosed() {
        // Driver is quit inside TestWatcher after screenshot capture
    }

    protected String captureScreenshot(String name) {
        if (driver == null) {
            return null;
        }
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String fileName = name.replaceAll("[^a-zA-Z0-9_-]", "_") + "_" + System.currentTimeMillis() + ".png";
            Path dest = Paths.get(SCREENSHOT_DIR, fileName);
            Files.copy(src.toPath(), dest);
            return "screenshots/" + fileName;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
