package stocktrading;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageTest {

    @TempDir
    Path dir;

    @Test
    void nothingToLoadBeforeFirstSave() {
        FileStorage storage = new FileStorage(dir.resolve("data"));
        assertFalse(storage.hasSavedSession());
        assertTrue(storage.load(new Random()).isEmpty());
    }

    @Test
    void savesAndLoadsTheWholeSession() {
        Market market = Market.withSampleStocks(new Random(5));
        TradingService service = new TradingService(market);
        User user = new User("Asha | Patel", Money.of("50000"));
        user.recordSnapshot(market);
        service.buy(user, "NOVA", 10);
        service.advanceDays(user, 3);
        service.buy(user, "SOLR", 25);
        service.sell(user, "NOVA", 4);
        service.advanceDays(user, 2);

        FileStorage storage = new FileStorage(dir.resolve("data"));
        storage.save(market, user);
        assertTrue(storage.hasSavedSession());

        FileStorage.SavedSession loaded = storage.load(new Random()).orElseThrow();
        Market m2 = loaded.market();
        User u2 = loaded.user();

        // market
        assertEquals(market.getDay(), m2.getDay());
        assertEquals(market.getStocks().size(), m2.getStocks().size());
        for (Stock s : market.getStocks()) {
            Stock copy = m2.getStock(s.getSymbol()).orElseThrow();
            assertEquals(s.getName(), copy.getName());
            assertEquals(s.getSector(), copy.getSector());
            assertEquals(s.getVolatility(), copy.getVolatility());
            assertEquals(s.getPriceHistory(), copy.getPriceHistory());
        }

        // account
        assertEquals("Asha | Patel", u2.getName());
        assertEquals(user.getInitialCash(), u2.getInitialCash());
        assertEquals(user.getCash(), u2.getCash());
        assertEquals(user.getPortfolio().getRealizedProfit(), u2.getPortfolio().getRealizedProfit());
        assertEquals(user.getPortfolio().getTransactions(), u2.getPortfolio().getTransactions());
        assertEquals(user.getSnapshots(), u2.getSnapshots());
        assertEquals(6, u2.getPortfolio().quantityOf("NOVA"));
        assertEquals(25, u2.getPortfolio().quantityOf("SOLR"));
        assertEquals(user.getPortfolio().getHolding("NOVA").orElseThrow().getAverageCost(),
                u2.getPortfolio().getHolding("NOVA").orElseThrow().getAverageCost());
        assertEquals(user.totalValue(market), u2.totalValue(m2));
    }

    @Test
    void tradingContinuesAfterLoading() {
        Market market = Market.withSampleStocks(new Random(5));
        User user = new User("Asha", Money.of("10000"));
        new TradingService(market).buy(user, "TELE", 2);

        FileStorage storage = new FileStorage(dir);
        storage.save(market, user);
        FileStorage.SavedSession loaded = storage.load(new Random()).orElseThrow();

        TradingService service = new TradingService(loaded.market());
        Transaction next = service.buy(loaded.user(), "TELE", 1);
        assertEquals(2, next.id());
        assertEquals(3, loaded.user().getPortfolio().quantityOf("TELE"));
        service.advanceDays(loaded.user(), 1);
        assertEquals(1, loaded.market().getDay());
    }

    @Test
    void damagedFilesGiveAClearError() throws Exception {
        Path data = dir.resolve("data");
        FileStorage storage = new FileStorage(data);
        storage.save(Market.withSampleStocks(new Random(1)), new User("Asha", Money.of("100")));

        Files.writeString(data.resolve(FileStorage.ACCOUNT_FILE), "USER|Asha|not-a-number|1|0\n",
                StandardCharsets.UTF_8);

        StorageException e = assertThrows(StorageException.class, () -> storage.load(new Random()));
        assertTrue(e.getMessage().startsWith("Saved data is damaged"));
        assertTrue(e.getMessage().contains("account.txt line 1"), e.getMessage());
        assertTrue(e.getMessage().contains("a number was expected"), e.getMessage());
    }

    @Test
    void backsUpDamagedFiles() {
        Path data = dir.resolve("data");
        FileStorage storage = new FileStorage(data);
        storage.save(Market.withSampleStocks(new Random(1)), new User("Asha", Money.of("100")));

        assertEquals(2, storage.backupDamagedFiles().size());
        assertFalse(storage.hasSavedSession());
        assertTrue(Files.exists(data.resolve("market.txt.bak")));
        assertTrue(Files.exists(data.resolve("account.txt.bak")));
    }

    @Test
    void escapingRoundTrips() {
        String tricky = "a|b\\c\\p";
        assertEquals(tricky, FileStorage.unescape(FileStorage.escape(tricky)));
        assertFalse(FileStorage.escape(tricky).contains("|"));
    }
}
