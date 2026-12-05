package qtriptest.pages;

import qtriptest.SeleniumWrapper;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.AjaxElementLocatorFactory;
import qtriptest.Waits;

/** Adventure detail page - reservation form. */
public class AdventureDetailsPage {
    RemoteWebDriver driver;

    @FindBy(name = "name")
    WebElement nameInput;

    @FindBy(name = "date")
    WebElement dateInput;

    @FindBy(name = "person")
    WebElement personInput;

    @FindBy(className = "reserve-button")
    WebElement reserveButton;

    @FindBy(id = "reserved-banner")
    WebElement reservedBanner;

    public AdventureDetailsPage(RemoteWebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AjaxElementLocatorFactory(driver, 10), this);
    }

    /** date Excel se "dd-mm-yyyy" format me aati hai */
    public void bookAdventure(String guestName, String date, String count) {
        SeleniumWrapper.sendKeys(nameInput, guestName);

        // <input type=date> me typing browser locale par depend karti hai,
        // isliye value seedha yyyy-mm-dd format me set karte hain
        driver.executeScript(
                "arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', {bubbles:true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
                dateInput, toIsoDate(date));

        SeleniumWrapper.sendKeys(personInput, toWholeNumber(count));
        SeleniumWrapper.click(reserveButton, driver);
    }

    /** Booking fail hone par QTrip "Failed - <reason>" alert dikhata hai - uska text yahan aata hai */
    public String lastAlertText = "";

    public boolean isBookingSuccessful() {
        lastAlertText = "";
        return Waits.until(() -> {
            try {
                org.openqa.selenium.Alert alert = driver.switchTo().alert();
                lastAlertText = alert.getText();
                alert.accept();
                return true; // alert aaya = booking fail, wait band karo
            } catch (org.openqa.selenium.NoAlertPresentException ignored) {
                // koi alert nahi
            }
            return reservedBanner.isDisplayed();
        }, 15) && lastAlertText.isEmpty();
    }

    /**
     * "dd-mm-yyyy" -> "yyyy-mm-dd".
     * QTrip purani date par booking nahi karne deta ("Can't book for a past date!").
     * Excel ki date beet chuki ho to usi din/mahine ko agle future saal me shift karte hain.
     */
    static String toIsoDate(String ddMmYyyy) {
        String[] p = ddMmYyyy.trim().split("[-/]");
        if (p.length != 3 || p[2].length() != 4) return ddMmYyyy.trim();
        java.time.LocalDate date = java.time.LocalDate.of(
                Integer.parseInt(p[2]), Integer.parseInt(p[1]), Integer.parseInt(p[0]));
        java.time.LocalDate today = java.time.LocalDate.now();
        while (!date.isAfter(today)) {
            date = date.plusYears(1);
        }
        if (!date.toString().equals(p[2] + "-" + p[1] + "-" + p[0])) {
            System.out.println("INFO: past date " + ddMmYyyy + " shifted to " + date);
        }
        return date.toString();
    }

    static String toWholeNumber(String n) {
        String t = n.trim();
        return t.endsWith(".0") ? t.substring(0, t.length() - 2) : t;
    }
}
