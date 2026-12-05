package qtriptest.tests;

import java.net.MalformedURLException;
import java.util.List;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import qtriptest.DP;
import qtriptest.DriverSingleton;
import qtriptest.pages.AdventureDetailsPage;
import qtriptest.pages.AdventurePage;
import qtriptest.pages.HistoryPage;
import qtriptest.pages.HomePage;
import qtriptest.pages.LoginPage;
import qtriptest.pages.RegisterPage;

@Listeners(qtriptest.ReportListener.class)
public class testCase_03 {
    static RemoteWebDriver driver;

    @BeforeTest(alwaysRun = true)
    public static void createDriver() throws MalformedURLException {
        driver = DriverSingleton.getDriver();
    }

    @Test(description = "Verify that adventure booking and cancellation works fine", priority = 3,
            groups = {"Booking and Cancellation Flow"}, dataProvider = "data-provider",
            dataProviderClass = DP.class)
    public void TestCase03(String newUserName, String password, String searchCity,
            String adventureName, String guestName, String date, String count) {
        HomePage home = new HomePage(driver);
        RegisterPage register = new RegisterPage(driver);
        LoginPage login = new LoginPage(driver);
        AdventurePage adventure = new AdventurePage(driver);
        AdventureDetailsPage details = new AdventureDetailsPage(driver);
        HistoryPage history = new HistoryPage(driver);

        // 1. Naya user register + login
        home.logoutIfLoggedIn();
        Assert.assertTrue(register.registerUser(newUserName, password, password, true), "Registration failed");
        Assert.assertTrue(login.performLogin(register.lastGeneratedUsername, password), "Login failed");

        // 2. City -> Adventure select
        home.navigateToHomePage();
        home.searchCity(searchCity);
        home.selectCity(searchCity);
        adventure.searchAdventure(adventureName);
        Assert.assertTrue(adventure.selectAdventure(adventureName), adventureName + " not found");

        // 3. Booking
        details.bookAdventure(guestName, date, count);
        Assert.assertTrue(details.isBookingSuccessful(), "Reservation was not successful " + details.lastAlertText);

        // 4. History page par transaction ID
        history.navigateToHistoryPage();
        List<String> ids = history.getTransactionIds();
        Assert.assertFalse(ids.isEmpty(), "No reservation found in history");
        String transactionId = ids.get(0);

        // 5. Cancel karo, refresh karo, transaction gayab hona chahiye
        history.cancelReservation(transactionId);
        history.refresh();
        Assert.assertFalse(history.getTransactionIds().contains(transactionId),
                "Reservation " + transactionId + " still present after cancellation");

        home.logoutIfLoggedIn();
    }

    @AfterSuite(alwaysRun = true)
    public static void quitDriver() {
        DriverSingleton.quitDriver();
    }
}
