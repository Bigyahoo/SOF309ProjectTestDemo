package com.demo.testng;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;

public class ExtentTestNGListener implements ITestListener {
    private ExtentReports extent;
    private final ThreadLocal<ExtentTest> currentTest = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        new File("target/extent-reports").mkdirs();
        ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-reports/testng-report.html");
        spark.config().setDocumentTitle("Mini Shop - TestNG Servlet Report");
        spark.config().setReportName(context.getSuite().getName());
        extent = new ExtentReports();
        extent.attachReporter(spark);
    }

    @Override
    public void onTestStart(ITestResult result) {
        String desc = result.getMethod().getDescription();
        String name = (desc != null && !desc.isEmpty()) ? desc : result.getMethod().getMethodName();
        ExtentTest test = extent.createTest(name);
        test.assignCategory(result.getMethod().getGroups());
        currentTest.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        currentTest.get().pass("Passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        currentTest.get().fail(result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        currentTest.get().skip("Skipped");
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
        }
    }
}
