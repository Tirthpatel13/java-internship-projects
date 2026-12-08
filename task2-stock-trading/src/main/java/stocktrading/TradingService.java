package stocktrading;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Carries out buy and sell orders at the current market price,
 * checking cash and share balances first.
 */
public class TradingService {

    private final Market market;
    private final Clock clock;

    /** Trades on the given market, timestamping transactions with the system clock. */
    public TradingService(Market market) {
        this(market, Clock.systemDefaultZone());
    }

    /** The clock sets transaction timestamps; tests pass a fixed clock. */
    public TradingService(Market market, Clock clock) {
        this.market = market;
        this.clock = clock;
    }

    /** The market this service trades on. */
    public Market getMarket() {
        return market;
    }

    /**
     * Buys shares at the current price.
     *
     * @throws StockNotFoundException     if the symbol is not listed
     * @throws InsufficientFundsException if the user cannot afford the order
     * @throws TradingException           if the quantity is not positive
     */
    public Transaction buy(User user, String symbol, int quantity) {
        requirePositive(quantity);
        Stock stock = findStock(symbol);
        BigDecimal cost = Money.times(stock.getPrice(), quantity);
        if (cost.compareTo(user.getCash()) > 0) {
            throw new InsufficientFundsException(cost, user.getCash());
        }
        user.withdraw(cost);
        Transaction tx = user.getPortfolio().recordBuy(stock.getSymbol(), quantity, stock.getPrice(),
                market.getDay(), now());
        user.recordSnapshot(market);
        return tx;
    }

    /**
     * Sells shares at the current price.
     *
     * @throws StockNotFoundException       if the symbol is not listed
     * @throws InsufficientSharesException if the user owns fewer shares than requested
     * @throws TradingException             if the quantity is not positive
     */
    public Transaction sell(User user, String symbol, int quantity) {
        requirePositive(quantity);
        Stock stock = findStock(symbol);
        int owned = user.getPortfolio().quantityOf(stock.getSymbol());
        if (quantity > owned) {
            throw new InsufficientSharesException(stock.getSymbol(), quantity, owned);
        }
        Transaction tx = user.getPortfolio().recordSell(stock.getSymbol(), quantity, stock.getPrice(),
                market.getDay(), now());
        user.deposit(tx.total());
        user.recordSnapshot(market);
        return tx;
    }

    /** Moves the market forward the given number of days, recording the user's value each day. */
    public void advanceDays(User user, int days) {
        if (days < 0) {
            throw new IllegalArgumentException("Days cannot be negative");
        }
        for (int i = 0; i < days; i++) {
            market.nextDay();
            user.recordSnapshot(market);
        }
    }

    /** The most whole shares of a stock the user can afford right now. */
    public int maxAffordable(User user, String symbol) {
        Stock stock = findStock(symbol);
        return user.getCash().divide(stock.getPrice(), 0, RoundingMode.DOWN).intValue();
    }

    private Stock findStock(String symbol) {
        return market.getStock(symbol).orElseThrow(() -> new StockNotFoundException(symbol));
    }

    private static void requirePositive(int quantity) {
        if (quantity <= 0) {
            throw new TradingException("Quantity must be at least 1.");
        }
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock).withNano(0);
    }
}
