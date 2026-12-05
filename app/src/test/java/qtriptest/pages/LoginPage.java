package qtriptest.pages;

import qtriptest.SeleniumWrapper;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.AjaxElementLocatorFactory;

public class LoginPage {
    RemoteWebDriver driver;
    String url = "https://qtrip-qa-web.labs.crio.do/pages/login";

    @FindBy(name = "email")
    WebElement usernameTextBox;

    @FindBy(name = "password")
    WebElement passwordTextBox;

    @FindBy(xpath = "//button[contains(text(),'Login')]")
    WebElement loginButton;

    public LoginPage(RemoteWebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AjaxElementLocatorFactory(driver, 10), this);
    }

    public void navigateToLoginPage() {
        if (!driver.getCurrentUrl().contains("/pages/login")) {
            SeleniumWrapper.navigate(driver, url);
        }
    }

    public boolean performLogin(String userName, String password) {
        navigateToLoginPage();
        SeleniumWrapper.sendKeys(usernameTextBox, userName);
        SeleniumWrapper.sendKeys(passwordTextBox, password);
        SeleniumWrapper.click(loginButton, driver);

        // Login successful => login page se redirect ho jata hai
        return waitForUrl("/pages/login", false);
    }

    // Selenium 3 aur 4 dono me chale isliye simple polling wait (max 20 sec)
    private boolean waitForUrl(String part, boolean shouldContain) {
        for (int i = 0; i < 40; i++) {
            if (driver.getCurrentUrl().contains(part) == shouldContain) return true;
            try { Thread.sleep(500); } catch (InterruptedException e) { return false; }
        }
        return false;
    }
}
