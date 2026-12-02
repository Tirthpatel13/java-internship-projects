package stocktrading;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class StockTest {

    private static Stock sample() {
        return new Stock("nova", " Nova Technologies ", "Technology", new BigDecimal("100"), 0.05);
    }

    @Test
    void normalisesSymbolNameAndPrice() {
        Stock s = sample();
        assertEquals("NOVA", s.getSymbol());
        assertEquals("Nova Technologies", s.getName());
        assertEquals(new BigDecimal("100.00"), s.getPrice());
    }

    @Test
    void newStockHasNoChange() {
        Stock s = sample();
        assertEquals(s.getPrice(), s.getPreviousPrice());
        assertEquals(0, s.getChange().signum());
        assertEquals(0, s.getChangePercent().signum());
    }

    @Test
    void tracksChangeAndHistory() {
        Stock s = sample();
        s.updatePrice(new BigDecimal("110"));
        s.updatePrice(new BigDecimal("99"));

        assertEquals(new BigDecimal("99.00"), s.getPrice());
        assertEquals(new BigDecimal("110.00"), s.getPreviousPrice());
        assertEquals(new BigDecimal("-11.00"), s.getChange());
        assertEquals(new BigDecimal("-10.00"), s.getChangePercent());
        assertEquals(3, s.getPriceHistory().size());
        assertEquals(new BigDecimal("110.00"), s.getHighestPrice());
        assertEquals(new BigDecimal("99.00"), s.getLowestPrice());
    }

    @Test
    void roundsPricesToTwoDecimals() {
        Stock s = sample();
        s.updatePrice(new BigDecimal("12.345"));
        assertEquals(new BigDecimal("12.35"), s.getPrice());
    }

    @Test
    void rejectsInvalidValues() {
        BigDecimal price = new BigDecimal("10");
        assertThrows(IllegalArgumentException.class, () -> new Stock(" ", "X", "", price, 0.1));
        assertThrows(IllegalArgumentException.class, () -> new Stock("X", "", "", price, 0.1));
        assertThrows(IllegalArgumentException.class, () -> new Stock("X", "X", "", BigDecimal.ZERO, 0.1));
        assertThrows(IllegalArgumentException.class, () -> new Stock("X", "X", "", price, 1.5));
        assertThrows(IllegalArgumentException.class, () -> sample().updatePrice(new BigDecimal("-1")));
    }

    @Test
    void historyIsReadOnly() {
        Stock s = sample();
        assertThrows(UnsupportedOperationException.class, () -> s.getPriceHistory().add(BigDecimal.ONE));
    }
}
