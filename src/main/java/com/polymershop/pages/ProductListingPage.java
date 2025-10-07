//package com.polymershop.pages;
//import org.openqa.selenium.By;
//import org.openqa.selenium.WebDriver;
//import org.openqa.selenium.WebElement;
//import org.openqa.selenium.support.FindBy;
//import org.openqa.selenium.support.PageFactory;
//import org.openqa.selenium.support.ui.ExpectedConditions;
//import org.openqa.selenium.support.ui.WebDriverWait;
//import java.time.Duration;
//import java.util.List;
//public class ProductListingPage {
//	private WebDriver driver;
//	private WebDriverWait wait;
//
//	@FindBy(css = "shop-list")
//	private WebElement productList;
//
//	@FindBy(css = "shop-list shop-image")
//	private List productItems;
//
//	@FindBy(css = "shop-list h2")
//	private WebElement categoryTitle;
//
//	@FindBy(css = "shop-list .item-count")
//	private WebElement itemCount;
//
//	@FindBy(css = "shop-select")
//	private WebElement sortDropdown;
//
//	@FindBy(css = "paper-item")
//	private List<WebElement> sortOptions;
//
//	public ProductListingPage(WebDriver driver) {
//		this.driver = driver;
//		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
//		PageFactory.initElements(driver, this);
//	}
//
//	public boolean isProductListingPageLoaded() {
//		return wait.until(ExpectedConditions.visibilityOf(productList)).isDisplayed();
//	}
//
//	public String getCategoryTitle() {
//		wait.until(ExpectedConditions.visibilityOf(categoryTitle));
//		return categoryTitle.getText();
//	}
//
//	public int getProductCount() {
//		wait.until(ExpectedConditions.visibilityOf(itemCount));
//		String countText = itemCount.getText().replaceAll("[^0-9]", "");
//		return Integer.parseInt(countText);
//	}
//
//	public ProductDetailPage selectProduct(int index) {
//		if (index >= 0 && index < productItems.size()) {
//			wait.until(ExpectedConditions.elementToBeClickable((By) productItems.get(index)));
//			((WebElement) productItems.get(index)).click();
//			return new ProductDetailPage(driver);
//		}
//		throw new IndexOutOfBoundsException("Product index out of bounds");
//	}
//
//	public void sortProductsBy(String sortOption) {
//		wait.until(ExpectedConditions.elementToBeClickable(sortDropdown));
//		sortDropdown.click();
//
//		for (WebElement option : sortOptions) {
//			if (option.getText().equalsIgnoreCase(sortOption)) {
//				option.click();
//				break;
//			}
//		}
//
//		// Wait for the page to refresh with sorted items
//		try {
//			Thread.sleep(1000);
//		} catch (InterruptedException e) {
//			e.printStackTrace();
//		}
//	}
//	public int getProductItemsCount() {
//		return productItems.size();
//	}
//}


package com.polymershop.pages;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ProductListingPage extends BasePage {
    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;

    public ProductListingPage(WebDriver driver) {
        super(driver);
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.js = (JavascriptExecutor) driver;
    }

    private void sleep(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void scrollAndWait() {
        js.executeScript("window.scrollTo(0, document.body.scrollHeight)");
        sleep(3000);
    }

    private String getBaseScript() {
        return "let app = document.querySelector('shop-app');" +
               "if (!app?.shadowRoot) return null;" +
               "let list = app.shadowRoot.querySelector('shop-list');" +
               "if (!list?.shadowRoot) return null;" +
               "let root = list.shadowRoot;";
    }

    public int getProductCount() {
        try {
            scrollAndWait();
            Long count = (Long) js.executeScript(
                getBaseScript() +
                "let ul = root.querySelector('ul');" +
                "return ul ? ul.querySelectorAll('li').length : 0;");
            
            System.out.println("Found " + count + " products");
            return count != null ? count.intValue() : 0;
        } catch (Exception e) {
            System.out.println("Error getting product count: " + e.getMessage());
            return 0;
        }
    }

    public String getCategoryTitle() {
        try {
            String title = (String) js.executeScript(
                getBaseScript() +
                "let header = root.querySelector('header');" +
                "return header?.querySelector('h1')?.textContent.trim() || '';");
            
            System.out.println("Found category title: " + title);
            return title != null ? title : "";
        } catch (Exception e) {
            System.out.println("Error getting category title: " + e.getMessage());
            return "";
        }
    }
    
    public List getProductTitles() {
        try {
            scrollAndWait();
            
            @SuppressWarnings("unchecked")
            List titles = (List) js.executeScript(
                getBaseScript() +
                "let ul = root.querySelector('ul');" +
                "if (!ul) return [];" +
                "let titles = [];" +
                "ul.querySelectorAll('li').forEach(li => {" +
                "  let href = li.querySelector('a')?.getAttribute('href') || '';" +
                "  if (href) {" +
                "    let lastPart = href.split('/').pop();" +
                "    if (lastPart) titles.push(lastPart.replace(/_/g, ' ').replace(/-/g, ' '));" +
                "  }" +
                "});" +
                "return titles;");
            
            System.out.println("Extracted " + titles.size() + " product titles from href: " + titles);
            return titles != null ? titles : new ArrayList<>();
        } catch (Exception e) {
            System.out.println("Error getting product titles: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void selectProduct(int index) {
        try {
            scrollAndWait();
            
            Boolean clicked = (Boolean) js.executeScript(
                getBaseScript() +
                "let ul = root.querySelector('ul');" +
                "if (!ul) return false;" +
                "let items = ul.querySelectorAll('li');" +
                "if (arguments[0] >= items.length) return false;" +
                "let anchor = items[arguments[0]].querySelector('a');" +
                "if (anchor) { anchor.click(); return true; }" +
                "return false;", index);
            
            if (clicked == null || !clicked) {
                throw new RuntimeException("Failed to click product at index " + index);
            }
            
            System.out.println("Successfully clicked product at index " + index);
            sleep(2000);
        } catch (Exception e) {
            throw new RuntimeException("Failed to select product: " + e.getMessage());
        }
    }

    public boolean waitForUrlContains(String keyword) {
        try {
            return wait.until(ExpectedConditions.urlContains(keyword));
        } catch (Exception e) {
            System.out.println("URL does not contain: " + keyword);
            return false;
        }
    }
}