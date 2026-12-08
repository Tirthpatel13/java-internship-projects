package stocktrading;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Saves the market and the user's account to plain text files and loads them back.
 *
 * <p>Two files are written to the data folder, one record per line with fields
 * separated by '|':
 * <pre>
 * market.txt   DAY|5
 *              STOCK|NOVA|Nova Technologies|Technology|0.035|1520.00,1531.20,...
 * account.txt  USER|Asha|100000.00|84800.00|0.00
 *              HOLDING|NOVA|10|1520.0000
 *              TX|1|BUY|NOVA|10|1520.00|0|2026-12-06T10:15:00
 *              SNAP|0|100000.00|0.00
 * </pre>
 */
public class FileStorage {

    /** A loaded market together with the user's account. */
    public record SavedSession(Market market, User user) {
    }

    static final String MARKET_FILE = "market.txt";
    static final String ACCOUNT_FILE = "account.txt";
    private static final String SEP = "|";

    private final Path folder;

    /** Uses the given folder for the data files; it is created on first save. */
    public FileStorage(Path folder) {
        this.folder = folder;
    }

    /** The folder the data files are stored in. */
    public Path getFolder() {
        return folder;
    }

    /** True if a previous session has been saved. */
    public boolean hasSavedSession() {
        return Files.exists(folder.resolve(MARKET_FILE)) && Files.exists(folder.resolve(ACCOUNT_FILE));
    }

    /** Writes the market and the user's account to the data folder, replacing any previous save. */
    public void save(Market market, User user) {
        try {
            Files.createDirectories(folder);
            writeAtomically(folder.resolve(MARKET_FILE), marketLines(market));
            writeAtomically(folder.resolve(ACCOUNT_FILE), accountLines(user));
        } catch (IOException e) {
            throw new StorageException("Could not save to " + folder.toAbsolutePath() + ": " + e.getMessage(), e);
        }
    }

    /**
     * Loads the saved session, or returns empty if nothing has been saved yet.
     *
     * @throws StorageException if the files exist but cannot be read or are damaged
     */
    public Optional<SavedSession> load(Random random) {
        if (!hasSavedSession()) {
            return Optional.empty();
        }
        try {
            Market market = parseMarket(Files.readAllLines(folder.resolve(MARKET_FILE), StandardCharsets.UTF_8), random);
            User user = parseAccount(Files.readAllLines(folder.resolve(ACCOUNT_FILE), StandardCharsets.UTF_8));
            return Optional.of(new SavedSession(market, user));
        } catch (IOException e) {
            throw new StorageException("Could not read saved data: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            throw new StorageException("Saved data is damaged: " + e.getMessage(), e);
        }
    }

    // ---------- writing ----------

    private static List<String> marketLines(Market market) {
        List<String> lines = new ArrayList<>();
        lines.add("# Stock Trading Platform - market data");
        lines.add(join("DAY", market.getDay()));
        for (Stock s : market.getStocks()) {
            List<String> prices = new ArrayList<>();
            for (BigDecimal p : s.getPriceHistory()) {
                prices.add(p.toPlainString());
            }
            lines.add(join("STOCK", s.getSymbol(), s.getName(), s.getSector(),
                    s.getVolatility(), String.join(",", prices)));
        }
        return lines;
    }

    private static List<String> accountLines(User user) {
        Portfolio p = user.getPortfolio();
        List<String> lines = new ArrayList<>();
        lines.add("# Stock Trading Platform - account data");
        lines.add(join("USER", user.getName(), user.getInitialCash().toPlainString(),
                user.getCash().toPlainString(), p.getRealizedProfit().toPlainString()));
        for (Holding h : p.getHoldings()) {
            lines.add(join("HOLDING", h.getSymbol(), h.getQuantity(), h.getAverageCost().toPlainString()));
        }
        for (Transaction t : p.getTransactions()) {
            lines.add(join("TX", t.id(), t.type(), t.symbol(), t.quantity(), t.price().toPlainString(),
                    t.day(), t.timestamp()));
        }
        for (PortfolioSnapshot s : user.getSnapshots()) {
            lines.add(join("SNAP", s.day(), s.cash().toPlainString(), s.holdingsValue().toPlainString()));
        }
        return lines;
    }

    /** Writes to a temporary file first so a crash never leaves a half-written file. */
    private static void writeAtomically(Path target, List<String> lines) throws IOException {
        Path tmp = target.resolveSibling(target.getFileName() + ".tmp");
        Files.write(tmp, lines, StandardCharsets.UTF_8);
        try {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    // ---------- reading ----------

    private static Market parseMarket(List<String> lines, Random random) {
        Market market = new Market(random);
        Integer day = null;
        for (Line line : records(lines)) {
            String[] f = split(line.text());
            try {
                switch (f[0]) {
                    case "DAY" -> {
                        expectFields(f, 2);
                        day = Integer.parseInt(f[1]);
                    }
                    case "STOCK" -> market.addStock(parseStock(f));
                    default -> throw new IllegalArgumentException("unknown record '" + f[0] + "'");
                }
            } catch (RuntimeException e) {
                throw lineError(MARKET_FILE, line, e);
            }
        }
        if (day == null || market.getStocks().isEmpty()) {
            throw new IllegalArgumentException(MARKET_FILE + " is missing the day or the stocks");
        }
        market.restoreDay(day);
        return market;
    }

    private static Stock parseStock(String[] f) {
        expectFields(f, 6);
        String[] prices = f[5].split(",");
        Stock stock = new Stock(f[1], f[2], f[3], new BigDecimal(prices[0]), Double.parseDouble(f[4]));
        for (int i = 1; i < prices.length; i++) {
            stock.updatePrice(new BigDecimal(prices[i]));
        }
        return stock;
    }

    private static User parseAccount(List<String> lines) {
        User user = null;
        BigDecimal cash = null;
        BigDecimal realized = null;
        List<Holding> holdings = new ArrayList<>();
        List<Transaction> transactions = new ArrayList<>();
        List<PortfolioSnapshot> snapshots = new ArrayList<>();

        for (Line line : records(lines)) {
            String[] f = split(line.text());
            try {
                switch (f[0]) {
                    case "USER" -> {
                        expectFields(f, 5);
                        user = new User(f[1], new BigDecimal(f[2]));
                        cash = new BigDecimal(f[3]);
                        realized = new BigDecimal(f[4]);
                    }
                    case "HOLDING" -> {
                        expectFields(f, 4);
                        holdings.add(new Holding(f[1], Integer.parseInt(f[2]), new BigDecimal(f[3])));
                    }
                    case "TX" -> {
                        expectFields(f, 8);
                        transactions.add(new Transaction(Integer.parseInt(f[1]), TransactionType.valueOf(f[2]),
                                f[3], Integer.parseInt(f[4]), new BigDecimal(f[5]), Integer.parseInt(f[6]),
                                LocalDateTime.parse(f[7])));
                    }
                    case "SNAP" -> {
                        expectFields(f, 4);
                        snapshots.add(new PortfolioSnapshot(Integer.parseInt(f[1]), new BigDecimal(f[2]),
                                new BigDecimal(f[3])));
                    }
                    default -> throw new IllegalArgumentException("unknown record '" + f[0] + "'");
                }
            } catch (RuntimeException e) {
                throw lineError(ACCOUNT_FILE, line, e);
            }
        }
        if (user == null) {
            throw new IllegalArgumentException(ACCOUNT_FILE + " has no USER record");
        }
        user.getPortfolio().restore(holdings, transactions, realized);
        user.restore(cash, snapshots);
        return user;
    }

    /** A line of a data file with its 1-based line number, for error messages. */
    private record Line(int number, String text) {
    }

    /** Non-empty lines that are not comments. */
    private static List<Line> records(List<String> lines) {
        List<Line> result = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String trimmed = lines.get(i).strip();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                result.add(new Line(i + 1, trimmed));
            }
        }
        return result;
    }

    private static IllegalArgumentException lineError(String file, Line line, RuntimeException cause) {
        String reason = cause instanceof NumberFormatException
                ? "a number was expected but found " + cause.getMessage().replace("For input string: ", "")
                : cause.getMessage();
        return new IllegalArgumentException(file + " line " + line.number() + ": " + reason, cause);
    }

    /**
     * Renames damaged save files to *.bak so that starting a new session does not
     * overwrite them. Returns the backup paths that were created.
     */
    public List<Path> backupDamagedFiles() {
        List<Path> backups = new ArrayList<>();
        for (String name : List.of(MARKET_FILE, ACCOUNT_FILE)) {
            Path file = folder.resolve(name);
            if (Files.exists(file)) {
                Path backup = folder.resolve(name + ".bak");
                try {
                    Files.move(file, backup, StandardCopyOption.REPLACE_EXISTING);
                    backups.add(backup);
                } catch (IOException e) {
                    throw new StorageException("Could not back up " + file + ": " + e.getMessage(), e);
                }
            }
        }
        return backups;
    }

    private static void expectFields(String[] fields, int count) {
        if (fields.length != count) {
            throw new IllegalArgumentException(fields[0] + " record should have " + count
                    + " fields but has " + fields.length);
        }
    }

    // ---------- field encoding ----------

    /** Joins fields with '|', escaping '\' and '|' inside text so any name can be stored. */
    private static String join(Object... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(SEP);
            }
            sb.append(escape(String.valueOf(fields[i])));
        }
        return sb.toString();
    }

    static String escape(String text) {
        return text.replace("\\", "\\\\").replace("|", "\\p").replace("\n", " ").replace("\r", " ");
    }

    /** Splits on '|' (never escaped in the output) and un-escapes each field. */
    private static String[] split(String line) {
        String[] raw = line.split("\\|", -1);
        for (int i = 0; i < raw.length; i++) {
            raw[i] = unescape(raw[i]);
        }
        return raw;
    }

    static String unescape(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length()) {
                char next = text.charAt(++i);
                sb.append(next == 'p' ? '|' : next);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
