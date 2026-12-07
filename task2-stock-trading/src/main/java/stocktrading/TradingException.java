package stocktrading;

/**
 * Base class for errors that stop a trade, with a message meant for the user.
 */
public class TradingException extends RuntimeException {
    public TradingException(String message) {
        super(message);
    }
}
