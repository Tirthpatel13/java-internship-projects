package stocktrading;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * The stocks a user owns and the full history of their trades.
 */
public class Portfolio {

    private final Map<String, Holding> holdings = new TreeMap<>();
    private final List<Transaction> transactions = new ArrayList<>();
    private BigDecimal realizedProfit = Money.ZERO;

    /** Creates an empty portfolio with no holdings or transactions. */
    public Portfolio() {
    }

    /** The holding for a symbol (any case), if any shares are owned. */
    public Optional<Holding> getHolding(String symbol) {
        return Optional.ofNullable(holdings.get(normalise(symbol)));
    }

    /** Holdings sorted by symbol. */
    public List<Holding> getHoldings() {
        return List.copyOf(holdings.values());
    }

    /** Number of shares owned of a symbol, or 0. */
    public int quantityOf(String symbol) {
        return getHolding(symbol).map(Holding::getQuantity).orElse(0);
    }

    /** True when no shares are owned. */
    public boolean isEmpty() {
        return holdings.isEmpty();
    }

    /** All trades, oldest first. */
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /** Profit or loss locked in by all sales so far (sale price minus average cost). */
    public BigDecimal getRealizedProfit() {
        return realizedProfit;
    }

    /** Market value of all holdings at current market prices. */
    public BigDecimal marketValue(Market market) {
        BigDecimal total = Money.ZERO;
        for (Holding h : holdings.values()) {
            total = total.add(h.marketValue(currentPrice(h, market)));
        }
        return Money.round(total);
    }

    /** What was paid for all shares currently held. */
    public BigDecimal costBasis() {
        BigDecimal total = Money.ZERO;
        for (Holding h : holdings.values()) {
            total = total.add(h.getCostBasis());
        }
        return Money.round(total);
    }

    /** Profit or loss on shares still held, at current market prices. */
    public BigDecimal unrealizedProfit(Market market) {
        return marketValue(market).subtract(costBasis());
    }

    /** Current price of a holding's stock; falls back to its average cost if delisted. */
    static BigDecimal currentPrice(Holding holding, Market market) {
        return market.getStock(holding.getSymbol())
                .map(Stock::getPrice)
                .orElse(Money.round(holding.getAverageCost()));
    }

    /** Adds shares and logs a BUY transaction. Cash is handled by the caller. */
    Transaction recordBuy(String symbol, int quantity, BigDecimal price, int day, LocalDateTime time) {
        Transaction tx = new Transaction(nextId(), TransactionType.BUY, symbol, quantity, price, day, time);
        Holding holding = holdings.get(tx.symbol());
        if (holding == null) {
            holdings.put(tx.symbol(), new Holding(tx.symbol(), quantity, tx.price()));
        } else {
            holding.add(quantity, tx.price());
        }
        transactions.add(tx);
        return tx;
    }

    /** Removes shares and logs a SELL transaction. Cash is handled by the caller. */
    Transaction recordSell(String symbol, int quantity, BigDecimal price, int day, LocalDateTime time) {
        Holding holding = holdings.get(normalise(symbol));
        if (holding == null || holding.getQuantity() < quantity) {
            throw new IllegalArgumentException("Not enough shares of " + normalise(symbol) + " to sell");
        }
        Transaction tx = new Transaction(nextId(), TransactionType.SELL, symbol, quantity, price, day, time);
        BigDecimal profit = tx.total().subtract(Money.times(holding.getAverageCost(), quantity));
        realizedProfit = Money.round(realizedProfit.add(profit));
        holding.remove(quantity);
        if (holding.getQuantity() == 0) {
            holdings.remove(tx.symbol());
        }
        transactions.add(tx);
        return tx;
    }

    /** Replaces the contents with saved data when loading from a file. */
    void restore(List<Holding> savedHoldings, List<Transaction> savedTransactions, BigDecimal savedRealizedProfit) {
        holdings.clear();
        for (Holding h : savedHoldings) {
            holdings.put(h.getSymbol(), h);
        }
        transactions.clear();
        transactions.addAll(savedTransactions);
        realizedProfit = Money.round(savedRealizedProfit);
    }

    private int nextId() {
        return transactions.size() + 1;
    }

    private static String normalise(String symbol) {
        return symbol == null ? "" : symbol.trim().toUpperCase();
    }
}
