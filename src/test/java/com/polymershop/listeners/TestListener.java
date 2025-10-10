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
import com.polymershop.utils.ConfigReader;
import org.openqa.selenium.*;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TestListener implements ITestListener {

    private String screenshotsDir;   
    private String logsDir;          
    private String reportsDir;       

    private int total = 0;
    private int passed = 0;
    private int failed = 0;
    private int skipped = 0;

    @Override
    public void onStart(ITestContext context) {
              screenshotsDir = nz(ConfigReader.getProperty("screenshot.path"), "screenshots");
              logsDir        = nz(ConfigReader.getProperty("logs.path"),        "logs");
              reportsDir     = nz(ConfigReader.getProperty("reports.path"),     "test-output");


        cleanDir(screenshotsDir); 
        ensureDir(logsDir);
        ensureDir(reportsDir);

        log("Suite started: " + context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        log("Suite finished: " + context.getName());

       
        try {
            Path src = Path.of(context.getOutputDirectory());
            Path dest = Path.of(reportsDir);
            mirrorDirectory(src, dest);
            log("Reports available in: " + dest.toAbsolutePath());
        } catch (Exception e) {
            log("Could not mirror TestNG reports: " + e.getMessage());
        }

       
        double passAllPct = total == 0 ? 0.0 : (passed * 100.0 / total);
        int executed = passed + failed; // skipped not executed
        double passExecPct = executed == 0 ? 0.0 : (passed * 100.0 / executed);

        String summary = String.format(
                "Summary -> Total: %d | Passed: %d | Failed: %d | Skipped: %d | Pass%%(all): %.2f%% | Pass%%(executed): %.2f%%",
                total, passed, failed, skipped, passAllPct, passExecPct
        );
        log(summary);
    }

    @Override
    public void onTestStart(ITestResult result) {
        total++;
        log("Starting Test: " + result.getName() + " [thread=" + Thread.currentThread().getId() + "]");
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        passed++;
        log("Test Passed: " + result.getName());
       
    }

    @Override
    public void onTestFailure(ITestResult result) {
        failed++;
        log("Test Failed: " + result.getName() + " | reason: " + safeMsg(result.getThrowable()));
        takeScreenshot(result.getName(), "FAIL"); // ONLY failure screenshots
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        skipped++;
        log("Test Skipped: " + result.getName());
        
    }

    // ---------------- helpers ----------------

    private void takeScreenshot(String testName, String status) {
        WebDriver driver;
        try {
            driver = DriverManager.getDriver();
        } catch (IllegalStateException e) {
            log("Driver not initialized, skipping screenshot for: " + testName);
            return;
        }

        try {
            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String thread = "T" + Thread.currentThread().getId();
            File destFile = new File(screenshotsDir + File.separator
                    + testName + "_" + status + "_" + thread + "_" + ts + ".png");

            ensureDir(destFile.getParentFile().getPath());
            Files.copy(srcFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            log("Screenshot saved: " + destFile.getAbsolutePath());
        } catch (WebDriverException wde) {
            log("Could not capture screenshot: " + wde.getClass().getSimpleName());
        } catch (IOException ioe) {
            log("IO error saving screenshot: " + ioe.getMessage());
        } catch (Throwable t) {
            log("Unexpected screenshot error: " + t.getMessage());
        }
    }

    private void mirrorDirectory(Path src, Path dest) throws IOException {
        if (src == null || !Files.exists(src)) return;
        ensureDir(dest.toString());
        Files.walk(src).forEach(from -> {
            try {
                Path to = dest.resolve(src.relativize(from).toString());
                if (Files.isDirectory(from)) {
                    Files.createDirectories(to);
                } else {
                    Files.copy(from, to, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException ignored) {}
        });
    }

    private void cleanDir(String dir) {
        try {
            Path path = Path.of(dir);
            if (Files.exists(path)) {
                Files.walk(path)
                        .sorted((a, b) -> b.compareTo(a)) // files first
                        .forEach(p -> { try { Files.deleteIfExists(p); } catch (Exception ignored) {} });
            }
            Files.createDirectories(path);
        } catch (Exception ignored) {}
    }

    private void ensureDir(String dir) {
        try { Files.createDirectories(Path.of(dir)); } catch (Exception ignored) {}
    }

    private void log(String msg) {
        try {
            Path logFile = Path.of(logsDir, "execution.log");
            Files.createDirectories(logFile.getParent());
            String line = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    + "  " + msg + System.lineSeparator();
            Files.writeString(logFile, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {}
    }

    private String safeMsg(Throwable t) { return t == null ? "" : t.getMessage(); }
    private String nz(String v, String def) { return (v == null || v.isBlank()) ? def : v.trim(); }
}
