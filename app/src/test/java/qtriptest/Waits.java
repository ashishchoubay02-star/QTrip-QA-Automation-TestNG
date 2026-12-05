package qtriptest;

import java.util.function.BooleanSupplier;

/** Simple polling wait - Selenium version independent. */
public class Waits {
    private Waits() {}

    public static boolean until(BooleanSupplier condition, int timeoutSeconds) {
        long end = System.currentTimeMillis() + timeoutSeconds * 1000L;
        while (System.currentTimeMillis() < end) {
            try {
                if (condition.getAsBoolean()) return true;
            } catch (Exception ignored) {
                // element abhi ready nahi hai - dobara try karo
            }
            sleep(300);
        }
        return false;
    }

    public static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
