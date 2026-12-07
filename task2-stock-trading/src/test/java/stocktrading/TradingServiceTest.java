package stocktrading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class TradingServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-03T09:30:00Z"), ZoneOffset.UTC);

    private Market market;
    private TradingService service;
    private User user;
    private Stock acme;

    @BeforeEach
    void setUp() {
        market = new Market(new Random(1));
        acme = new Stock("ACME", "Acme Corp", "Test", Money.of("100"), 0.05);
        market.addStock(acme);
        service = new TradingService(market, CLOCK);
        user = new User("Asha", Money.of("1000"));
    }

    @Test
    void buyDeductsCashAndAddsShares() {
        Transaction tx = service.buy(user, "acme", 3);

        assertEquals(TransactionType.BUY, tx.type());
        assertEquals(Money.of("300"), tx.total());
        assertEquals(LocalDateTime.of(2026, 12, 3, 9, 30), tx.timestamp());
        assertEquals(Money.of("700"), user.getCash());
        assertEquals(3, user.getPortfolio().quantityOf("ACME"));
    }

    @Test
    void sellAddsCashAtCurrentPrice() {
        service.buy(user, "ACME", 5);           // 500 spent
        acme.updatePrice(Money.of("120"));
        Transaction tx = service.sell(user, "ACME", 2);

        assertEquals(Money.of("240"), tx.total());
        assertEquals(Money.of("740"), user.getCash());
        assertEquals(3, user.getPortfolio().quantityOf("ACME"));
    }

    @Test
    void buyingMoreThanCashAllowsThrows() {
        InsufficientFundsException e = assertThrows(InsufficientFundsException.class,
                () -> service.buy(user, "ACME", 11));
        assertEquals(Money.of("1100"), e.getRequired());
        assertEquals(Money.of("1000"), user.getCash());
        assertTrue(user.getPortfolio().getTransactions().isEmpty());
    }

    @Test
    void canSpendExactlyAllCash() {
        service.buy(user, "ACME", 10);
        assertEquals(Money.ZERO, user.getCash());
    }

    @Test
    void sellingMoreThanOwnedThrows() {
        service.buy(user, "ACME", 2);
        InsufficientSharesException e = assertThrows(InsufficientSharesException.class,
                () -> service.sell(user, "ACME", 3));
        assertEquals(2, e.getOwned());
        assertEquals(Money.of("800"), user.getCash());
    }

    @Test
    void unknownSymbolThrows() {
        assertThrows(StockNotFoundException.class, () -> service.buy(user, "NOPE", 1));
        assertThrows(StockNotFoundException.class, () -> service.sell(user, "NOPE", 1));
    }

    @Test
    void quantityMustBePositive() {
        assertThrows(TradingException.class, () -> service.buy(user, "ACME", 0));
        assertThrows(TradingException.class, () -> service.sell(user, "ACME", -1));
    }

    @Test
    void tradesRecordTheMarketDay() {
        market.advanceDays(3);
        Transaction tx = service.buy(user, "ACME", 1);
        assertEquals(3, tx.day());
    }

    @Test
    void calculatesMaxAffordableShares() {
        assertEquals(10, service.maxAffordable(user, "ACME"));
        acme.updatePrice(Money.of("333"));
        assertEquals(3, service.maxAffordable(user, "ACME"));
    }
}
