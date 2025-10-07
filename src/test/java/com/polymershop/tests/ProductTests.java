//package com.polymershop.tests;
//import com.polymershop.data.TestDataProvider;
//import com.polymershop.managers.DriverManager;
//import com.polymershop.pages.HomePage;
//import com.polymershop.pages.ProductDetailPage;
//import com.polymershop.pages.ProductListingPage;
//import com.polymershop.utils.ConfigReader;
//import org.testng.Assert;
//import org.testng.annotations.AfterMethod;
//import org.testng.annotations.BeforeMethod;
//import org.testng.annotations.Test;
//import java.util.Map;
//public class ProductTests {
//	private HomePage homePage;
//	private ProductListingPage productListingPage;
//	private ProductDetailPage productDetailPage;
//	private ConfigReader configReader;
//	@BeforeMethod
//	public void setup() {
//		configReader = ConfigReader.getInstance();
//		DriverManager.initializeDriver();
//		homePage = new HomePage(DriverManager.getDriver());
//		homePage.navigateToHomePage(configReader.getProperty("base.url"));
//	}
//	@Test(description = "Verify product listing page loads successfully")
//	public void testProductListingPageLoads() {
//		productListingPage = homePage.navigateToMensOuterwear();
//		Assert.assertTrue(productListingPage.isProductListingPageLoaded(), "Product listing page did not load successfully");
//		Assert.assertEquals(productListingPage.getCategoryTitle(), "Men's Outerwear", "Category title is incorrect");
//	}
//	@Test(description = "Verify product detail page loads successfully")
//	public void testProductDetailPageLoads() {
//		productListingPage = homePage.navigateToMensOuterwear();
//		productDetailPage = productListingPage.selectProduct(0);
//		Assert.assertTrue(productDetailPage.isProductDetailPageLoaded(), "Product detail page did not load successfully");
//		Assert.assertTrue(productDetailPage.isProductImageDisplayed(), "Product image is not displayed");
//	}
//	@Test(dataProvider = "productData", dataProviderClass = TestDataProvider.class,
//			description = "Verify product details match expected values")
//	public void testProductDetails(Map testData) {
//		String category = (String) testData.get("Category");
//		int productIndex = Integer.parseInt((String) testData.get("ProductIndex"));
//		String expectedTitle = (String) testData.get("ExpectedTitle");
//
//		switch (category.toLowerCase()) {
//		case "mens_outerwear":
//			productListingPage = homePage.navigateToMensOuterwear();
//			break;
//		case "ladies_outerwear":
//			productListingPage = homePage.navigateToLadiesOuterwear();
//			break;
//		case "mens_tshirts":
//			productListingPage = homePage.navigateToMensTshirts();
//			break;
//		case "ladies_tshirts":
//			productListingPage = homePage.navigateToLadiesTshirts();
//			break;
//		default:
//			throw new IllegalArgumentException("Invalid category: " + category);
//		}
//
//		productDetailPage = productListingPage.selectProduct(productIndex);
//		Assert.assertEquals(productDetailPage.getProductTitle(), expectedTitle, 
//				"Product title does not match expected value");
//	}
//	@Test(description = "Verify product sorting functionality")
//	public void testProductSorting() {
//		productListingPage = homePage.navigateToMensOuterwear();
//		int initialCount = productListingPage.getProductCount();
//		productListingPage.sortProductsBy("Price (highest to lowest)");
//
//		// Verify the product count remains the same after sorting
//		Assert.assertEquals(productListingPage.getProductCount(), initialCount, 
//				"Product count changed after sorting");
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
import com.polymershop.utils.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.*;
import java.util.List;

public class ProductTests {
    private WebDriver driver;
    private HomePage homePage;
    private ProductListingPage listingPage;

    @BeforeMethod
    public void setup() {
        driver = DriverManager.getDriver();
        driver.get(ConfigReader.getProperty("url"));
        homePage = new HomePage(driver);
        listingPage = new ProductListingPage(driver);
    }

    @Test(priority = 1)
    public void verifyProductGridDisplay() {
        homePage.navigateToMenCategory();
        // Wait for navigation
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        int productCount = listingPage.getProductCount();
        Assert.assertTrue(productCount > 0, 
            "Product grid should display items. Found: " + productCount);
    }

    @Test(priority = 2)
    public void verifyMensOuterwearCategory() {
        homePage.navigateToMenCategory();
        String categoryTitle = listingPage.getCategoryTitle();
        Assert.assertEquals(categoryTitle, "Men's Outerwear", 
            "Category title should match");
    }

    @Test(priority = 3)
    public void verifyLadiesOuterwearCategory() {
        homePage.navigateToWomenCategory();
        String categoryTitle = listingPage.getCategoryTitle();
        Assert.assertEquals(categoryTitle, "Ladies Outerwear", 
            "Category title should match");
    }

    @Test(priority = 4)
    public void verifyProductTitlesNotEmpty() {
        homePage.navigateToMenCategory();
        // Wait for navigation
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        List<String> productTitles = listingPage.getProductTitles();
        Assert.assertFalse(productTitles.isEmpty(), 
            "Product titles list should not be empty");
        System.out.println("Found " + productTitles.size() + " product titles");
    }

    @Test(priority = 5)
    public void verifyProductSelection() {
        homePage.navigateToMenCategory();
        // Wait for navigation
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        int count = listingPage.getProductCount();
        Assert.assertTrue(count > 0, "Products should be available");
        
        if (count > 0) {
            listingPage.selectProduct(0);
            Assert.assertTrue(listingPage.waitForUrlContains("/detail"), 
                "Should navigate to product detail page");
        }
    }
}