# Java Internship Projects

Two Java console applications built for the internship tasks.

| Task | Project | What it does |
|---|---|---|
| 1 | [Student Grade Tracker](task1-grade-tracker) | Enter and manage student scores; see averages, highest and lowest scores and a summary report |
| 2 | [Stock Trading Platform](task2-stock-trading) | Trade stocks on a simulated market and track how your portfolio performs over time |

Both are plain Java 21 with no libraries apart from JUnit 5 for tests, and both are
covered by unit tests (79 in total).

---

## Quick start

**Requirements:** Java 21 or newer and Maven 3.9 or newer.

```bash
git clone https://github.com/Tirthpatel13/java-internship-projects.git
cd java-internship-projects
mvn package
```

`mvn package` compiles both projects, runs all tests and builds one runnable jar per task.

```bash
# Task 1
java -jar task1-grade-tracker/target/task1-grade-tracker-1.0-SNAPSHOT.jar

# Task 2 (saves to ./data; pass another folder as an argument to change it)
java -jar task2-stock-trading/target/task2-stock-trading-1.0-SNAPSHOT.jar
```

Run the tests only:
```bash
mvn test                              # both projects
mvn -pl task1-grade-tracker test      # one project
```

---

## Task 1: Student Grade Tracker

**Requirements covered**

| Requirement | How |
|---|---|
| Input and manage student grades | Add, rename, search and remove students; add, edit and delete individual scores (0–100) |
| Average, highest and lowest scores | Per student and for the whole class, including who earned the highest and lowest score |
| Arrays or ArrayLists | Students are kept in an `ArrayList<Student>`, each student's scores in an `ArrayList<Double>` |
| Summary report of all students | Table of every student ranked by average, with letter grades and class statistics |
| Console or GUI | Menu-driven console app with input validation |

**Screenshot**
```
=================== STUDENT SUMMARY REPORT ===================
ID   Name                 Scores  Average  Highest   Lowest  Grade
--------------------------------------------------------------
4    Isha Verma                4    95.75   100.00    91.00      A
1    Aarav Shah                4    88.50    95.00    79.00      B
5    Rohan Gupta               4    78.00    85.00    69.00      C
2    Diya Patel                4    73.75    80.00    68.00      C
3    Kabir Mehta               4    58.50    70.00    48.00      F
--------------------------------------------------------------
CLASS STATISTICS
  Students        : 5
  Scores recorded : 20
  Class average   : 78.90 (C)
  Highest score   : 100.00 by Isha Verma
  Lowest score    : 48.00 by Kabir Mehta
  Top student     : Isha Verma (avg 95.75)
  Needs support   : Kabir Mehta (avg 58.50)
```
Tip: menu option **10** loads five sample students for a quick demo.

**Class diagram**
```mermaid
classDiagram
    direction LR
    class Main {
        +main(String[] args)$
    }
    class ConsoleApp {
        -GradeManager manager
        +run()
    }
    class GradeManager {
        -ArrayList~Student~ students
        +addStudent(String name) Student
        +findById(int id) Optional~Student~
        +searchByName(String text) List~Student~
        +removeStudent(int id) boolean
        +classAverage() OptionalDouble
        +highestScore() Optional~ScoreEntry~
        +lowestScore() Optional~ScoreEntry~
        +topStudent() Optional~Student~
        +rankedByAverage() List~Student~
    }
    class Student {
        -int id
        -String name
        -ArrayList~Double~ scores
        +addScore(double score)
        +updateScore(int index, double score)
        +removeScore(int index) double
        +average() OptionalDouble
        +highest() OptionalDouble
        +lowest() OptionalDouble
        +letterGrade() String
    }
    class ReportPrinter {
        +summaryReport(GradeManager)$ String
        +classStatistics(GradeManager)$ String
        +studentDetails(Student)$ String
    }
    class Grades {
        +letterFor(double score)$ String
    }
    Main --> ConsoleApp : starts
    ConsoleApp --> GradeManager : uses
    ConsoleApp ..> ReportPrinter : prints with
    GradeManager "1" o-- "*" Student : stores
    Student ..> Grades : letter grade
```

More detail: [task1-grade-tracker/README.md](task1-grade-tracker/README.md)

---

## Task 2: Stock Trading Platform

**Requirements covered**

| Requirement | How |
|---|---|
| Simulate a basic stock trading environment | 10 fictional stocks whose prices move randomly each trading day, within each stock's daily range |
| Market data display | Market table with price, change and % change; stock detail view with price history |
| Buy/sell operations | Orders at the current price, checked for enough cash or shares, with clear error messages |
| Track portfolio performance over time | Value recorded every market day; realized and unrealized profit/loss and total return |
| OOP for stocks, users and transactions | `Stock`, `Market`, `User`, `Portfolio`, `Holding`, `Transaction`, `TradingService` and custom exceptions |
| Optional file I/O | Market and account are saved to text files and loaded on the next start |

**Screenshots**
```
==========================================================================
MARKET - DAY 0
==========================================================================
Symbol Company                Sector             Price     Change  Change%
--------------------------------------------------------------------------
NOVA   Nova Technologies      Technology      1,520.00      +0.00   +0.00%
BLUE   Bluewave Software      Technology        842.50      +0.00   +0.00%
GRNE   GreenEarth Energy      Energy            315.75      +0.00   +0.00%
SOLR   Solaris Power          Energy            128.40      +0.00   +0.00%
...
```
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

**Class diagram**
```mermaid
classDiagram
    direction TB
    class Market {
        -Map~String, Stock~ stocks
        -int day
        +getStock(String symbol) Optional~Stock~
        +getStocks() List~Stock~
        +nextDay()
        +advanceDays(int days)
    }
    class Stock {
        -String symbol
        -String name
        -String sector
        -double volatility
        -List~BigDecimal~ priceHistory
        +getPrice() BigDecimal
        +getChange() BigDecimal
        +getChangePercent() BigDecimal
        +updatePrice(BigDecimal price)
    }
    class User {
        -String name
        -BigDecimal initialCash
        -BigDecimal cash
        +totalValue(Market) BigDecimal
        +totalProfit(Market) BigDecimal
        +totalReturnPercent(Market) BigDecimal
        +recordSnapshot(Market) PortfolioSnapshot
    }
    class Portfolio {
        -Map~String, Holding~ holdings
        -List~Transaction~ transactions
        -BigDecimal realizedProfit
        +quantityOf(String symbol) int
        +marketValue(Market) BigDecimal
        +unrealizedProfit(Market) BigDecimal
    }
    class Holding {
        -String symbol
        -int quantity
        -BigDecimal averageCost
        +marketValue(BigDecimal price) BigDecimal
        +unrealizedProfit(BigDecimal price) BigDecimal
    }
    class Transaction {
        <<record>>
        int id
        TransactionType type
        String symbol
        int quantity
        BigDecimal price
        int day
        LocalDateTime timestamp
        +total() BigDecimal
    }
    class TransactionType {
        <<enumeration>>
        BUY
        SELL
    }
    class PortfolioSnapshot {
        <<record>>
        int day
        BigDecimal cash
        BigDecimal holdingsValue
        +totalValue() BigDecimal
    }
    class TradingService {
        +buy(User, String symbol, int quantity) Transaction
        +sell(User, String symbol, int quantity) Transaction
        +maxAffordable(User, String symbol) int
        +advanceDays(User, int days)
    }
    class FileStorage {
        +save(Market, User)
        +load(Random) Optional~SavedSession~
    }
    class TradingException
    class InsufficientFundsException
    class InsufficientSharesException
    class StockNotFoundException

    Market "1" o-- "*" Stock : lists
    User "1" *-- "1" Portfolio : owns
    User "1" *-- "*" PortfolioSnapshot : history
    Portfolio "1" *-- "*" Holding : holds
    Portfolio "1" *-- "*" Transaction : records
    Transaction --> TransactionType
    TradingService --> Market : trades on
    TradingService ..> User : updates
    TradingService ..> TradingException : throws
    FileStorage ..> Market : saves/loads
    FileStorage ..> User : saves/loads
    TradingException <|-- InsufficientFundsException
    TradingException <|-- InsufficientSharesException
    TradingException <|-- StockNotFoundException
```
The console layer (`Main`, `ConsoleApp`, `ReportPrinter`) sits on top of these classes,
and `Money` handles rounding and formatting for all amounts (`BigDecimal`, 2 decimals).

More detail: [task2-stock-trading/README.md](task2-stock-trading/README.md)

---

## Project structure
```
java-internship-projects/
├── pom.xml                         parent Maven build (Java 21, JUnit 5)
├── task1-grade-tracker/
│   ├── README.md
│   └── src/
│       ├── main/java/gradetracker/ Student, GradeManager, ReportPrinter, ConsoleApp, ...
│       └── test/java/gradetracker/ unit and console tests
└── task2-stock-trading/
    ├── README.md
    └── src/
        ├── main/java/stocktrading/ Stock, Market, User, Portfolio, TradingService, FileStorage, ...
        └── test/java/stocktrading/ unit, persistence and console tests
```

## Testing

| Project | Test classes | Tests |
|---|---|---|
| Task 1 | `StudentTest`, `GradeManagerTest`, `ConsoleAppTest` | 25 |
| Task 2 | `StockTest`, `MarketTest`, `PortfolioTest`, `UserTest`, `TradingServiceTest`, `PerformanceTest`, `FileStorageTest`, `ConsoleAppTest` | 54 |

The console tests drive each app through its menus with scripted input, so the
user-facing flows are tested as well as the classes behind them.

## Development workflow
- Every feature was built on its own branch (for example `task1/statistics`,
  `task2/trading`) and merged into `main` with a merge commit, so the history shows
  how each project was built step by step.
- Releases are tagged: `v1.0-task1`, `v2.0-task2` and `v3.0-final`.
