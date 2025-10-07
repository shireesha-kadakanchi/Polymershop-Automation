//package com.polymershop.managers;
//import io.github.bonigarcia.wdm.WebDriverManager;
//import org.openqa.selenium.WebDriver;
//import org.openqa.selenium.chrome.ChromeDriver;
//import org.openqa.selenium.chrome.ChromeOptions;
//import org.openqa.selenium.edge.EdgeDriver;
//import org.openqa.selenium.edge.EdgeOptions;
//import org.openqa.selenium.firefox.FirefoxDriver;
//import org.openqa.selenium.firefox.FirefoxOptions;
//import org.openqa.selenium.safari.SafariDriver;
//import org.openqa.selenium.safari.SafariOptions;
//import com.polymershop.utils.ConfigReader;
//import java.time.Duration;
//public class DriverManager {
//	private static ThreadLocal driver = new ThreadLocal<>();
//	private static ConfigReader configReader = ConfigReader.getInstance();
//
//	private DriverManager() {
//		// Private constructor to prevent instantiation
//	}
//
//	public static WebDriver getDriver() {
//		if (driver.get() == null) {
//			initializeDriver();
//		}
//		return (WebDriver) driver.get();
//	}
//
//	public static void initializeDriver() {
//		String browser = configReader.getProperty("browser", "chrome").toLowerCase();
//		boolean headless = configReader.getBooleanProperty("headless.mode");
//		int implicitWait = configReader.getIntProperty("implicit.wait");
//		int pageLoadTimeout = configReader.getIntProperty("page.load.timeout");
//
//		switch (browser) {
//		case "chrome":
//			WebDriverManager.chromedriver().setup();
//			ChromeOptions chromeOptions = new ChromeOptions();
//			if (headless) {
//				chromeOptions.addArguments("--headless");
//			}
//			chromeOptions.addArguments("--start-maximized");
//			chromeOptions.addArguments("--disable-notifications");
//			driver.set(new ChromeDriver(chromeOptions));
//			break;
//
//		case "firefox":
//			WebDriverManager.firefoxdriver().setup();
//			FirefoxOptions firefoxOptions = new FirefoxOptions();
//			if (headless) {
//				firefoxOptions.addArguments("--headless");
//			}
//			driver.set(new FirefoxDriver(firefoxOptions));
//			break;
//
//		case "edge":
//			WebDriverManager.edgedriver().setup();
//			EdgeOptions edgeOptions = new EdgeOptions();
//			if (headless) {
//				edgeOptions.addArguments("--headless");
//			}
//			driver.set(new EdgeDriver(edgeOptions));
//			break;
//
//		case "safari":
//			WebDriverManager.safaridriver().setup();
//			SafariOptions safariOptions = new SafariOptions();
//			driver.set(new SafariDriver(safariOptions));
//			break;
//
//		default:
//			throw new RuntimeException("Unsupported browser: " + browser);
//		}
//
//		// Configure timeouts
//		((WebDriver) driver.get()).manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
//		((WebDriver) driver.get()).manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));
//		((WebDriver) driver.get()).manage().window().maximize();
//	}
//
//	public static void quitDriver() {
//		if (driver.get() != null) {
//			((WebDriverManager) driver.get()).quit();
//			driver.remove();
//		}
//	}
//}
//package com.ps.automation.managers;
//
//import com.ps.automation.utils.ConfigReader;
//import io.github.bonigarcia.wdm.WebDriverManager;
//import org.openqa.selenium.WebDriver;
//import org.openqa.selenium.chrome.ChromeDriver;
//import org.openqa.selenium.firefox.FirefoxDriver;
//
//public class DriverManager {
//    private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();
//
//    public static WebDriver getDriver() {
//        if (driver.get() == null) {
//            String browser = ConfigReader.getProperty("browser");
//
//            if (browser.equalsIgnoreCase("chrome")) {
//                WebDriverManager.chromedriver().setup();
//                driver.set(new ChromeDriver());
//            } else if (browser.equalsIgnoreCase("firefox")) {
//                WebDriverManager.firefoxdriver().setup();
//                driver.set(new FirefoxDriver());
//            } else {
//                throw new IllegalArgumentException("Browser not supported: " + browser);
//            }
//
//            driver.get().manage().window().maximize();
//        }
//        return driver.get();
//    }
//
//    public static void quitDriver() {
//        if (driver.get() != null) {
//            driver.get().quit();
//            driver.remove();
//        }
//    }
//}
//
package com.polymershop.managers;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class DriverManager {

    private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    public static WebDriver getDriver() {
        if (driver.get() == null) {
            // Initialize WebDriver here (no external WebDriverFactory needed)
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--remote-allow-origins=*");
            driver.set(new ChromeDriver(options));
        }
        return driver.get();
    }

    public static void quitDriver() {
        if (driver.get() != null) {
            driver.get().quit();
            driver.remove();
        }
    }
}
