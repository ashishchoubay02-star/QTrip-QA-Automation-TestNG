package qtriptest.pages;

import qtriptest.SeleniumWrapper;

import java.util.UUID;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.AjaxElementLocatorFactory;

public class RegisterPage {
    RemoteWebDriver driver;
    String url = "https://qtrip-qa-web.labs.crio.do/pages/register/";

    // Register ke baad jo username actually use hua (random wala) - Login me yahi chahiye
    public String lastGeneratedUsername = "";

    @FindBy(name = "email")
    WebElement usernameTextBox;

    @FindBy(name = "password")
    WebElement passwordTextBox;

    @FindBy(name = "confirmpassword")
    WebElement confirmPasswordTextBox;

    @FindBy(xpath = "//button[contains(text(),'Register')]")
    WebElement registerNowButton;

    public RegisterPage(RemoteWebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AjaxElementLocatorFactory(driver, 10), this);
    }

    public void navigateToRegisterPage() {
        if (!driver.getCurrentUrl().contains("/pages/register")) {
            SeleniumWrapper.navigate(driver, url);
        }
    }

    public boolean registerUser(String userName, String password, String confirmPassword,
            boolean generateRandomUsername) {
        navigateToRegisterPage();

        if (generateRandomUsername) {
            // testuser@email.com -> testuser<uuid>@email.com (email format valid rehta hai)
            String uuid = UUID.randomUUID().toString();
            if (userName.contains("@")) {
                String[] parts = userName.split("@", 2);
                userName = parts[0] + uuid + "@" + parts[1];
            } else {
                userName = userName + uuid;
            }
        }

        SeleniumWrapper.sendKeys(usernameTextBox, userName);
        SeleniumWrapper.sendKeys(passwordTextBox, password);
        SeleniumWrapper.sendKeys(confirmPasswordTextBox, confirmPassword);
        SeleniumWrapper.click(registerNowButton, driver);

        lastGeneratedUsername = userName;

        // Successful register ke baad QTrip login page par redirect karta hai
        return waitForUrl("/pages/login", true);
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
