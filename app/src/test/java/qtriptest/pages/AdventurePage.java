package qtriptest.pages;

import qtriptest.SeleniumWrapper;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.AjaxElementLocatorFactory;
import org.openqa.selenium.support.ui.Select;
import qtriptest.Waits;

/** City ke adventures wala page: filters + adventure search. */
public class AdventurePage {
    RemoteWebDriver driver;

    @FindBy(id = "duration-select")
    WebElement durationSelect;

    @FindBy(id = "category-select")
    WebElement categorySelect;

    @FindBy(id = "search-adventures")
    WebElement searchAdventureBox;

    @FindBy(xpath = "//div[@onclick='clearDuration(event)']")
    WebElement clearDurationButton;

    @FindBy(xpath = "//div[@onclick='clearCategory(event)']")
    WebElement clearCategoryButton;

    public AdventurePage(RemoteWebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AjaxElementLocatorFactory(driver, 10), this);
    }

    /** e.g. "6-12 Hours" */
    public void setFilterValue(String durationText) {
        new Select(durationSelect).selectByVisibleText(durationText.trim());
        Waits.sleep(1500);
    }

    /** e.g. "Cycling Routes" */
    public void setCategoryValue(String categoryText) {
        new Select(categorySelect).selectByVisibleText(categoryText.trim());
        Waits.sleep(1500);
    }

    public int getResultCount() {
        Waits.until(() -> !driver.findElements(By.className("activity-card")).isEmpty(), 10);
        return driver.findElements(By.className("activity-card")).size();
    }

    public void clearFilters() {
        SeleniumWrapper.click(clearDurationButton, driver);
        Waits.sleep(800);
        SeleniumWrapper.click(clearCategoryButton, driver);
        Waits.sleep(1500);
    }

    public void searchAdventure(String adventureName) {
        SeleniumWrapper.sendKeys(searchAdventureBox, adventureName);
        Waits.sleep(1500);
    }

    public boolean selectAdventure(String adventureName) {
        WebElement[] target = new WebElement[1];
        boolean found = Waits.until(() -> {
            for (WebElement card : driver.findElements(By.className("activity-card"))) {
                String title = card.getText().split("\n")[0].trim();
                if (title.equalsIgnoreCase(adventureName.trim())) {
                    target[0] = card;
                    return true;
                }
            }
            return false;
        }, 15);
        if (!found) return false;
        SeleniumWrapper.click(target[0], driver);
        return Waits.until(() -> driver.getCurrentUrl().contains("/detail/"), 15);
    }
}
