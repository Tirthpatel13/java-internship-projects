package stocktrading;

/** Thrown when a user tries to sell more shares than they own. */
public class InsufficientSharesException extends TradingException {
    private static final long serialVersionUID = 1L;

    /** Number of shares the user tried to sell. */
    private final int requested;
    /** Number of shares the user actually owns. */
    private final int owned;

    /** Creates the error for selling {@code requested} shares when only {@code owned} are held. */
    public InsufficientSharesException(String symbol, int requested, int owned) {
        super("Not enough shares: you tried to sell " + requested + " " + symbol
                + " but own " + owned + ".");
        this.requested = requested;
        this.owned = owned;
    }

    /** Number of shares the user tried to sell. */
    public int getRequested() {
        return requested;
    }

    /** Number of shares the user actually owns. */
    public int getOwned() {
        return owned;
    }
}
