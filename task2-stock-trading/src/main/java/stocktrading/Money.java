package stocktrading;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Helpers for money amounts: always 2 decimal places, rounded half-up.
 */
public final class Money {

    /** Number of decimal places used for money. */
    public static final int SCALE = 2;
    /** Zero with 2 decimal places. */
    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(SCALE);

    private Money() {
    }

    /** Parses an amount such as "1520.5" and rounds it to 2 decimals. */
    public static BigDecimal of(String amount) {
        return round(new BigDecimal(amount));
    }

    /** Rounds an amount to 2 decimals, half up. */
    public static BigDecimal round(BigDecimal amount) {
        return amount.setScale(SCALE, RoundingMode.HALF_UP);
    }

    /** price x quantity, rounded to 2 decimals. */
    public static BigDecimal times(BigDecimal price, int quantity) {
        return round(price.multiply(BigDecimal.valueOf(quantity)));
    }

    /** part / whole x 100, rounded to 2 decimals; zero when whole is zero. */
    public static BigDecimal percent(BigDecimal part, BigDecimal whole) {
        if (whole.signum() == 0) {
            return ZERO;
        }
        return part.multiply(BigDecimal.valueOf(100)).divide(whole, SCALE, RoundingMode.HALF_UP);
    }

    /** e.g. 12,345.60 */
    public static String format(BigDecimal amount) {
        return String.format(Locale.US, "%,.2f", amount);
    }

    /** e.g. +12.50 or -3.10 */
    public static String formatSigned(BigDecimal amount) {
        return (amount.signum() >= 0 ? "+" : "") + format(amount);
    }
}
