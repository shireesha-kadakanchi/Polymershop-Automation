//package com.polymershop.pages;
//import org.openqa.selenium.WebDriver;
//import org.openqa.selenium.WebElement;
//import org.openqa.selenium.support.FindBy;
//import org.openqa.selenium.support.PageFactory;
//import org.openqa.selenium.support.ui.ExpectedConditions;
//import org.openqa.selenium.support.ui.WebDriverWait;
//import java.time.Duration;
//public class CheckoutPage {
//	private WebDriver driver;
//	private WebDriverWait wait;
//
//	@FindBy(css = "h1")
//	private WebElement checkoutTitle;
//
//	// Shipping Address Fields
//	@FindBy(css = "input#accountEmail")
//	private WebElement emailInput;
//
//	@FindBy(css = "input#shipAddress")
//	private WebElement addressInput;
//
//	@FindBy(css = "input#shipCity")
//	private WebElement cityInput;
//
//	@FindBy(css = "input#shipState")
//	private WebElement stateInput;
//
//	@FindBy(css = "input#shipZip")
//	private WebElement zipInput;
//
//	@FindBy(css = "input#shipCountry")
//	private WebElement countryInput;
//
//	// Payment Information Fields
//	@FindBy(css = "input#ccName")
//	private WebElement cardNameInput;
//
//	@FindBy(css = "input#ccNumber")
//	private WebElement cardNumberInput;
//
//	@FindBy(css = "input#ccExpMonth")
//	private WebElement expiryMonthInput;
//
//	@FindBy(css = "input#ccExpYear")
//	private WebElement expiryYearInput;
//
//	@FindBy(css = "input#ccCVV")
//	private WebElement cvvInput;
//
//	@FindBy(css = "shop-button.shop-button-primary")
//	private WebElement placeOrderButton;
//
//	@FindBy(css = ".order-success-message")
//	private WebElement orderSuccessMessage;
//
//	@FindBy(css = ".error-message")
//	private WebElement errorMessage;
//
//	public CheckoutPage(WebDriver driver) {
//		this.setDriver(driver);
//		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
//		PageFactory.initElements(driver, this);
//	}
//
//	public boolean isCheckoutPageLoaded() {
//		return wait.until(ExpectedConditions.visibilityOf(checkoutTitle)).isDisplayed();
//	}
//
//	public void enterEmail(String email) {
//		wait.until(ExpectedConditions.visibilityOf(emailInput));
//		emailInput.clear();
//		emailInput.sendKeys(email);
//	}
//
//	public void enterShippingAddress(Object object, Object object2, Object object3, Object object4, Object object5) {
//		wait.until(ExpectedConditions.visibilityOf(addressInput));
//		addressInput.clear();
//		addressInput.sendKeys((CharSequence[]) object);
//
//		cityInput.clear();
//		cityInput.sendKeys((CharSequence[]) object2);
//
//		stateInput.clear();
//		stateInput.sendKeys((CharSequence[]) object3);
//
//		zipInput.clear();
//		zipInput.sendKeys((CharSequence[]) object4);
//
//		countryInput.clear();
//		countryInput.sendKeys((CharSequence[]) object5);
//	}
//
//	public void enterPaymentInformation(Object object, Object object2, Object object3, Object object4, Object object5) {
//		wait.until(ExpectedConditions.visibilityOf(cardNameInput));
//		cardNameInput.clear();
//		cardNameInput.sendKeys((CharSequence[]) object);
//
//		cardNumberInput.clear();
//		cardNumberInput.sendKeys((CharSequence[]) object2);
//
//		expiryMonthInput.clear();
//		expiryMonthInput.sendKeys((CharSequence[]) object3);
//
//		expiryYearInput.clear();
//		expiryYearInput.sendKeys((CharSequence[]) object4);
//
//		cvvInput.clear();
//		cvvInput.sendKeys((CharSequence[]) object5);
//	}
//
//	public void placeOrder() {
//		wait.until(ExpectedConditions.elementToBeClickable(placeOrderButton));
//		placeOrderButton.click();
//	}
//
//	public boolean isOrderSuccessful() {
//		try {
//			return wait.until(ExpectedConditions.visibilityOf(orderSuccessMessage)).isDisplayed();
//		} catch (Exception e) {
//			return false;
//		}
//	}
//
//	public String getErrorMessage() {
//		try {
//			return wait.until(ExpectedConditions.visibilityOf(errorMessage)).getText();
//		} catch (Exception e) {
//			return "";
//		}
//	}
//
//	public WebDriver getDriver() {
//		return driver;
//	}
//
//	public void setDriver(WebDriver driver) {
//		this.driver = driver;
//	}
//}


package com.polymershop.pages;

import java.time.Duration;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CheckoutPage extends BasePage {
    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;

    public CheckoutPage(WebDriver driver) {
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

    private String getBaseScript() {
        return "let app = document.querySelector('shop-app');" +
               "if (!app?.shadowRoot) return null;";
    }

    public void navigateToCheckout() {
        try {
            js.executeScript("window.location.href = '/checkout';");
            sleep(2000);
            System.out.println("✓ Navigated to checkout page");
        } catch (Exception e) {
            throw new RuntimeException("Failed to navigate to checkout: " + e.getMessage());
        }
    }

    public boolean isCheckoutButtonDisplayed() {
        try {
            sleep(2000);
            Boolean displayed = (Boolean) js.executeScript(
                getBaseScript() +
                "let cartModal = app.shadowRoot.querySelector('shop-cart-modal');" +
                "if (cartModal?.shadowRoot) {" +
                "  let checkoutBtn = cartModal.shadowRoot.querySelector('a[href=\"/checkout\"], button');" +
                "  return checkoutBtn !== null;" +
                "}" +
                "return false;");
            
            return displayed != null && displayed;
        } catch (Exception e) {
            return false;
        }
    }

    public void clickCheckoutButton() {
        try {
            sleep(2000);
            Boolean clicked = (Boolean) js.executeScript(
                getBaseScript() +
                "let cartModal = app.shadowRoot.querySelector('shop-cart-modal');" +
                "if (cartModal?.shadowRoot) {" +
                "  let checkoutBtn = cartModal.shadowRoot.querySelector('a[href=\"/checkout\"]');" +
                "  if (checkoutBtn) { checkoutBtn.click(); return true; }" +
                "}" +
                "return false;");
            
            if (clicked == null || !clicked) {
                throw new RuntimeException("Checkout button not found");
            }
            
            sleep(2000);
            System.out.println("✓ Checkout button clicked");
        } catch (Exception e) {
            throw new RuntimeException("Failed to click checkout button: " + e.getMessage());
        }
    }

    public boolean isOnCheckoutPage() {
        try {
            sleep(1000);
            return driver.getCurrentUrl().contains("/checkout");
        } catch (Exception e) {
            return false;
        }
    }

    public int getCheckoutItemCount() {
        try {
            sleep(1000);
            Long count = (Long) js.executeScript(
                getBaseScript() +
                "let ironPages = app.shadowRoot.querySelector('iron-pages');" +
                "if (ironPages) {" +
                "  let checkout = ironPages.querySelector('shop-checkout');" +
                "  if (checkout?.shadowRoot) {" +
                "    let items = checkout.shadowRoot.querySelectorAll('shop-cart-item');" +
                "    return items.length;" +
                "  }" +
                "}" +
                "return 0;");
            
            return count != null ? count.intValue() : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isOrderSummaryDisplayed() {
        try {
            sleep(2000);
            Boolean displayed = (Boolean) js.executeScript(
                getBaseScript() +
                "let ironPages = app.shadowRoot.querySelector('iron-pages');" +
                "if (ironPages) {" +
                "  let checkout = ironPages.querySelector('shop-checkout');" +
                "  if (checkout?.shadowRoot) {" +
                "    let items = checkout.shadowRoot.querySelectorAll('shop-cart-item');" +
                "    return items.length > 0;" +
                "  }" +
                "}" +
                "return false;");
            
            return displayed != null && displayed;
        } catch (Exception e) {
            return false;
        }
    }

    public String getCheckoutPageTitle() {
        try {
            sleep(1000);
            String title = (String) js.executeScript(
                getBaseScript() +
                "let ironPages = app.shadowRoot.querySelector('iron-pages');" +
                "if (ironPages) {" +
                "  let checkout = ironPages.querySelector('shop-checkout');" +
                "  if (checkout?.shadowRoot) {" +
                "    let header = checkout.shadowRoot.querySelector('header, h1, .title');" +
                "    return header ? header.textContent.trim() : '';" +
                "  }" +
                "}" +
                "return '';");
            
            return title != null ? title : "";
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isCheckoutFormDisplayed() {
        try {
            sleep(2000);
            Boolean displayed = (Boolean) js.executeScript(
                getBaseScript() +
                "let ironPages = app.shadowRoot.querySelector('iron-pages');" +
                "if (ironPages) {" +
                "  let checkout = ironPages.querySelector('shop-checkout');" +
                "  if (checkout?.shadowRoot) {" +
                "    let form = checkout.shadowRoot.querySelector('form, iron-form');" +
                "    return form !== null;" +
                "  }" +
                "}" +
                "return false;");
            
            return displayed != null && displayed;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean areCheckoutItemsVisible() {
        try {
            sleep(2000);
            Boolean visible = (Boolean) js.executeScript(
                getBaseScript() +
                "let ironPages = app.shadowRoot.querySelector('iron-pages');" +
                "if (ironPages) {" +
                "  let checkout = ironPages.querySelector('shop-checkout');" +
                "  if (checkout?.shadowRoot) {" +
                "    let items = checkout.shadowRoot.querySelectorAll('shop-cart-item');" +
                "    if (items.length > 0) {" +
                "      return items[0].offsetHeight > 0;" +
                "    }" +
                "  }" +
                "}" +
                "return false;");
            
            return visible != null && visible;
        } catch (Exception e) {
            return false;
        }
    }
}