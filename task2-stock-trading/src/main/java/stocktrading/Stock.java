package stocktrading;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A stock listed on the simulated market. Prices are kept as BigDecimal
 * (2 decimal places) so money calculations stay exact.
 */
public class Stock {

    private final String symbol;
    private final String name;
    private final String sector;
    /** Maximum daily price move as a fraction, e.g. 0.03 = up to +/-3% per day. */
    private final double volatility;
    private final List<BigDecimal> priceHistory = new ArrayList<>();

    public Stock(String symbol, String name, String sector, BigDecimal initialPrice, double volatility) {
        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Symbol cannot be empty");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if (volatility < 0 || volatility >= 1) {
            throw new IllegalArgumentException("Volatility must be between 0 and 1");
        }
        this.symbol = symbol.trim().toUpperCase();
        this.name = name.trim();
        this.sector = sector == null ? "" : sector.trim();
        this.volatility = volatility;
        priceHistory.add(validPrice(initialPrice));
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public String getSector() {
        return sector;
    }

    public double getVolatility() {
        return volatility;
    }

    /** Current (latest) price. */
    public BigDecimal getPrice() {
        return priceHistory.get(priceHistory.size() - 1);
    }

    /** Price before the latest update, or the current price if it never changed. */
    public BigDecimal getPreviousPrice() {
        int size = priceHistory.size();
        return size > 1 ? priceHistory.get(size - 2) : getPrice();
    }

    /** Change since the previous price, in currency. */
    public BigDecimal getChange() {
        return getPrice().subtract(getPreviousPrice());
    }

    /** Change since the previous price, in percent (2 decimal places). */
    public BigDecimal getChangePercent() {
        BigDecimal previous = getPreviousPrice();
        return getChange()
                .multiply(BigDecimal.valueOf(100))
                .divide(previous, 2, RoundingMode.HALF_UP);
    }

    /** All prices from the listing price up to the current price. */
    public List<BigDecimal> getPriceHistory() {
        return Collections.unmodifiableList(priceHistory);
    }

    public BigDecimal getHighestPrice() {
        return Collections.max(priceHistory);
    }

    public BigDecimal getLowestPrice() {
        return Collections.min(priceHistory);
    }

    /** Records a new price (e.g. at the end of a simulated trading day). */
    public void updatePrice(BigDecimal newPrice) {
        priceHistory.add(validPrice(newPrice));
    }

    private static BigDecimal validPrice(BigDecimal price) {
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return symbol + " (" + name + ") " + getPrice();
    }
}
