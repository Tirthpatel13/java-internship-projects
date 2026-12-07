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

    public Optional<Holding> getHolding(String symbol) {
        return Optional.ofNullable(holdings.get(normalise(symbol)));
    }

    /** Holdings sorted by symbol. */
    public List<Holding> getHoldings() {
        return List.copyOf(holdings.values());
    }

    public int quantityOf(String symbol) {
        return getHolding(symbol).map(Holding::getQuantity).orElse(0);
    }

    public boolean isEmpty() {
        return holdings.isEmpty();
    }

    /** All trades, oldest first. */
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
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
        holding.remove(quantity);
        if (holding.getQuantity() == 0) {
            holdings.remove(tx.symbol());
        }
        transactions.add(tx);
        return tx;
    }

    private int nextId() {
        return transactions.size() + 1;
    }

    private static String normalise(String symbol) {
        return symbol == null ? "" : symbol.trim().toUpperCase();
    }
}
