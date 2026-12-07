package stocktrading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleAppTest {

    @TempDir
    Path dir;

    private Market market;
    private TradingService service;
    private User user;

    @BeforeEach
    void setUp() {
        market = new Market(new Random(1));
        market.addStock(new Stock("ACME", "Acme Corp", "Test", Money.of("100"), 0.05));
        market.addStock(new Stock("BETA", "Beta Ltd", "Test", Money.of("50"), 0.05));
        service = new TradingService(market);
        user = new User("Asha", Money.of("1000"));
    }

    private String run(String input) {
        return run(input, null);
    }

    private String run(String input, FileStorage storage) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        new ConsoleApp(service, user, new Scanner(input), out, storage).run();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void buysSharesAfterConfirmation() {
        String output = run("3\nacme\n3\ny\n0\n");

        assertEquals(3, user.getPortfolio().quantityOf("ACME"));
        assertEquals(Money.of("700"), user.getCash());
        assertTrue(output.contains("enough for 10 shares"));
        assertTrue(output.contains("Bought 3 ACME @ 100.00"));
    }

    @Test
    void cancellingABuyChangesNothing() {
        String output = run("3\nACME\n2\nn\n0\n");

        assertTrue(user.getPortfolio().isEmpty());
        assertEquals(Money.of("1000"), user.getCash());
        assertTrue(output.contains("Cancelled."));
    }

    @Test
    void cannotBuyMoreThanAffordable() {
        String output = run("3\nACME\n11\n10\ny\n0\n");

        assertTrue(output.contains("Please enter a number from 0 to 10."));
        assertEquals(10, user.getPortfolio().quantityOf("ACME"));
        assertEquals(Money.ZERO, user.getCash());
    }

    @Test
    void sellsShares() {
        service.buy(user, "BETA", 4);
        String output = run("4\nBETA\n3\n0\n");

        assertEquals(1, user.getPortfolio().quantityOf("BETA"));
        assertEquals(Money.of("950"), user.getCash());
        assertTrue(output.contains("Sold 3 BETA @ 50.00 for 150.00"));
    }

    @Test
    void sellingStockYouDontOwnIsRejected() {
        service.buy(user, "BETA", 1);
        String output = run("4\nACME\n0\n");

        assertTrue(output.contains("You don't own any ACME."));
        assertEquals(1, user.getPortfolio().getTransactions().size());
    }

    @Test
    void unknownSymbolIsReported() {
        String output = run("2\nZZZZ\n0\n");
        assertTrue(output.contains("No stock with symbol 'ZZZZ'."));
    }

    @Test
    void advancingDaysUpdatesMarketAndHistory() {
        String output = run("8\n9\n4\n0\n");

        assertEquals(5, market.getDay());
        assertEquals(6, user.getSnapshots().size());   // day 0 to day 5
        assertTrue(output.contains("It is now day 5."));
    }

    @Test
    void showsAllReportScreens() {
        String output = run("1\n5\n6\n7\n0\n");

        assertTrue(output.contains("MARKET - DAY 0"));
        assertTrue(output.contains("PORTFOLIO - Asha"));
        assertTrue(output.contains("No transactions yet."));
        assertTrue(output.contains("PORTFOLIO PERFORMANCE"));
    }

    @Test
    void handlesInvalidMenuInputAndEndOfInput() {
        String output = run("hello\n42\n");

        assertTrue(output.contains("Please enter a number from 0 to 9."));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void savesOnRequestAndOnExit() {
        FileStorage storage = new FileStorage(dir.resolve("data"));
        String output = run("3\nACME\n2\ny\n10\n0\n", storage);

        assertTrue(storage.hasSavedSession());
        assertEquals(2, output.split("Saved to ", -1).length - 1);
        User loaded = storage.load(new Random()).orElseThrow().user();
        assertEquals(2, loaded.getPortfolio().quantityOf("ACME"));
    }
}
