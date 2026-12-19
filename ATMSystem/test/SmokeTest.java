import atm.model.*;
import atm.util.*;
import java.math.BigDecimal;

public class SmokeTest {
    static int fails = 0;
    static void check(String name, boolean ok) { System.out.println((ok ? "PASS  " : "FAIL  ") + name); if (!ok) fails++; }

    public static void main(String[] a) throws Exception {
        String dir = java.nio.file.Files.createTempDirectory("atmtest").toString();
        AppContext c = new AppContext(dir);

        check("customer login ok", c.authService.login("1001", "1234") != null);
        check("wrong PIN rejected", c.authService.login("1001", "9999") == null);
        c.accountService.deactivateAccount("1002");
        check("inactive login rejected", c.authService.login("1002", "4321") == null);
        c.accountService.activateAccount("1002");
        check("customer cannot pass admin guard", !c.authService.hasRole(c.authService.login("1001","1234"), "ADMIN"));
        check("admin login", c.authService.adminLogin("admin", "1234") != null);

        BigDecimal cash0 = c.atm.getAvailableCash();
        Transaction w = c.atmService.withdraw("1001", new BigDecimal("500"));
        check("valid withdrawal", w.isSuccess() && c.atmService.getBalance("1001").compareTo(new BigDecimal("4500")) == 0);
        check("ATM cash reduced", c.atm.getAvailableCash().compareTo(cash0.subtract(new BigDecimal("500"))) == 0);
        Transaction f1 = c.atmService.withdraw("1001", new BigDecimal("99999"));
        check("over balance rejected, no change", !f1.isSuccess() && c.atmService.getBalance("1001").compareTo(new BigDecimal("4500")) == 0);
        Transaction f2 = c.atmService.withdraw("1001", new BigDecimal("2500"));
        check("over per-tx limit rejected", !f2.isSuccess());
        Transaction f3 = c.atmService.withdraw("1001", new BigDecimal("-5"));
        check("negative amount rejected", !f3.isSuccess());
        Transaction d = c.atmService.deposit("1001", new BigDecimal("250.50"));
        check("valid deposit", d.isSuccess() && c.atmService.getBalance("1001").compareTo(new BigDecimal("4750.50")) == 0);
        check("history has 2 successful txs only", c.transactionService.getHistory("1001").size() == 2);
        check("receipt content", new Receipt(w).generateText().contains(w.getTransactionId()));
        check("change PIN ok", c.atmService.changePin("1001", "1234", "5555") && c.authService.login("1001", "5555") != null);
        check("change PIN wrong old rejected", !c.atmService.changePin("1001", "0000", "1111"));
        check("admin resets PIN", c.accountService.resetCustomerPin("1002", "0007") && c.authService.login("1002", "0007") != null);
        check("admin add account", c.accountService.openAccount("2001", "Test User", new BigDecimal("10"), "1111") == null);
        check("duplicate account rejected", c.accountService.openAccount("2001", "X", BigDecimal.ONE, "1111") != null);
        check("negative opening rejected", c.accountService.openAccount("2002", "X", new BigDecimal("-1"), "1111") != null);
        check("search works", c.accountService.searchAccounts("test").size() == 1);
        check("admin sees all txs", c.transactionService.getAllTransactions().size() == 2);

        AppContext restarted = new AppContext(dir);   // simulate restart
        check("restart: balance persists", restarted.atmService.getBalance("1001").compareTo(new BigDecimal("4750.50")) == 0);
        check("restart: transactions persist", restarted.transactionService.getAllTransactions().size() == 2);
        check("restart: ATM cash persists", restarted.atm.getAvailableCash().compareTo(c.atm.getAvailableCash()) == 0);
        check("restart: deactivated history kept", restarted.accountService.deactivateAccount("1001")
                && restarted.transactionService.getHistory("1001").size() == 2);

        System.out.println(fails == 0 ? "\nALL TESTS PASSED" : "\n" + fails + " FAILED");
        System.exit(fails);
    }
}
