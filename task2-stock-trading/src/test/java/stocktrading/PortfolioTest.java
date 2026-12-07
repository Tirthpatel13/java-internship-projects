package stocktrading;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PortfolioTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 2, 10, 0);

    @Test
    void buyingCreatesHoldingAndTransaction() {
        Portfolio p = new Portfolio();
        Transaction tx = p.recordBuy("nova", 10, Money.of("100"), 0, NOW);

        assertEquals(1, tx.id());
        assertEquals(TransactionType.BUY, tx.type());
        assertEquals("NOVA", tx.symbol());
        assertEquals(Money.of("1000"), tx.total());
        assertEquals(10, p.quantityOf("NOVA"));
        assertEquals(1, p.getTransactions().size());
    }

    @Test
    void repeatedBuysAverageTheCost() {
        Portfolio p = new Portfolio();
        p.recordBuy("NOVA", 10, Money.of("100"), 0, NOW);
        p.recordBuy("NOVA", 30, Money.of("120"), 1, NOW);

        Holding h = p.getHolding("NOVA").orElseThrow();
        assertEquals(40, h.getQuantity());
        assertEquals(0, new BigDecimal("115").compareTo(h.getAverageCost()));
        assertEquals(Money.of("4600"), h.getCostBasis());
    }

    @Test
    void sellingReducesAndThenRemovesHolding() {
        Portfolio p = new Portfolio();
        p.recordBuy("NOVA", 10, Money.of("100"), 0, NOW);

        Transaction sell = p.recordSell("NOVA", 4, Money.of("110"), 1, NOW);
        assertEquals(2, sell.id());
        assertEquals(6, p.quantityOf("NOVA"));

        p.recordSell("nova", 6, Money.of("90"), 2, NOW);
        assertTrue(p.getHolding("NOVA").isEmpty());
        assertTrue(p.isEmpty());
        assertEquals(3, p.getTransactions().size());
    }

    @Test
    void cannotSellMoreThanHeld() {
        Portfolio p = new Portfolio();
        p.recordBuy("NOVA", 5, Money.of("100"), 0, NOW);
        assertThrows(IllegalArgumentException.class, () -> p.recordSell("NOVA", 6, Money.of("100"), 0, NOW));
        assertThrows(IllegalArgumentException.class, () -> p.recordSell("BLUE", 1, Money.of("100"), 0, NOW));
        assertEquals(1, p.getTransactions().size());
    }

    @Test
    void holdingsAreSortedBySymbol() {
        Portfolio p = new Portfolio();
        p.recordBuy("SOLR", 1, Money.of("10"), 0, NOW);
        p.recordBuy("BLUE", 1, Money.of("10"), 0, NOW);
        p.recordBuy("NOVA", 1, Money.of("10"), 0, NOW);

        assertEquals("BLUE", p.getHoldings().get(0).getSymbol());
        assertEquals("SOLR", p.getHoldings().get(2).getSymbol());
    }

    @Test
    void transactionRejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(1, TransactionType.BUY, "NOVA", 0, Money.of("10"), 0, NOW));
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(1, TransactionType.BUY, "NOVA", 1, Money.ZERO, 0, NOW));
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(0, TransactionType.BUY, "NOVA", 1, Money.of("10"), 0, NOW));
    }
}
