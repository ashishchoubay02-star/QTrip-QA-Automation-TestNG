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
import qtriptest.pages.AdventureDetailsPage;
import qtriptest.pages.AdventurePage;
import qtriptest.pages.HistoryPage;
import qtriptest.pages.HomePage;
import qtriptest.pages.LoginPage;
import qtriptest.pages.RegisterPage;

@Listeners(qtriptest.ReportListener.class)
public class testCase_04 {
    static RemoteWebDriver driver;

    @BeforeTest(alwaysRun = true)
    public static void createDriver() throws MalformedURLException {
        driver = DriverSingleton.getDriver();
    }

    /** dataset format: "City;Adventure;GuestName;dd-mm-yyyy;count" */
    @Test(description = "Verify that booking history can be viewed", priority = 4,
            groups = {"Reliability Flow"}, dataProvider = "data-provider",
            dataProviderClass = DP.class)
    public void TestCase04(String newUserName, String password, String dataset1, String dataset2,
            String dataset3) {
        HomePage home = new HomePage(driver);
        RegisterPage register = new RegisterPage(driver);
        LoginPage login = new LoginPage(driver);
        AdventurePage adventure = new AdventurePage(driver);
        AdventureDetailsPage details = new AdventureDetailsPage(driver);
        HistoryPage history = new HistoryPage(driver);

        home.logoutIfLoggedIn();
        Assert.assertTrue(register.registerUser(newUserName, password, password, true), "Registration failed");
        Assert.assertTrue(login.performLogin(register.lastGeneratedUsername, password), "Login failed");

        String[] datasets = {dataset1, dataset2, dataset3};
        for (String dataset : datasets) {
            String[] d = dataset.split(";");
            String city = d[0], adventureName = d[1], guest = d[2], date = d[3], count = d[4];

            home.navigateToHomePage();
            home.searchCity(city);
            home.selectCity(city);
            adventure.searchAdventure(adventureName);
            Assert.assertTrue(adventure.selectAdventure(adventureName), adventureName + " not found");
            details.bookAdventure(guest, date, count);
            Assert.assertTrue(details.isBookingSuccessful(), "Booking failed for " + dataset + " " + details.lastAlertText);
        }

        // History page par teeno bookings dikhni chahiye
        home.navigateToHomePage();
        history.navigateToHistoryPage();
        Assert.assertEquals(history.getReservationCount(), datasets.length,
                "Booking history count mismatch:\n" + history.getAllReservationText());

        home.logoutIfLoggedIn();
    }

    @AfterSuite(alwaysRun = true)
    public static void quitDriver() {
        DriverSingleton.quitDriver();
    }
}
