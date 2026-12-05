package qtriptest.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.AjaxElementLocatorFactory;

public class HomePage {
    RemoteWebDriver driver;
    String url = "https://qtrip-qa-web.labs.crio.do/";

    @FindBy(xpath = "//a[contains(text(),'Register')]")
    WebElement registerButton;

    @FindBy(xpath = "//a[contains(text(),'Login')]")
    WebElement loginButton;

    @FindBy(xpath = "//div[contains(text(),'Logout')]")
    WebElement logoutButton;

    public HomePage(RemoteWebDriver driver) {
        this.driver = driver;
        // Page Factory: har element 10 sec tak dhundha jayega (implicit-style wait)
        PageFactory.initElements(new AjaxElementLocatorFactory(driver, 10), this);
    }

    public void navigateToHomePage() {
        if (!driver.getCurrentUrl().equals(url)) {
            driver.get(url);
        }
    }

    public void clickRegister() {
        registerButton.click();
    }

    public boolean isUserLoggedIn() {
        try {
            return logoutButton.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void logOutUser() {
        logoutButton.click();
    }

    public boolean isUserLoggedOut() {
        try {
            return loginButton.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
