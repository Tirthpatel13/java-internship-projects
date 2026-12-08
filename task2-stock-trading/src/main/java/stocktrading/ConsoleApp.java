package stocktrading;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.Scanner;

/**
 * Menu-driven console interface for the stock trading platform.
 */
public class ConsoleApp {

    /** Thrown when the input stream ends, so the app can exit cleanly. */
    private static class InputClosedException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private static final int HISTORY_DAYS = 15;

    private final TradingService service;
    private final Market market;
    private final User user;
    private final Scanner in;
    private final PrintStream out;
    /** Where to save the session; null means saving is turned off. */
    private final FileStorage storage;

    /** Creates the app without saving (used by tests). */
    public ConsoleApp(TradingService service, User user, Scanner in, PrintStream out) {
        this(service, user, in, out, null);
    }

    /** Creates the app; when {@code storage} is not null the session can be saved and is saved on exit. */
    public ConsoleApp(TradingService service, User user, Scanner in, PrintStream out, FileStorage storage) {
        this.service = service;
        this.market = service.getMarket();
        this.user = user;
        this.in = in;
        this.out = out;
        this.storage = storage;
    }

    /** Shows the menu repeatedly until the user exits or the input ends. */
    public void run() {
        out.println("Welcome, " + user.getName() + "! Cash available: " + Money.format(user.getCash()));
        if (user.getSnapshots().isEmpty()) {
            user.recordSnapshot(market);
        }
        try {
            boolean running = true;
            while (running) {
                out.println();
                printMenu();
                int choice = readInt("Choose an option: ", 0, storage == null ? 9 : 10);
                out.println();
                running = handle(choice);
            }
        } catch (InputClosedException e) {
            out.println();
        }
        if (storage != null) {
            save();
        }
        out.println("Goodbye!");
    }

    private void save() {
        try {
            storage.save(market, user);
            out.println("Saved to " + storage.getFolder().toAbsolutePath() + ".");
        } catch (StorageException e) {
            out.println(e.getMessage());
        }
    }

    private void printMenu() {
        out.println("---------- STOCK TRADING (Day " + market.getDay() + ") ----------");
        out.println("1. View market");
        out.println("2. View stock details");
        out.println("3. Buy shares");
        out.println("4. Sell shares");
        out.println("5. View portfolio");
        out.println("6. Transaction history");
        out.println("7. Portfolio performance");
        out.println("8. Next trading day");
        out.println("9. Skip several days");
        if (storage != null) {
            out.println("10. Save");
            out.println("0. Save and exit");
        } else {
            out.println("0. Exit");
        }
    }

    private boolean handle(int choice) {
        switch (choice) {
            case 1 -> out.print(ReportPrinter.marketTable(market));
            case 2 -> viewStock();
            case 3 -> buy();
            case 4 -> sell();
            case 5 -> out.print(ReportPrinter.portfolio(user, market));
            case 6 -> out.print(ReportPrinter.transactionHistory(user));
            case 7 -> out.print(ReportPrinter.performance(user, market, HISTORY_DAYS));
            case 8 -> advance(1);
            case 9 -> advance(readInt("How many days (1-365)? ", 1, 365));
            case 10 -> save();
            case 0 -> {
                return false;
            }
            default -> out.println("Unknown option.");
        }
        return true;
    }

    private void viewStock() {
        selectStock().ifPresent(s -> out.print(ReportPrinter.stockDetails(s, HISTORY_DAYS)));
    }

    private void buy() {
        Optional<Stock> selected = selectStock();
        if (selected.isEmpty()) {
            return;
        }
        Stock stock = selected.get();
        int max = service.maxAffordable(user, stock.getSymbol());
        out.println(stock.getSymbol() + " costs " + Money.format(stock.getPrice()) + " per share. You have "
                + Money.format(user.getCash()) + " (enough for " + max + " share" + (max == 1 ? "" : "s") + ").");
        if (max == 0) {
            out.println("You can't afford any shares of " + stock.getSymbol() + ".");
            return;
        }
        int quantity = readInt("Quantity to buy (1-" + max + ", 0 to cancel): ", 0, max);
        if (quantity == 0) {
            out.println("Cancelled.");
            return;
        }
        BigDecimal cost = Money.times(stock.getPrice(), quantity);
        if (!readYesNo("Buy " + quantity + " " + stock.getSymbol() + " for " + Money.format(cost) + "? (y/n): ")) {
            out.println("Cancelled.");
            return;
        }
        try {
            Transaction tx = service.buy(user, stock.getSymbol(), quantity);
            out.println("Bought " + tx.quantity() + " " + tx.symbol() + " @ " + Money.format(tx.price())
                    + ". Cash left: " + Money.format(user.getCash()));
        } catch (TradingException e) {
            out.println(e.getMessage());
        }
    }

    private void sell() {
        Portfolio portfolio = user.getPortfolio();
        if (portfolio.isEmpty()) {
            out.println("You don't own any shares to sell.");
            return;
        }
        for (Holding h : portfolio.getHoldings()) {
            out.println("  " + h.getSymbol() + " - " + h.getQuantity() + " shares @ "
                    + Money.format(Portfolio.currentPrice(h, market)));
        }
        String symbol = readLine("Symbol to sell (blank to cancel): ").trim().toUpperCase();
        if (symbol.isEmpty()) {
            return;
        }
        int owned = portfolio.quantityOf(symbol);
        if (owned == 0) {
            out.println("You don't own any " + symbol + ".");
            return;
        }
        int quantity = readInt("Quantity to sell (1-" + owned + ", 0 to cancel): ", 0, owned);
        if (quantity == 0) {
            out.println("Cancelled.");
            return;
        }
        try {
            Transaction tx = service.sell(user, symbol, quantity);
            out.println("Sold " + tx.quantity() + " " + tx.symbol() + " @ " + Money.format(tx.price())
                    + " for " + Money.format(tx.total()) + ". Cash now: " + Money.format(user.getCash()));
        } catch (TradingException e) {
            out.println(e.getMessage());
        }
    }

    private void advance(int days) {
        BigDecimal before = user.totalValue(market);
        service.advanceDays(user, days);
        BigDecimal after = user.totalValue(market);
        out.println("Market moved forward " + days + " day" + (days == 1 ? "" : "s") + ". It is now day "
                + market.getDay() + ".");
        out.println("Your total value: " + Money.format(after) + " ("
                + Money.formatSigned(after.subtract(before)) + ")");
    }

    // ---------- input helpers ----------

    private Optional<Stock> selectStock() {
        String symbol = readLine("Stock symbol (blank to cancel, ? to list): ").trim();
        if (symbol.equals("?")) {
            out.print(ReportPrinter.marketTable(market));
            symbol = readLine("Stock symbol (blank to cancel): ").trim();
        }
        if (symbol.isEmpty()) {
            return Optional.empty();
        }
        Optional<Stock> stock = market.getStock(symbol);
        if (stock.isEmpty()) {
            out.println("No stock with symbol '" + symbol.toUpperCase() + "'.");
        }
        return stock;
    }

    private String readLine(String prompt) {
        out.print(prompt);
        if (!in.hasNextLine()) {
            throw new InputClosedException();
        }
        // Strip a byte-order mark that some shells add when piping input.
        return in.nextLine().replace("﻿", "");
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt).trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // fall through to the error message
            }
            out.println(max == Integer.MAX_VALUE
                    ? "Please enter a whole number of at least " + min + "."
                    : "Please enter a number from " + min + " to " + max + ".");
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            String line = readLine(prompt).trim().toLowerCase();
            if (line.equals("y") || line.equals("yes")) return true;
            if (line.equals("n") || line.equals("no")) return false;
            out.println("Please answer y or n.");
        }
    }
}
