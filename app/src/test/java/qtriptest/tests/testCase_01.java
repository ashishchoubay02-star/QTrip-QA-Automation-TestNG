package qtriptest.tests;

import java.net.MalformedURLException;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import qtriptest.DP;
import qtriptest.DriverSingleton;
import qtriptest.pages.HomePage;
import qtriptest.pages.LoginPage;
import qtriptest.pages.RegisterPage;

@Listeners(qtriptest.ReportListener.class)
public class testCase_01 {
    static RemoteWebDriver driver;

    @BeforeTest(alwaysRun = true)
    public static void createDriver() throws MalformedURLException {
        driver = DriverSingleton.getDriver();
    }

    @Test(description = "Verify user registration - login - logout", priority = 1,
            groups = {"Login Flow"}, dataProvider = "data-provider", dataProviderClass = DP.class,
            enabled = true)
    public void TestCase01(String userName, String password) {
        HomePage home = new HomePage(driver);
        RegisterPage register = new RegisterPage(driver);
        LoginPage login = new LoginPage(driver);

        // Step 1: Home page -> Register
        home.logoutIfLoggedIn();
        home.navigateToHomePage();
        home.clickRegister();

        // Step 2: Random username ke saath register
        boolean registered = register.registerUser(userName, password, password, true);
        Assert.assertTrue(registered, "User registration failed");
        String newUser = register.lastGeneratedUsername;

        // Step 3: Usi naye user se login
        boolean loggedIn = login.performLogin(newUser, password);
        Assert.assertTrue(loggedIn, "Login failed for " + newUser);
        Assert.assertTrue(home.isUserLoggedIn(), "Logout button not visible after login");

        // Step 4: Logout aur verify
        home.logOutUser();
        Assert.assertTrue(home.isUserLoggedOut(), "User is still logged in after logout");
    }

    @AfterSuite(alwaysRun = true)
    public static void quitDriver() {
        DriverSingleton.quitDriver();
    }
}
