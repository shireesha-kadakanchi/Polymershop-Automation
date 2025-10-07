//package com.polymershop.pages;
//import org.openqa.selenium.By;
//import org.openqa.selenium.SearchContext;
//import org.openqa.selenium.WebDriver;
//import org.openqa.selenium.WebElement;
//import org.openqa.selenium.support.FindBy;
//import org.openqa.selenium.support.PageFactory;
//import org.openqa.selenium.support.ui.ExpectedConditions;
//import org.openqa.selenium.support.ui.WebDriverWait;
//import java.time.Duration;
//import java.util.List;
//public class CartPage {
//	private WebDriver driver;
//	private WebDriverWait wait;
//
//	@FindBy(css = "h1")
//	private WebElement cartTitle;
//
//	@FindBy(css = ".list shop-cart-item")
//	private List cartItems;
//
//	@FindBy(css = ".subtotal .row")
//	private WebElement subtotalRow;
//
//	@FindBy(css = ".shipping .row")
//	private WebElement shippingRow;
//
//	@FindBy(css = ".tax .row")
//	private WebElement taxRow;
//
//	@FindBy(css = ".total .row")
//	private WebElement totalRow;
//
//	@FindBy(css = "shop-button.checkout-btn")
//	private WebElement checkoutButton;
//
//	@FindBy(css = "shop-button.clear-btn")
//	private WebElement clearCartButton;
//
//	@FindBy(css = ".empty-cart")
//	private WebElement emptyCartMessage;
//
//	public CartPage(WebDriver driver) {
//		this.driver = driver;
//		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
//		PageFactory.initElements(driver, this);
//	}
//
//	public boolean isCartPageLoaded() {
//		return wait.until(ExpectedConditions.visibilityOf(cartTitle)).isDisplayed();
//	}
//
//	public int getCartItemCount() {
//		try {
//			wait.until(ExpectedConditions.visibilityOfAllElements(cartItems));
//			return cartItems.size();
//		} catch (Exception e) {
//			return 0;
//		}
//	}
//
//	public String getSubtotal() {
//		wait.until(ExpectedConditions.visibilityOf(subtotalRow));
//		return subtotalRow.getText().split("\\$")[1].trim();
//	}
//
//	public String getTotal() {
//		wait.until(ExpectedConditions.visibilityOf(totalRow));
//		return totalRow.getText().split("\\$")[1].trim();
//	}
//
//	public void removeItemFromCart(int index) {
//		if (index >= 0 && index < cartItems.size()) {
//			WebElement removeButton = ((By) cartItems.get(index)).findElement((SearchContext) By.cssSelector("paper-icon-button[icon='close']"));
//			wait.until(ExpectedConditions.elementToBeClickable(removeButton));
//			removeButton.click();
//
//			// Wait for the cart to update
//			try {
//				Thread.sleep(1000);
//			} catch (InterruptedException e) {
//				e.printStackTrace();
//			}
//		} else {
//			throw new IndexOutOfBoundsException("Cart item index out of bounds");
//		}
//	}
//
//	public void clearCart() {
//		if (getCartItemCount() > 0) {
//			wait.until(ExpectedConditions.elementToBeClickable(clearCartButton));
//			clearCartButton.click();
//			wait.until(ExpectedConditions.visibilityOf(emptyCartMessage));
//		}
//	}
//
//	public CheckoutPage proceedToCheckout() {
//		wait.until(ExpectedConditions.elementToBeClickable(checkoutButton));
//		checkoutButton.click();
//		return new CheckoutPage(driver);
//	}
//
//	public boolean isCartEmpty() {
//		try {
//			return wait.until(ExpectedConditions.visibilityOf(emptyCartMessage)).isDisplayed();
//		} catch (Exception e) {
//			return false;
//		}
//	}
//
//	public String getCartItemName(int index) {
//		if (index >= 0 && index < cartItems.size()) {
//			WebElement nameElement = ((By) cartItems.get(index)).findElement((SearchContext) By.cssSelector(".name"));
//			return nameElement.getText();
//		}
//		throw new IndexOutOfBoundsException("Cart item index out of bounds");
//	}
//
//	public String getCartItemPrice(int index) {
//		if (index >= 0 && index < cartItems.size()) {
//			WebElement priceElement = ((By) cartItems.get(index)).findElement((SearchContext) By.cssSelector(".price"));
//			return priceElement.getText();
//		}
//		throw new IndexOutOfBoundsException("Cart item index out of bounds");
//	}
//}


package com.polymershop.pages;

import java.time.Duration;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CartPage extends BasePage {
	private WebDriver driver;
	private WebDriverWait wait;
	private JavascriptExecutor js;

	public CartPage(WebDriver driver) {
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

	private String getCartModalScript() {
		return "let cartModal = app.shadowRoot.querySelector('shop-cart-modal');" +
				"if (cartModal?.shadowRoot) return cartModal.shadowRoot;" +
				"let ironPages = app.shadowRoot.querySelector('iron-pages');" +
				"if (ironPages) {" +
				"  let cart = ironPages.querySelector('shop-cart');" +
				"  if (cart?.shadowRoot) return cart.shadowRoot;" +
				"}" +
				"return null;";
	}

	public void openCart() {
		try {
			sleep(3000);
			Boolean clicked = (Boolean) js.executeScript(
					getBaseScript() +
					"let selectors = ['shop-cart-button', 'app-header shop-cart-button', 'app-toolbar shop-cart-button'];" +
					"for (let sel of selectors) {" +
					"  let btn = app.shadowRoot.querySelector(sel);" +
					"  if (btn) { btn.click(); return true; }" +
					"}" +
					"return false;");

			if (clicked == null || !clicked) {
				throw new RuntimeException("Cart button not found");
			}

			sleep(2000);
			System.out.println("✓ Cart opened successfully");
		} catch (Exception e) {
			throw new RuntimeException("Failed to open cart: " + e.getMessage());
		}
	}

	public int getCartItemCount() {
		try {
			sleep(1000);
			Long count = (Long) js.executeScript(
					getBaseScript() +
					"let cartBtn = app.shadowRoot.querySelector('shop-cart-button');" +
					"if (cartBtn?.shadowRoot) {" +
					"  for (let el of cartBtn.shadowRoot.querySelectorAll('*')) {" +
					"    let num = parseInt(el.textContent.trim());" +
					"    if (!isNaN(num) && num > 0) return num;" +
					"  }" +
					"}" +
					"if (cartBtn) {" +
					"  let numItems = parseInt(cartBtn.getAttribute('num-items'));" +
					"  if (!isNaN(numItems)) return numItems;" +
					"}" +
					"if (app.cart?.length) return app.cart.length;" +
					"try {" +
					"  let cart = JSON.parse(localStorage.getItem('shop-cart'));" +
					"  if (Array.isArray(cart)) return cart.length;" +
					"} catch(e) {}" +
					"return 0;");

			return count != null ? count.intValue() : 0;
		} catch (Exception e) {
			return 0;
		}
	}

	public boolean isCartEmpty() {
		try {
			sleep(1000);
			Boolean isEmpty = (Boolean) js.executeScript(
					getBaseScript() +
					getCartModalScript() +
					"if (cartModal) {" +
							"  return cartModal.querySelectorAll('shop-cart-item').length === 0;" +
							"}" +
					"return true;");

			return isEmpty != null && isEmpty;
		} catch (Exception e) {
			return true;
		}
	}

	public void removeFirstItemFromCart() {
		try {
			sleep(1000);
			Boolean removed = (Boolean) js.executeScript(
					getBaseScript() +
					getCartModalScript() +
					"if (cartModal) {" +
							"  let firstItem = cartModal.querySelector('shop-cart-item');" +
							"  if (firstItem?.shadowRoot) {" +
							"    let removeBtn = firstItem.shadowRoot.querySelector('button, [role=\"button\"], .remove');" +
							"    if (removeBtn) { removeBtn.click(); return true; }" +
							"  }" +
							"}" +
					"return false;");

			if (removed == null || !removed) {
				throw new RuntimeException("Remove button not found");
			}

			sleep(2000);
			System.out.println("✓ Item removed from cart");
		} catch (Exception e) {
			throw new RuntimeException("Failed to remove item: " + e.getMessage());
		}
	}

	public void clearCart() {
		try {
			int itemCount = getCartItemCount();
			for (int i = 0; i < itemCount; i++) {
				removeFirstItemFromCart();
				sleep(1000);
			}
			System.out.println("✓ Cart cleared successfully");
		} catch (Exception e) {
			throw new RuntimeException("Failed to clear cart: " + e.getMessage());
		}
	}

	public boolean isCartIconDisplayed() {
		try {
			sleep(3000);
			wait.until(driver -> {
				Boolean ready = (Boolean) js.executeScript(
						"let app = document.querySelector('shop-app');" +
						"return app && app.shadowRoot !== null;");
				return ready != null && ready;
			});

			Boolean displayed = (Boolean) js.executeScript(
					getBaseScript() +
					"return app.shadowRoot.querySelector('shop-cart-button') !== null;");

			return displayed != null && displayed;
		} catch (Exception e) {
			return false;
		}
	}
}