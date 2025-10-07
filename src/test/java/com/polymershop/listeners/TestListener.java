//package com.polymershop.listeners;
//import com.polymershop.managers.DriverManager;
//import org.apache.commons.io.FileUtils;
//import org.openqa.selenium.OutputType;
//import org.openqa.selenium.TakesScreenshot;
//import org.openqa.selenium.WebDriver;
//import org.testng.ITestContext;
//import org.testng.ITestListener;
//import org.testng.ITestResult;
//import java.io.File;
//import java.io.IOException;
//import java.text.SimpleDateFormat;
//import java.util.Date;
//public class TestListener implements ITestListener {
//	@Override
//	public void onTestStart(ITestResult result) {
//		System.out.println("Test Started: " + result.getName());
//	}
//
//	@Override
//	public void onTestSuccess(ITestResult result) {
//		System.out.println("Test Passed: " + result.getName());
//	}
//
//	@Override
//	public void onTestFailure(ITestResult result) {
//		System.out.println("Test Failed: " + result.getName());
//
//		// Take screenshot on failure
//		WebDriver driver = DriverManager.getDriver();
//		if (driver != null) {
//			String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
//			String testName = result.getName();
//			String screenshotName = testName + "_" + timestamp + ".png";
//
//			try {
//				TakesScreenshot ts = (TakesScreenshot) driver;
//				File source = ts.getScreenshotAs(OutputType.FILE);
//				File destination = new File("output/screenshots/" + screenshotName);
//				FileUtils.copyFile(source, destination);
//				System.out.println("Screenshot taken: " + destination.getAbsolutePath());
//			} catch (IOException e) {
//				e.printStackTrace();
//			}
//		}
//	}
//
//	@Override
//	public void onTestSkipped(ITestResult result) {
//		System.out.println("Test Skipped: " + result.getName());
//	}
//
//	@Override
//	public void onStart(ITestContext context) {
//		System.out.println("Test Suite Started: " + context.getName());
//
//		// Create directories for test outputs if they don't exist
//		new File("output/screenshots").mkdirs();
//		new File("output/logs").mkdirs();
//		new File("output/test-output").mkdirs();
//	}
//
//	@Override
//	public void onFinish(ITestContext context) {
//		System.out.println("Test Suite Finished: " + context.getName());
//		System.out.println("Passed Tests: " + context.getPassedTests().size());
//		System.out.println("Failed Tests: " + context.getFailedTests().size());
//		System.out.println("Skipped Tests: " + context.getSkippedTests().size());
//	}
//}

package com.polymershop.listeners;

import com.polymershop.managers.DriverManager;
import com.polymershop.utils.TestUtil;
import org.openqa.selenium.WebDriver;
import org.testng.*;

public class TestListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("✅ Starting Test: " + result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("🎉 Test Passed: " + result.getName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("❌ Test Failed: " + result.getName());
        WebDriver driver = DriverManager.getDriver();
        TestUtil.captureScreenshot(driver, result.getName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("⚠️ Test Skipped: " + result.getName());
    }

    @Override
    public void onStart(ITestContext context) {
        System.out.println("🚀 Test Suite Started: " + context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        System.out.println("🏁 Test Suite Finished: " + context.getName());
    }
}