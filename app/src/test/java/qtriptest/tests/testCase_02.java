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
import qtriptest.pages.AdventurePage;
import qtriptest.pages.HomePage;

@Listeners(qtriptest.ReportListener.class)
public class testCase_02 {
    static RemoteWebDriver driver;

    @BeforeTest(alwaysRun = true)
    public static void createDriver() throws MalformedURLException {
        driver = DriverSingleton.getDriver();
    }

    @Test(description = "Verify that Search and filters work fine", priority = 2,
            groups = {"Search and Filter flow"}, dataProvider = "data-provider",
            dataProviderClass = DP.class)
    public void TestCase02(String cityName, String categoryFilter, String durationFilter,
            String expectedFilteredResults, String expectedUnFilteredResults) {
        HomePage home = new HomePage(driver);
        AdventurePage adventure = new AdventurePage(driver);

        // 1. Home page par ek aisi city search karo jo exist nahi karti
        home.navigateToHomePage();
        home.searchCity("Pune");
        Assert.assertTrue(home.isNoCityFound(), "'No City found' message not shown");

        // 2. Valid city search -> autocomplete me dikhni chahiye -> select
        home.searchCity(cityName);
        Assert.assertTrue(home.assertAutoCompleteText(cityName), cityName + " not in autocomplete");
        home.selectCity(cityName);

        // 3. Duration + Category filter lagao aur count check karo
        adventure.setFilterValue(durationFilter);
        adventure.setCategoryValue(categoryFilter);
        Assert.assertEquals(adventure.getResultCount(), toInt(expectedFilteredResults),
                "Filtered result count mismatch");

        // 4. Filters clear karo -> saare adventures wapas dikhne chahiye
        adventure.clearFilters();
        Assert.assertEquals(adventure.getResultCount(), toInt(expectedUnFilteredResults),
                "Unfiltered result count mismatch");
    }

    private static int toInt(String s) {
        return (int) Double.parseDouble(s.trim());
    }

    @AfterSuite(alwaysRun = true)
    public static void quitDriver() {
        DriverSingleton.quitDriver();
    }
}
