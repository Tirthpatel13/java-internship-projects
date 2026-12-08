package stocktrading;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Builds the text screens shown by the console app.
 */
public final class ReportPrinter {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int MAX_BAR = 30;

    private ReportPrinter() {
    }

    /** Every listed stock with its price and change since the previous day. */
    public static String marketTable(Market market) {
        String row = "%-6s %-22s %-11s %12s %10s %8s%n";
        StringBuilder sb = new StringBuilder();
        sb.append(title("MARKET - DAY " + market.getDay(), 74));
        sb.append(String.format(Locale.US, row, "Symbol", "Company", "Sector", "Price", "Change", "Change%"));
        sb.append(line(74));
        for (Stock s : market.getStocks()) {
            sb.append(String.format(Locale.US, row,
                    s.getSymbol(), cut(s.getName(), 22), cut(s.getSector(), 11),
                    Money.format(s.getPrice()), Money.formatSigned(s.getChange()),
                    signedPercent(s.getChangePercent())));
        }
        return sb.toString();
    }

    /** One stock's details and its most recent prices. */
    public static String stockDetails(Stock s, int lastDays) {
        StringBuilder sb = new StringBuilder();
        sb.append(title(s.getSymbol() + " - " + s.getName(), 44));
        sb.append(String.format(Locale.US, "Sector        : %s%n", s.getSector()));
        sb.append(String.format(Locale.US, "Price         : %s (%s, %s)%n", Money.format(s.getPrice()),
                Money.formatSigned(s.getChange()), signedPercent(s.getChangePercent())));
        sb.append(String.format(Locale.US, "Highest price : %s%n", Money.format(s.getHighestPrice())));
        sb.append(String.format(Locale.US, "Lowest price  : %s%n", Money.format(s.getLowestPrice())));
        sb.append(String.format(Locale.US, "Daily range   : up to +/-%.1f%%%n", s.getVolatility() * 100));

        List<BigDecimal> history = s.getPriceHistory();
        int from = Math.max(0, history.size() - lastDays);
        sb.append(String.format("Price history (last %d day%s):%n", history.size() - from,
                history.size() - from == 1 ? "" : "s"));
        BigDecimal min = minOf(history.subList(from, history.size()));
        BigDecimal max = maxOf(history.subList(from, history.size()));
        for (int day = from; day < history.size(); day++) {
            BigDecimal price = history.get(day);
            sb.append(String.format(Locale.US, "  Day %3d  %12s  %s%n", day, Money.format(price), bar(price, min, max)));
        }
        return sb.toString();
    }

    /** Holdings with profit/loss, followed by account totals. */
    public static String portfolio(User user, Market market) {
        Portfolio p = user.getPortfolio();
        StringBuilder sb = new StringBuilder();
        sb.append(title("PORTFOLIO - " + user.getName() + " (day " + market.getDay() + ")", 82));
        if (p.isEmpty()) {
            sb.append(p.getTransactions().isEmpty()
                    ? "You don't own any shares yet.\n"
                    : "You don't own any shares right now.\n");
        } else {
            String row = "%-6s %6s %12s %12s %14s %13s %8s%n";
            sb.append(String.format(Locale.US, row, "Symbol", "Qty", "Avg cost", "Price", "Value", "P/L", "P/L%"));
            sb.append(line(82));
            for (Holding h : p.getHoldings()) {
                BigDecimal price = Portfolio.currentPrice(h, market);
                sb.append(String.format(Locale.US, row, h.getSymbol(), h.getQuantity(),
                        Money.format(Money.round(h.getAverageCost())), Money.format(price),
                        Money.format(h.marketValue(price)), Money.formatSigned(h.unrealizedProfit(price)),
                        signedPercent(h.unrealizedPercent(price))));
            }
            sb.append(line(82));
        }
        sb.append(summary(user, market));
        return sb.toString();
    }

    /** Account totals and overall return. */
    public static String summary(User user, Market market) {
        Portfolio p = user.getPortfolio();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "Cash               : %15s%n", Money.format(user.getCash())));
        sb.append(String.format(Locale.US, "Holdings value     : %15s%n", Money.format(p.marketValue(market))));
        sb.append(String.format(Locale.US, "Total value        : %15s%n", Money.format(user.totalValue(market))));
        sb.append(String.format(Locale.US, "Unrealized P/L     : %15s%n", Money.formatSigned(p.unrealizedProfit(market))));
        sb.append(String.format(Locale.US, "Realized P/L       : %15s%n", Money.formatSigned(p.getRealizedProfit())));
        sb.append(String.format(Locale.US, "Total return       : %15s (%s) since start (%s)%n",
                Money.formatSigned(user.totalProfit(market)), signedPercent(user.totalReturnPercent(market)),
                Money.format(user.getInitialCash())));
        return sb.toString();
    }

    /** Every buy and sell, oldest first. */
    public static String transactionHistory(User user) {
        List<Transaction> txs = user.getPortfolio().getTransactions();
        if (txs.isEmpty()) {
            return "No transactions yet.\n";
        }
        String row = "%4s %5s %-16s %-4s %-6s %6s %12s %14s%n";
        StringBuilder sb = new StringBuilder();
        sb.append(title("TRANSACTION HISTORY", 76));
        sb.append(String.format(Locale.US, row, "#", "Day", "Date", "Type", "Symbol", "Qty", "Price", "Total"));
        sb.append(line(76));
        for (Transaction t : txs) {
            sb.append(String.format(Locale.US, row, t.id(), t.day(), TIME.format(t.timestamp()), t.type(),
                    t.symbol(), t.quantity(), Money.format(t.price()), Money.format(t.total())));
        }
        return sb.toString();
    }

    /** Account value over time, one row per market day, with a simple bar chart. */
    public static String performance(User user, Market market, int lastDays) {
        List<PortfolioSnapshot> snaps = user.getSnapshots();
        StringBuilder sb = new StringBuilder();
        sb.append(title("PORTFOLIO PERFORMANCE", 80));
        if (snaps.isEmpty()) {
            sb.append("No history yet. Trade or advance a day to start tracking.\n");
            return sb.toString();
        }
        int from = Math.max(0, snaps.size() - lastDays);
        List<PortfolioSnapshot> shown = snaps.subList(from, snaps.size());
        BigDecimal min = shown.stream().map(PortfolioSnapshot::totalValue).reduce(BigDecimal::min).orElseThrow();
        BigDecimal max = shown.stream().map(PortfolioSnapshot::totalValue).reduce(BigDecimal::max).orElseThrow();

        String row = "%5s %14s %14s %12s  %s%n";
        sb.append(String.format(Locale.US, row, "Day", "Total value", "Day change", "Return", ""));
        sb.append(line(80));
        for (int i = from; i < snaps.size(); i++) {
            PortfolioSnapshot s = snaps.get(i);
            BigDecimal change = i == 0 ? Money.ZERO : s.totalValue().subtract(snaps.get(i - 1).totalValue());
            BigDecimal ret = Money.percent(s.totalValue().subtract(user.getInitialCash()), user.getInitialCash());
            sb.append(String.format(Locale.US, row, s.day(), Money.format(s.totalValue()),
                    Money.formatSigned(change), signedPercent(ret), bar(s.totalValue(), min, max)));
        }
        sb.append(line(80));
        sb.append(summary(user, market));
        return sb.toString();
    }

    // ---------- helpers ----------

    static String signedPercent(BigDecimal percent) {
        return (percent.signum() >= 0 ? "+" : "") + percent.toPlainString() + "%";
    }

    /** A bar whose length is proportional to where value sits between min and max. */
    private static String bar(BigDecimal value, BigDecimal min, BigDecimal max) {
        BigDecimal range = max.subtract(min);
        int length = range.signum() == 0 ? MAX_BAR / 2
                : 1 + value.subtract(min).multiply(BigDecimal.valueOf(MAX_BAR - 1))
                .divide(range, 0, java.math.RoundingMode.HALF_UP).intValue();
        return "#".repeat(length);
    }

    private static BigDecimal minOf(List<BigDecimal> values) {
        return values.stream().reduce(BigDecimal::min).orElse(BigDecimal.ZERO);
    }

    private static BigDecimal maxOf(List<BigDecimal> values) {
        return values.stream().reduce(BigDecimal::max).orElse(BigDecimal.ZERO);
    }

    private static String title(String text, int width) {
        return "=".repeat(width) + "\n" + text + "\n" + "=".repeat(width) + "\n";
    }

    private static String line(int width) {
        return "-".repeat(width) + "\n";
    }

    private static String cut(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }
}
