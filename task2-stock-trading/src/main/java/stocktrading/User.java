package stocktrading;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A trader with a cash balance and a portfolio of stocks.
 */
public class User {

    private final String name;
    private final BigDecimal initialCash;
    private BigDecimal cash;
    private final Portfolio portfolio = new Portfolio();
    private final List<PortfolioSnapshot> snapshots = new ArrayList<>();

    /** Creates a user with an empty portfolio and the given starting cash. */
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

    /** The user's name. */
    public String getName() {
        return name;
    }

    /** Cash the user started with, used to measure overall performance. */
    public BigDecimal getInitialCash() {
        return initialCash;
    }

    /** Cash currently available to spend. */
    public BigDecimal getCash() {
        return cash;
    }

    /** The user's holdings and transaction history. */
    public Portfolio getPortfolio() {
        return portfolio;
    }

    // ---------- performance ----------

    /** Cash plus the market value of all holdings. */
    public BigDecimal totalValue(Market market) {
        return Money.round(cash.add(portfolio.marketValue(market)));
    }

    /** Overall gain or loss compared with the starting cash. */
    public BigDecimal totalProfit(Market market) {
        return totalValue(market).subtract(initialCash);
    }

    /** Overall gain or loss as a percentage of the starting cash. */
    public BigDecimal totalReturnPercent(Market market) {
        return Money.percent(totalProfit(market), initialCash);
    }

    /** End-of-day account values, oldest first (one per market day). */
    public List<PortfolioSnapshot> getSnapshots() {
        return Collections.unmodifiableList(snapshots);
    }

    /**
     * Records the account value for the market's current day. If a snapshot for
     * that day already exists (e.g. after several trades on one day) it is replaced.
     */
    public PortfolioSnapshot recordSnapshot(Market market) {
        PortfolioSnapshot snapshot = new PortfolioSnapshot(market.getDay(), cash, portfolio.marketValue(market));
        if (!snapshots.isEmpty() && snapshots.get(snapshots.size() - 1).day() == snapshot.day()) {
            snapshots.set(snapshots.size() - 1, snapshot);
        } else {
            snapshots.add(snapshot);
        }
        return snapshot;
    }

    /** Restores cash and history when loading from a file. */
    void restore(BigDecimal savedCash, List<PortfolioSnapshot> savedSnapshots) {
        if (savedCash == null || savedCash.signum() < 0) {
            throw new IllegalArgumentException("Cash cannot be negative");
        }
        cash = Money.round(savedCash);
        snapshots.clear();
        snapshots.addAll(savedSnapshots);
    }

    // ---------- cash ----------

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
