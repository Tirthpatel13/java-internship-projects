package stocktrading;

/** Thrown when a user tries to sell more shares than they own. */
public class InsufficientSharesException extends TradingException {

    private final int requested;
    private final int owned;

    public InsufficientSharesException(String symbol, int requested, int owned) {
        super("Not enough shares: you tried to sell " + requested + " " + symbol
                + " but own " + owned + ".");
        this.requested = requested;
        this.owned = owned;
    }

    public int getRequested() {
        return requested;
    }

    public int getOwned() {
        return owned;
    }
}
