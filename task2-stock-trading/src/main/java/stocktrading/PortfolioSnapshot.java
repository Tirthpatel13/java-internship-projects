package stocktrading;

import java.math.BigDecimal;

/**
 * The value of a user's account at the end of one market day.
 *
 * @param day           simulated market day
 * @param cash          cash balance
 * @param holdingsValue market value of all shares held
 */
public record PortfolioSnapshot(int day, BigDecimal cash, BigDecimal holdingsValue) {

    /** Validates the day and rounds both amounts to 2 decimals. */
    public PortfolioSnapshot {
        if (day < 0) {
            throw new IllegalArgumentException("Day cannot be negative");
        }
        cash = Money.round(cash);
        holdingsValue = Money.round(holdingsValue);
    }

    /** Cash plus holdings. */
    public BigDecimal totalValue() {
        return Money.round(cash.add(holdingsValue));
    }
}
