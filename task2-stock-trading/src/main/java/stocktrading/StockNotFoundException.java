package stocktrading;

/** Thrown when a ticker symbol is not listed on the market. */
public class StockNotFoundException extends TradingException {
    private static final long serialVersionUID = 1L;

    /** Creates the error for an unlisted symbol. */
    public StockNotFoundException(String symbol) {
        super("No stock with symbol '" + symbol + "' is listed.");
    }
}
