package stocktrading;

import java.math.BigDecimal;

/** Thrown when a user tries to buy shares that cost more than their cash. */
public class InsufficientFundsException extends TradingException {
    private static final long serialVersionUID = 1L;

    /** Cost of the rejected order. */
    private final BigDecimal required;
    /** Cash the user had. */
    private final BigDecimal available;

    /** Creates the error for an order costing {@code required} when only {@code available} cash is left. */
    public InsufficientFundsException(BigDecimal required, BigDecimal available) {
        super("Not enough cash: this order costs " + Money.format(required)
                + " but you have " + Money.format(available) + ".");
        this.required = required;
        this.available = available;
    }

    /** Cost of the rejected order. */
    public BigDecimal getRequired() {
        return required;
    }

    /** Cash the user had. */
    public BigDecimal getAvailable() {
        return available;
    }
}
