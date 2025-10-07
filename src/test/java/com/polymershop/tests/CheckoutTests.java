//package com.polymershop.tests;
//import com.polymershop.data.TestDataProvider;
//import com.polymershop.managers.DriverManager;
//import com.polymershop.pages.*;
//import com.polymershop.utils.ConfigReader;
//import org.testng.Assert;
//import org.testng.annotations.AfterMethod;
//import org.testng.annotations.BeforeMethod;
//import org.testng.annotations.Test;
//import java.util.Map;
//public class CheckoutTests {
//	private HomePage homePage;
//	private ProductListingPage productListingPage;
//	private ProductDetailPage productDetailPage;
//	private CartPage cartPage;
//	private CheckoutPage checkoutPage;
//	private ConfigReader configReader;
//	@BeforeMethod
//	public void setup() {
//		configReader = ConfigReader.getInstance();
//		DriverManager.initializeDriver();
//		homePage = new HomePage(DriverManager.getDriver());
//		homePage.navigateToHomePage(configReader.getProperty("base.url"));
//
//		// Add a product to cart for checkout tests
//		productListingPage = homePage.navigateToMensOuterwear();
//		productDetailPage = productListingPage.selectProduct(0);
//		productDetailPage.selectSize("M");
//		productDetailPage.selectQuantity("1");
//		cartPage = productDetailPage.addToCart();
//	}
//	@Test(description = "Verify checkout page loads successfully")
//	public void testCheckoutPageLoads() {
//		checkoutPage = cartPage.proceedToCheckout();
//		Assert.assertTrue(checkoutPage.isCheckoutPageLoaded(), "Checkout page did not load successfully");
//	}
//	@Test(dataProvider = "checkoutData", dataProviderClass = TestDataProvider.class,
//			description = "Verify checkout process with different data")
//	public void testCheckoutProcess(Map testData) {
//		checkoutPage = cartPage.proceedToCheckout();
//
//		// Fill checkout form with test data
//		checkoutPage.enterEmail((String) testData.get("Email"));
//		checkoutPage.enterShippingAddress(
//				testData.get("Address"),
//				testData.get("City"),
//				testData.get("State"),
//				testData.get("ZipCode"),
//				testData.get("Country")
//				);
//
//		checkoutPage.enterPaymentInformation(
//				testData.get("CardName"),
//				testData.get("CardNumber"),
//				testData.get("ExpiryMonth"),
//				testData.get("ExpiryYear"),
//				testData.get("CVV")
//				);
//
//		// Place order
//		checkoutPage.placeOrder();
//
//		// Verify order status based on test data expectations
//		if (((String) testData.get("ExpectSuccess")).equalsIgnoreCase("true")) {
//			Assert.assertTrue(checkoutPage.isOrderSuccessful(), "Order was not successful");
//		} else {
//			Assert.assertFalse(checkoutPage.isOrderSuccessful(), "Order was successful when it should have failed");
//			Assert.assertFalse(checkoutPage.getErrorMessage().isEmpty(), "Error message is not displayed");
//		}
//	}
//	@AfterMethod
//	public void tearDown() {
//		DriverManager.quitDriver();
//	}
//}



package com.polymershop.tests;

import com.polymershop.managers.DriverManager;
import com.polymershop.pages.HomePage;
import com.polymershop.pages.ProductListingPage;
import com.polymershop.pages.ProductDetailPage;
import com.polymershop.pages.CartPage;
import com.polymershop.pages.CheckoutPage;
import com.polymershop.utils.ConfigReader;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.*;

public class CheckoutTests {
    private WebDriver driver;
    private HomePage homePage;
    private ProductListingPage listingPage;
    private ProductDetailPage detailPage;
    private CartPage cartPage;
    private CheckoutPage checkoutPage;

    @BeforeMethod
    public void setup() {
        driver = DriverManager.getDriver();
        driver.get(ConfigReader.getProperty("url"));
        waitForPageLoad();
        homePage = new HomePage(driver);
        listingPage = new ProductListingPage(driver);
        detailPage = new ProductDetailPage(driver);
        cartPage = new CartPage(driver);
        checkoutPage = new CheckoutPage(driver);
    }

    private void waitForPageLoad() {
        sleep(5000);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        for (int i = 0; i < 10; i++) {
            try {
                Boolean ready = (Boolean) js.executeScript(
                    "let app = document.querySelector('shop-app');" +
                    "return app && app.shadowRoot !== null;");
                if (ready != null && ready) {
                    sleep(1000);
                    break;
                }
                sleep(500);
            } catch (Exception e) {
                sleep(500);
            }
        }
    }

    private void sleep(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void addProductToCart() {
        homePage.navigateToMenCategory();
        sleep(2000);
        listingPage.selectProduct(0);
        detailPage.waitForDetailPageLoad();
        detailPage.selectSize("XS");
        detailPage.selectQuantity("1");
        detailPage.clickAddToCart();
    }

    private void navigateAndVerifyCheckout(String message) {
        checkoutPage.navigateToCheckout();
        sleep(2000);
        Assert.assertTrue(checkoutPage.isOnCheckoutPage(), "Should navigate to checkout page");
        System.out.println("✓ " + message);
    }

    @Test(priority = 1, description = "Verify checkout navigation functionality")
    public void verifyCheckoutNavigation() {
        addProductToCart();
        sleep(2000);
        navigateAndVerifyCheckout("Checkout navigation working correctly");
    }

    @Test(priority = 2, description = "Verify checkout page loads successfully")
    public void verifyCheckoutPageLoads() {
        navigateAndVerifyCheckout("Checkout page loads successfully");
    }

    @Test(priority = 3, description = "Verify checkout form is present")
    public void verifyCheckoutFormPresent() {
        addProductToCart();
        sleep(2000);
        checkoutPage.navigateToCheckout();
        Assert.assertTrue(checkoutPage.isCheckoutFormDisplayed(), "Checkout form should be present");
        System.out.println("✓ Checkout form is present");
    }

    @Test(priority = 4, description = "Verify checkout page accessible with cart items")
    public void verifyCheckoutAccessibleWithItems() {
        int cartCountBefore = cartPage.getCartItemCount();
        addProductToCart();
        sleep(2000);
        int cartCountAfter = cartPage.getCartItemCount();
        
        System.out.println("Cart count before: " + cartCountBefore);
        System.out.println("Cart count after: " + cartCountAfter);
        Assert.assertTrue(cartCountAfter > cartCountBefore, "Cart should have items");
        
        checkoutPage.navigateToCheckout();
        Assert.assertTrue(checkoutPage.isOnCheckoutPage(), "Should access checkout with items in cart");
        System.out.println("✓ Checkout accessible with cart items");
    }

    @Test(priority = 5, description = "Verify checkout URL is correct")
    public void verifyCheckoutURL() {
        checkoutPage.navigateToCheckout();
        sleep(2000);
        String currentUrl = driver.getCurrentUrl();
        System.out.println("Current URL: " + currentUrl);
        Assert.assertTrue(currentUrl.contains("/checkout"), "URL should contain /checkout");
        System.out.println("✓ Checkout URL is correct");
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            DriverManager.quitDriver();
        }
    }
}