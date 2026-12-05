package qtriptest;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Wrapper methods: Selenium ke basic actions ko ek standard tareeke se handle karte hain
 * (existence check, scroll, clear, retry) taaki har page class me same logic repeat na ho.
 */
public class SeleniumWrapper {
    private SeleniumWrapper() {}

    /** Element exist/displayed check -> scroll into view -> click. Success par true. */
    public static boolean click(WebElement elementToClick, WebDriver driver) {
        try {
            if (elementToClick == null || !elementToClick.isDisplayed()) {
                return false;
            }
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center'});", elementToClick);
            elementToClick.click();
            return true;
        } catch (Exception e) {
            System.out.println("click failed: " + e.getMessage());
            return false;
        }
    }

    /** Input box ka purana text clear karke naya text type karta hai. */
    public static boolean sendKeys(WebElement inputBox, String keysToSend) {
        try {
            inputBox.clear();
            inputBox.sendKeys(keysToSend);
            return true;
        } catch (Exception e) {
            System.out.println("sendKeys failed: " + e.getMessage());
            return false;
        }
    }

    /** Sirf tab navigate karta hai jab current URL alag ho. */
    public static boolean navigate(WebDriver driver, String url) {
        try {
            if (!driver.getCurrentUrl().equals(url)) {
                driver.get(url);
            }
            return driver.getCurrentUrl().equals(url);
        } catch (Exception e) {
            System.out.println("navigate failed: " + e.getMessage());
            return false;
        }
    }

    /** Element dhundhta hai; na mile to retryCount baar (1 sec ke gap par) dobara try karta hai. */
    public static WebElement findElementWithRetry(WebDriver driver, By by, int retryCount) {
        RuntimeException last = null;
        for (int attempt = 0; attempt <= retryCount; attempt++) {
            try {
                return driver.findElement(by);
            } catch (RuntimeException e) {
                last = e;
                Waits.sleep(1000);
            }
        }
        throw last;
    }
}
