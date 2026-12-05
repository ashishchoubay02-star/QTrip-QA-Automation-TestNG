package qtriptest.tests;

import java.net.MalformedURLException;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import qtriptest.DriverSingleton;
import qtriptest.pages.HomePage;
import qtriptest.pages.LoginPage;
import qtriptest.pages.RegisterPage;

/**
 * Har page action method ko alag se check karne ke liye unit tests.
 * Kaam ho jane ke baad sab par enabled = false rakhna hai (Crio ki instruction).
 */
public class TestCases {
    static RemoteWebDriver driver;
    static String password = "Test@123";
    static String registeredUser;

    @BeforeClass(alwaysRun = true, enabled = false)
    public static void setup() throws MalformedURLException {
        driver = DriverSingleton.getDriver();
    }

    @Test(priority = 1, enabled = false)
    public void testNavigateAndClickRegister() {
        HomePage home = new HomePage(driver);
        home.navigateToHomePage();
        home.clickRegister();
        Assert.assertTrue(driver.getCurrentUrl().contains("/pages/register"));
    }

    @Test(priority = 2, enabled = false)
    public void testRegisterUser() {
        RegisterPage register = new RegisterPage(driver);
        Assert.assertTrue(register.registerUser("unittest@email.com", password, password, true));
        registeredUser = register.lastGeneratedUsername;
    }

    @Test(priority = 3, enabled = false)
    public void testLogin() {
        LoginPage login = new LoginPage(driver);
        Assert.assertTrue(login.performLogin(registeredUser, password));
        Assert.assertTrue(new HomePage(driver).isUserLoggedIn());
    }

    @Test(priority = 4, enabled = false)
    public void testLogout() {
        HomePage home = new HomePage(driver);
        home.logOutUser();
        Assert.assertTrue(home.isUserLoggedOut());
    }
}
