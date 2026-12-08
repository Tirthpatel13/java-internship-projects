package stocktrading;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * An immutable record of one buy or sell.
 *
 * @param id        sequence number within the portfolio, starting at 1
 * @param type      BUY or SELL
 * @param symbol    ticker symbol of the stock
 * @param quantity  number of shares
 * @param price     price per share at the time of the trade
 * @param day       simulated market day the trade happened on
 * @param timestamp real date and time the trade was made
 */
public record Transaction(int id, TransactionType type, String symbol, int quantity,
                          BigDecimal price, int day, LocalDateTime timestamp) {

    /** Validates the fields, upper-cases the symbol and rounds the price to 2 decimals. */
    public Transaction {
        if (id <= 0) {
            throw new IllegalArgumentException("Transaction id must be positive");
        }
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(timestamp, "timestamp");
        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Symbol cannot be empty");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        if (day < 0) {
            throw new IllegalArgumentException("Day cannot be negative");
        }
        symbol = symbol.trim().toUpperCase();
        price = Money.round(price);
    }

    /** Total value of the trade: price x quantity. */
    public BigDecimal total() {
        return Money.times(price, quantity);
    }
}
