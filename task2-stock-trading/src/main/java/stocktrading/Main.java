package stocktrading;

import java.util.Random;
import java.util.Scanner;

/**
 * Entry point for the Stock Trading Platform (Task 2).
 */
public class Main {

    static final String STARTING_CASH = "100000";

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("=====================================");
            System.out.println("     STOCK TRADING PLATFORM");
            System.out.println("=====================================");
            Market market = Market.withSampleStocks(new Random());
            User user = new User(askName(scanner), Money.of(STARTING_CASH));
            new ConsoleApp(new TradingService(market), user, scanner, System.out).run();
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
