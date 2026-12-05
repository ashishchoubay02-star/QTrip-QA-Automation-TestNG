package qtriptest.pages;

import qtriptest.SeleniumWrapper;

import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.AjaxElementLocatorFactory;
import qtriptest.Waits;

/** Reservations (booking history) page. */
public class HistoryPage {
    RemoteWebDriver driver;
    static final String ROWS = "//*[@id='reservation-table']//tr";

    @FindBy(xpath = "//a[contains(text(),'Reservations')]")
    WebElement reservationsLink;

    public HistoryPage(RemoteWebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AjaxElementLocatorFactory(driver, 10), this);
    }

    public void navigateToHistoryPage() {
        SeleniumWrapper.click(reservationsLink, driver);
        Waits.until(() -> driver.getCurrentUrl().contains("reservations"), 15);
        waitForRows();
    }

    private void waitForRows() {
        Waits.until(() -> !driver.findElements(By.xpath(ROWS)).isEmpty(), 10);
    }

    public int getReservationCount() {
        return driver.findElements(By.xpath(ROWS)).size();
    }

    public String getAllReservationText() {
        StringBuilder sb = new StringBuilder();
        for (WebElement row : driver.findElements(By.xpath(ROWS))) sb.append(row.getText()).append('\n');
        return sb.toString();
    }

    public List<String> getTransactionIds() {
        List<String> ids = new ArrayList<>();
        for (WebElement row : driver.findElements(By.xpath(ROWS))) {
            List<WebElement> th = row.findElements(By.xpath("./th"));
            ids.add(th.isEmpty() ? row.getText() : th.get(0).getText().trim());
        }
        return ids;
    }

    public void cancelReservation(String transactionId) {
        for (WebElement row : driver.findElements(By.xpath(ROWS))) {
            if (row.getText().contains(transactionId)) {
                SeleniumWrapper.click(row.findElement(By.xpath(".//button")), driver);
                break;
            }
        }
        Waits.sleep(2000);
    }

    public void refresh() {
        driver.navigate().refresh();
        Waits.sleep(2000);
    }
}
