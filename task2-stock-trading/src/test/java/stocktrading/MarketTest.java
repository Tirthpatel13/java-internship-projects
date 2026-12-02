package stocktrading;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class MarketTest {

    @Test
    void loadsSampleStocks() {
        Market market = Market.withSampleStocks(new Random(1));
        assertEquals(10, market.getStocks().size());
        assertEquals(0, market.getDay());
    }

    @Test
    void findsStocksIgnoringCase() {
        Market market = Market.withSampleStocks(new Random(1));
        assertTrue(market.getStock("nova").isPresent());
        assertTrue(market.getStock(" NOVA ").isPresent());
        assertTrue(market.getStock("XXXX").isEmpty());
        assertTrue(market.getStock(null).isEmpty());
    }

    @Test
    void rejectsDuplicateSymbols() {
        Market market = new Market(new Random(1));
        market.addStock(new Stock("ABC", "Abc Ltd", "", new BigDecimal("10"), 0.1));
        assertThrows(IllegalArgumentException.class,
                () -> market.addStock(new Stock("abc", "Other", "", new BigDecimal("20"), 0.1)));
    }

    @Test
    void nextDayMovesPricesWithinVolatility() {
        Market market = Market.withSampleStocks(new Random(42));
        for (int day = 0; day < 50; day++) {
            market.nextDay();
            for (Stock s : market.getStocks()) {
                double movePct = Math.abs(s.getChangePercent().doubleValue());
                // allow a little slack for rounding to 2 decimals
                assertTrue(movePct <= s.getVolatility() * 100 + 0.05,
                        s.getSymbol() + " moved " + movePct + "%");
            }
        }
        assertEquals(50, market.getDay());
        market.getStocks().forEach(s -> assertEquals(51, s.getPriceHistory().size()));
    }

    @Test
    void sameSeedGivesSamePrices() {
        Market a = Market.withSampleStocks(new Random(7));
        Market b = Market.withSampleStocks(new Random(7));
        a.advanceDays(30);
        b.advanceDays(30);
        for (int i = 0; i < a.getStocks().size(); i++) {
            assertEquals(a.getStocks().get(i).getPrice(), b.getStocks().get(i).getPrice());
        }
    }

    @Test
    void pricesNeverDropBelowMinimum() {
        Market market = new Market(new Random(3));
        market.addStock(new Stock("PENY", "Penny Co", "", new BigDecimal("0.02"), 0.9));
        market.advanceDays(500);
        assertTrue(market.getStock("PENY").get().getPrice().compareTo(Market.MIN_PRICE) >= 0);
    }

    @Test
    void rejectsNegativeDays() {
        Market market = new Market(new Random(1));
        assertThrows(IllegalArgumentException.class, () -> market.advanceDays(-1));
    }
}
