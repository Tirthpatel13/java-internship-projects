package stocktrading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class PerformanceTest {

    private Market market;
    private Stock acme;
    private Stock beta;
    private TradingService service;
    private User user;

    @BeforeEach
    void setUp() {
        market = new Market(new Random(1));
        acme = new Stock("ACME", "Acme Corp", "Test", Money.of("100"), 0.05);
        beta = new Stock("BETA", "Beta Ltd", "Test", Money.of("50"), 0.05);
        market.addStock(acme);
        market.addStock(beta);
        service = new TradingService(market);
        user = new User("Asha", Money.of("10000"));
    }

    @Test
    void unrealizedProfitFollowsMarketPrice() {
        service.buy(user, "ACME", 10);          // cost 1000
        acme.updatePrice(Money.of("130"));

        Holding h = user.getPortfolio().getHolding("ACME").orElseThrow();
        assertEquals(Money.of("300"), h.unrealizedProfit(acme.getPrice()));
        assertEquals(Money.of("30"), h.unrealizedPercent(acme.getPrice()));
        assertEquals(Money.of("1300"), user.getPortfolio().marketValue(market));
        assertEquals(Money.of("300"), user.getPortfolio().unrealizedProfit(market));
    }

    @Test
    void realizedProfitUsesAverageCost() {
        service.buy(user, "ACME", 10);          // @100
        acme.updatePrice(Money.of("80"));
        service.buy(user, "ACME", 10);          // @80 -> average 90
        acme.updatePrice(Money.of("120"));
        service.sell(user, "ACME", 5);          // (120 - 90) x 5 = 150

        assertEquals(Money.of("150"), user.getPortfolio().getRealizedProfit());

        acme.updatePrice(Money.of("60"));
        service.sell(user, "ACME", 5);          // (60 - 90) x 5 = -150
        assertEquals(Money.of("0"), user.getPortfolio().getRealizedProfit());
    }

    @Test
    void totalValueAndReturnIncludeCashAndHoldings() {
        service.buy(user, "ACME", 20);          // 2000
        service.buy(user, "BETA", 40);          // 2000 -> cash 6000
        acme.updatePrice(Money.of("110"));      // ACME 2200
        beta.updatePrice(Money.of("45"));       // BETA 1800

        assertEquals(Money.of("10000"), user.totalValue(market));
        assertEquals(Money.of("0"), user.totalProfit(market));

        acme.updatePrice(Money.of("150"));      // ACME 3000
        assertEquals(Money.of("10800"), user.totalValue(market));
        assertEquals(Money.of("800"), user.totalProfit(market));
        assertEquals(Money.of("8"), user.totalReturnPercent(market));
    }

    @Test
    void recordsOneSnapshotPerDay() {
        user.recordSnapshot(market);            // day 0
        service.buy(user, "ACME", 1);           // still day 0 -> replaces
        service.buy(user, "BETA", 1);
        assertEquals(1, user.getSnapshots().size());

        service.advanceDays(user, 5);
        List<PortfolioSnapshot> snaps = user.getSnapshots();
        assertEquals(6, snaps.size());
        for (int i = 0; i < snaps.size(); i++) {
            assertEquals(i, snaps.get(i).day());
        }
        PortfolioSnapshot last = snaps.get(snaps.size() - 1);
        assertEquals(user.totalValue(market), last.totalValue());
        assertEquals(user.getCash(), last.cash());
    }

    @Test
    void emptyPortfolioIsWorthItsCash() {
        assertEquals(Money.ZERO, user.getPortfolio().marketValue(market));
        assertEquals(Money.of("10000"), user.totalValue(market));
        assertEquals(Money.ZERO, user.totalReturnPercent(market));
    }
}
