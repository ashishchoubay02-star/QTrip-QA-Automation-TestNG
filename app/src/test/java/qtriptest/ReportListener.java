package qtriptest;

import com.relevantcodes.extentreports.ExtentTest;
import com.relevantcodes.extentreports.LogStatus;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG listener: har test (aur har data-set iteration) ko Extent report me log karta hai.
 * - Pass: final page ka screenshot attach
 * - Fail: error + failure screenshot attach
 */
public class ReportListener implements ITestListener {
    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();

    /** Test ke andar se step log karne ke liye (optional). */
    public static void step(String message) {
        ExtentTest t = CURRENT.get();
        if (t != null) t.log(LogStatus.INFO, message);
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getMethod().getMethodName();
        String desc = result.getMethod().getDescription();
        ExtentTest test = ReportSingleton.getReport().startTest(
                name + " " + Arrays.toString(result.getParameters()), desc == null ? "" : desc);
        test.assignCategory(result.getMethod().getGroups());
        CURRENT.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = CURRENT.get();
        test.log(LogStatus.PASS, "Test passed");
        attachScreenshot(test, LogStatus.INFO, result, "final");
        finish(test);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = CURRENT.get();
        test.log(LogStatus.FAIL, result.getThrowable());
        attachScreenshot(test, LogStatus.FAIL, result, "failure");
        finish(test);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = CURRENT.get();
        if (test == null) return;
        test.log(LogStatus.SKIP, "Test skipped");
        finish(test);
    }

    @Override
    public void onFinish(ITestContext context) {
        ReportSingleton.flush();
    }

    private void finish(ExtentTest test) {
        ReportSingleton.getReport().endTest(test);
        ReportSingleton.flush();
        CURRENT.remove();
    }

    private void attachScreenshot(ExtentTest test, LogStatus status, ITestResult result, String tag) {
        try {
            File src = ((TakesScreenshot) DriverSingleton.getDriver()).getScreenshotAs(OutputType.FILE);
            String fileName = result.getMethod().getMethodName() + "_" + tag + "_"
                    + System.currentTimeMillis() + ".png";
            File dest = new File(ReportSingleton.REPORT_DIR + File.separator + "screenshots", fileName);
            Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
            test.log(status, tag + " screenshot: " + test.addScreenCapture("screenshots/" + fileName));
        } catch (Exception e) {
            test.log(LogStatus.WARNING, "Screenshot capture failed: " + e.getMessage());
        }
    }
}
