package qtriptest;

import com.relevantcodes.extentreports.ExtentReports;
import java.io.File;

/**
 * Poore run ke liye ek hi ExtentReports instance (DriverSingleton jaisa pattern),
 * taaki charo test classes ka result ek hi HTML report me aaye.
 */
public class ReportSingleton {
    private static ExtentReports report;

    public static final String REPORT_DIR = System.getProperty("user.dir") + File.separator + "reports";
    public static final String REPORT_PATH = REPORT_DIR + File.separator + "QTripReport.html";

    private ReportSingleton() {}

    public static synchronized ExtentReports getReport() {
        if (report == null) {
            new File(REPORT_DIR, "screenshots").mkdirs();
            report = new ExtentReports(REPORT_PATH, true); // true = har run me nayi report
            report.loadConfig(new File(System.getProperty("user.dir") + File.separator
                    + "extent_customization_configs.xml"));
        }
        return report;
    }

    public static synchronized void flush() {
        if (report != null) {
            report.flush();
        }
    }
}
