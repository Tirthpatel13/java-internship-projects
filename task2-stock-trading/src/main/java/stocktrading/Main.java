package stocktrading;

import java.nio.file.Path;
import java.util.Optional;
import java.util.Random;
import java.util.Scanner;

/**
 * Entry point for the Stock Trading Platform (Task 2).
 *
 * <p>Data is saved in a "data" folder in the current directory. Pass a different
 * folder as the first argument to use another location.
 */
public class Main {

    static final String STARTING_CASH = "100000";

    private Main() {
        // entry point only, not instantiated
    }

    /** Loads the saved session (or starts a new one) and runs the console app. */
    public static void main(String[] args) {
        FileStorage storage = new FileStorage(Path.of(args.length > 0 ? args[0] : "data"));
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("=====================================");
            System.out.println("     STOCK TRADING PLATFORM");
            System.out.println("=====================================");

            Optional<FileStorage.SavedSession> saved = loadSaved(storage);
            Market market;
            User user;
            if (saved.isPresent()) {
                market = saved.get().market();
                user = saved.get().user();
                System.out.println("Loaded your saved session (market day " + market.getDay() + ").");
            } else {
                market = Market.withSampleStocks(new Random());
                user = new User(askName(scanner), Money.of(STARTING_CASH));
            }
            new ConsoleApp(new TradingService(market), user, scanner, System.out, storage).run();
        }
    }

    private static Optional<FileStorage.SavedSession> loadSaved(FileStorage storage) {
        try {
            return storage.load(new Random());
        } catch (StorageException e) {
            System.out.println(e.getMessage());
            try {
                for (Path backup : storage.backupDamagedFiles()) {
                    System.out.println("The damaged file was kept as " + backup.toAbsolutePath());
                }
            } catch (StorageException backupError) {
                System.out.println(backupError.getMessage());
            }
            System.out.println("Starting a new session.");
            return Optional.empty();
        }
    }

    static String askName(Scanner scanner) {
        while (true) {
            System.out.print("Enter your name: ");
            if (!scanner.hasNextLine()) {
                return "Trader";
            }
            String name = scanner.nextLine().replace("﻿", "").trim();
            if (!name.isEmpty()) {
                return name;
            }
        }
    }
}
