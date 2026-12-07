# Task 2: Stock Trading Platform

A console application that simulates a stock market where you can buy and sell
shares and track how your portfolio performs over time.

## Features
- **Simulated market** with 10 fictional companies. Each "trading day" every price
  moves randomly within that stock's daily range (a random walk).
- **Market data display**: price, daily change and % change for every stock, plus a
  detail view with highest/lowest price and recent price history.
- **Buy and sell** at the current price. Orders are checked first: you can't spend
  more cash than you have or sell shares you don't own.
- **Portfolio tracking**: quantity, average cost, market value and profit/loss per holding;
  cash, total value, realized and unrealized P/L, and total return since you started.
- **Performance over time**: the account value is recorded every market day and shown
  as a table with a simple bar chart.
- **Transaction history** of every buy and sell.
- **Saves your session** to text files and loads it again the next time you start.

## Run
From the repository root:
```bash
mvn package
java -jar task2-stock-trading/target/task2-stock-trading-1.0-SNAPSHOT.jar
```
You start with 100,000.00 in cash. Data is saved in a `data` folder in the current
directory (pass another folder as the first argument to change it). Delete that folder
to start over.

## Menu
```
1. View market            6. Transaction history
2. View stock details     7. Portfolio performance
3. Buy shares             8. Next trading day
4. Sell shares            9. Skip several days
5. View portfolio        10. Save
                          0. Save and exit
```

## Design
| Class | Responsibility |
|---|---|
| `Stock` | Symbol, name, sector, daily volatility and full price history |
| `Market` | The listed stocks and the day counter; `nextDay()` simulates price moves |
| `User` | Name, cash balance, portfolio, and daily value snapshots |
| `Portfolio` | Holdings and transaction history; realized and unrealized P/L |
| `Holding` | Shares of one stock and their weighted average cost |
| `Transaction` | Immutable record of one buy or sell (`TransactionType` BUY/SELL) |
| `PortfolioSnapshot` | Cash and holdings value at the end of one market day |
| `TradingService` | Validates and carries out buy/sell orders; advances the market |
| `FileStorage` | Saves/loads the market and account to `market.txt` and `account.txt` |
| `ReportPrinter` | Formats the market, portfolio, history and performance screens |
| `ConsoleApp` / `Main` | Menu loop, input handling and start-up |
| `Money` | Rounding and formatting for money (`BigDecimal`, 2 decimals) |

Errors are reported with custom exceptions: `InsufficientFundsException`,
`InsufficientSharesException` and `StockNotFoundException` (all extend `TradingException`),
and `StorageException` for file problems.

## Sample screens
```
==================================================================================
PORTFOLIO - Asha (day 5)
==================================================================================
Symbol    Qty     Avg cost        Price          Value           P/L     P/L%
----------------------------------------------------------------------------------
NOVA        6     1,520.00     1,463.46       8,780.76       -339.24   -3.72%
----------------------------------------------------------------------------------
Cash               :       90,880.00
Holdings value     :        8,780.76
Total value        :       99,660.76
Unrealized P/L     :         -339.24
Realized P/L       :           +0.00
Total return       :         -339.24 (-0.34%) since start (100,000.00)
```
```
================================================================================
PORTFOLIO PERFORMANCE
================================================================================
  Day    Total value     Day change       Return
--------------------------------------------------------------------------------
    0     100,000.00          +0.00       +0.00%  ##############################
    1      99,847.18        -152.82       -0.15%  #######################
    2      99,968.08        +120.90       -0.03%  ############################
    3      99,701.26        -266.82       -0.30%  ################
    4      99,394.66        -306.60       -0.61%  #
    5      99,660.76        +266.10       -0.34%  ##############
```

## Tests
```bash
mvn -pl task2-stock-trading test
```
