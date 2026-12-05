package qtriptest.pages;

import qtriptest.SeleniumWrapper;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.AjaxElementLocatorFactory;
import qtriptest.Waits;

public class HomePage {
    RemoteWebDriver driver;
    String url = "https://qtrip-qa-web.labs.crio.do/";

    @FindBy(xpath = "//a[contains(text(),'Register')]")
    WebElement registerButton;

    @FindBy(xpath = "//a[contains(text(),'Login')]")
    WebElement loginButton;

    @FindBy(xpath = "//div[contains(text(),'Logout')]")
    WebElement logoutButton;

    @FindBy(id = "autocomplete")
    WebElement searchBox;

    public HomePage(RemoteWebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AjaxElementLocatorFactory(driver, 10), this);
    }

    public void navigateToHomePage() {
        SeleniumWrapper.navigate(driver, url);
    }

    public void clickRegister() {
        SeleniumWrapper.click(registerButton, driver);
    }

    public boolean isUserLoggedIn() {
        try {
            return logoutButton.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void logOutUser() {
        SeleniumWrapper.click(logoutButton, driver);
    }

    public boolean isUserLoggedOut() {
        try {
            return loginButton.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Pichle test ka user logged-in reh gaya ho to logout kar do (bina 10 sec wait ke). */
    public void logoutIfLoggedIn() {
        navigateToHomePage();
        List<WebElement> logout = driver.findElements(By.xpath("//div[contains(text(),'Logout')]"));
        if (!logout.isEmpty() && logout.get(0).isDisplayed()) {
            SeleniumWrapper.click(logout.get(0), driver);
            Waits.until(() -> !driver.findElements(By.xpath("//a[contains(text(),'Login')]")).isEmpty(), 10);
        }
    }

    // ---------- City search ----------

    public void searchCity(String city) {
        SeleniumWrapper.sendKeys(searchBox, city);
        Waits.sleep(1000); // autocomplete results update hone do
    }

    public boolean isNoCityFound() {
        return Waits.until(() -> SeleniumWrapper
                .findElementWithRetry(driver, By.xpath("//ul[@id='results']/h5"), 3)
                .getText().contains("No City found"), 10);
    }

    public boolean assertAutoCompleteText(String city) {
        return Waits.until(() -> findCityResult(city) != null, 10);
    }

    public void selectCity(String city) {
        Waits.until(() -> findCityResult(city) != null, 10);
        SeleniumWrapper.click(findCityResult(city), driver);
        Waits.until(() -> driver.getCurrentUrl().contains("/pages/adventures/"), 15);
    }

    private WebElement findCityResult(String city) {
        for (WebElement li : driver.findElements(By.xpath("//ul[@id='results']//li"))) {
            if (li.getText().trim().equalsIgnoreCase(city.trim())) return li;
        }
        return null;
    }
}
