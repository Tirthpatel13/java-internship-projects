package stocktrading;

import java.math.BigDecimal;

/** Thrown when a user tries to buy shares that cost more than their cash. */
public class InsufficientFundsException extends TradingException {

    private final BigDecimal required;
    private final BigDecimal available;

    public InsufficientFundsException(BigDecimal required, BigDecimal available) {
        super("Not enough cash: this order costs " + Money.format(required)
                + " but you have " + Money.format(available) + ".");
        this.required = required;
        this.available = available;
    }

    public BigDecimal getRequired() {
        return required;
    }

    public BigDecimal getAvailable() {
        return available;
    }
}
