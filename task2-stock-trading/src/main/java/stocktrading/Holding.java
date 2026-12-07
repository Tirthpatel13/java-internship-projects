package stocktrading;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Shares of one stock owned in a portfolio, with their average purchase cost.
 */
public class Holding {

    /** Average cost keeps 4 decimals so repeated buys don't drift from rounding. */
    private static final int COST_SCALE = 4;

    private final String symbol;
    private int quantity;
    private BigDecimal averageCost;

    public Holding(String symbol, int quantity, BigDecimal averageCost) {
        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Symbol cannot be empty");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (averageCost == null || averageCost.signum() <= 0) {
            throw new IllegalArgumentException("Average cost must be greater than zero");
        }
        this.symbol = symbol.trim().toUpperCase();
        this.quantity = quantity;
        this.averageCost = averageCost.setScale(COST_SCALE, RoundingMode.HALF_UP);
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getAverageCost() {
        return averageCost;
    }

    /** Total amount paid for the shares still held. */
    public BigDecimal getCostBasis() {
        return Money.times(averageCost, quantity);
    }

    /** What the shares are worth at the given price. */
    public BigDecimal marketValue(BigDecimal currentPrice) {
        return Money.times(currentPrice, quantity);
    }

    /** Profit or loss if the shares were sold at the given price. */
    public BigDecimal unrealizedProfit(BigDecimal currentPrice) {
        return marketValue(currentPrice).subtract(getCostBasis());
    }

    /** Unrealized profit or loss as a percentage of the cost basis. */
    public BigDecimal unrealizedPercent(BigDecimal currentPrice) {
        return Money.percent(unrealizedProfit(currentPrice), getCostBasis());
    }

    /** Adds shares bought at the given price and updates the weighted average cost. */
    void add(int shares, BigDecimal price) {
        if (shares <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        BigDecimal totalCost = averageCost.multiply(BigDecimal.valueOf(quantity))
                .add(price.multiply(BigDecimal.valueOf(shares)));
        quantity += shares;
        averageCost = totalCost.divide(BigDecimal.valueOf(quantity), COST_SCALE, RoundingMode.HALF_UP);
    }

    /** Removes sold shares. The average cost of the remaining shares does not change. */
    void remove(int shares) {
        if (shares <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (shares > quantity) {
            throw new IllegalArgumentException("Cannot remove " + shares + " shares, only " + quantity + " held");
        }
        quantity -= shares;
    }

    @Override
    public String toString() {
        return symbol + " x" + quantity + " @ " + Money.round(averageCost);
    }
}
