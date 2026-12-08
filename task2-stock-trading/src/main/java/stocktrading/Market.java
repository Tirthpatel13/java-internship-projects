package stocktrading;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

/**
 * The simulated stock market. Each call to {@link #nextDay()} moves every
 * stock's price by a random amount within that stock's volatility.
 */
public class Market {

    /** Prices never fall below this, so a stock can't become worthless. */
    static final BigDecimal MIN_PRICE = new BigDecimal("0.01");

    private final Map<String, Stock> stocks = new LinkedHashMap<>();
    private final Random random;
    private int day = 0;

    /** Creates an empty market; {@code random} drives the price moves (pass a seed for repeatable runs). */
    public Market(Random random) {
        this.random = random;
    }

    /** A market pre-loaded with the sample stocks. */
    public static Market withSampleStocks(Random random) {
        Market market = new Market(random);
        for (Stock stock : SampleData.stocks()) {
            market.addStock(stock);
        }
        return market;
    }

    /** Lists a stock on the market; each symbol can only be listed once. */
    public void addStock(Stock stock) {
        if (stocks.containsKey(stock.getSymbol())) {
            throw new IllegalArgumentException("Stock " + stock.getSymbol() + " is already listed");
        }
        stocks.put(stock.getSymbol(), stock);
    }

    /** Case-insensitive lookup by ticker symbol. */
    public Optional<Stock> getStock(String symbol) {
        if (symbol == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(stocks.get(symbol.trim().toUpperCase()));
    }

    /** All listed stocks in the order they were added (read-only). */
    public List<Stock> getStocks() {
        return Collections.unmodifiableList(new ArrayList<>(stocks.values()));
    }

    /** Number of simulated trading days that have passed. */
    public int getDay() {
        return day;
    }

    /** Sets the day counter when loading a saved market. */
    void restoreDay(int savedDay) {
        if (savedDay < 0) {
            throw new IllegalArgumentException("Day cannot be negative");
        }
        this.day = savedDay;
    }

    /** Advances the market by one trading day and updates every price. */
    public void nextDay() {
        for (Stock stock : stocks.values()) {
            stock.updatePrice(simulatePrice(stock));
        }
        day++;
    }

    /** Advances the market by several trading days. */
    public void advanceDays(int days) {
        if (days < 0) {
            throw new IllegalArgumentException("Days cannot be negative");
        }
        for (int i = 0; i < days; i++) {
            nextDay();
        }
    }

    /** Random walk: new price = price x (1 + r), where r is in [-volatility, +volatility]. */
    private BigDecimal simulatePrice(Stock stock) {
        double move = (random.nextDouble() * 2 - 1) * stock.getVolatility();
        BigDecimal newPrice = stock.getPrice()
                .multiply(BigDecimal.valueOf(1 + move))
                .setScale(2, RoundingMode.HALF_UP);
        return newPrice.max(MIN_PRICE);
    }
}
