package stocktrading;

import java.math.BigDecimal;

/**
 * A trader with a cash balance and a portfolio of stocks.
 */
public class User {

    private final String name;
    private final BigDecimal initialCash;
    private BigDecimal cash;
    private final Portfolio portfolio = new Portfolio();

    public User(String name, BigDecimal initialCash) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if (initialCash == null || initialCash.signum() < 0) {
            throw new IllegalArgumentException("Starting cash cannot be negative");
        }
        this.name = name.trim();
        this.initialCash = Money.round(initialCash);
        this.cash = this.initialCash;
    }

    public String getName() {
        return name;
    }

    /** Cash the user started with, used to measure overall performance. */
    public BigDecimal getInitialCash() {
        return initialCash;
    }

    public BigDecimal getCash() {
        return cash;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    void withdraw(BigDecimal amount) {
        requirePositive(amount);
        if (amount.compareTo(cash) > 0) {
            throw new IllegalArgumentException("Not enough cash");
        }
        cash = Money.round(cash.subtract(amount));
    }

    void deposit(BigDecimal amount) {
        requirePositive(amount);
        cash = Money.round(cash.add(amount));
    }

    private static void requirePositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    @Override
    public String toString() {
        return name + " (cash " + Money.format(cash) + ")";
    }
}
