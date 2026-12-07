package stocktrading;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void startsWithInitialCashAndEmptyPortfolio() {
        User u = new User("  Asha ", Money.of("100000"));
        assertEquals("Asha", u.getName());
        assertEquals(Money.of("100000"), u.getCash());
        assertEquals(Money.of("100000"), u.getInitialCash());
        assertTrue(u.getPortfolio().isEmpty());
    }

    @Test
    void withdrawsAndDepositsCash() {
        User u = new User("Asha", Money.of("1000"));
        u.withdraw(Money.of("250.25"));
        assertEquals(Money.of("749.75"), u.getCash());
        u.deposit(Money.of("50.25"));
        assertEquals(Money.of("800.00"), u.getCash());
    }

    @Test
    void cannotWithdrawMoreThanBalance() {
        User u = new User("Asha", Money.of("100"));
        assertThrows(IllegalArgumentException.class, () -> u.withdraw(Money.of("100.01")));
        assertEquals(Money.of("100"), u.getCash());
    }

    @Test
    void rejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> new User(" ", Money.of("10")));
        assertThrows(IllegalArgumentException.class, () -> new User("A", Money.of("-1")));
        User u = new User("A", Money.of("10"));
        assertThrows(IllegalArgumentException.class, () -> u.deposit(Money.ZERO));
    }

    @Test
    void moneyFormatting() {
        assertEquals("12,345.60", Money.format(Money.of("12345.6")));
        assertEquals("+5.00", Money.formatSigned(Money.of("5")));
        assertEquals("-3.10", Money.formatSigned(Money.of("-3.1")));
        assertEquals(Money.of("25"), Money.percent(Money.of("25"), Money.of("100")));
        assertEquals(Money.ZERO, Money.percent(Money.of("5"), Money.ZERO));
    }
}
