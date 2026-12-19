package atm.repository;

import atm.model.Account;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AccountRepository implements Repository<Account> {
    private static final String FILE = "accounts.csv";
    private final FileManager fileManager;

    public AccountRepository(FileManager fileManager) { this.fileManager = fileManager; }

    private static String clean(String s) { return s == null ? "" : s.replace(",", " ").trim(); }

    private static String toLine(Account a) {
        return String.join(",", a.getAccountNumber(), a.getCustomerId(), clean(a.getCustomerName()),
                a.getBalance().toPlainString(), String.valueOf(a.isActive()), a.getPinHash());
    }

    private static Account parse(String line) {
        String[] p = line.split(",", -1);
        return new Account(p[0], p[1], p[2], new BigDecimal(p[3]), Boolean.parseBoolean(p[4]), p[5]);
    }

    @Override public boolean save(Account a) {
        if (findById(a.getAccountNumber()) != null) return false;
        return fileManager.appendLine(FILE, toLine(a));
    }

    @Override public Account findById(String accountNumber) {
        for (Account a : findAll()) if (a.getAccountNumber().equals(accountNumber)) return a;
        return null;
    }

    @Override public List<Account> findAll() {
        List<Account> list = new ArrayList<>();
        int n = 0;
        for (String line : fileManager.readLines(FILE)) {
            n++;
            if (line.trim().isEmpty()) continue;
            try { list.add(parse(line)); }
            catch (Exception e) { System.err.println("Skipping bad account row " + n + ": " + e.getMessage()); }
        }
        return list;
    }

    @Override public boolean update(Account account) {
        List<Account> all = findAll();
        boolean found = false;
        List<String> out = new ArrayList<>();
        for (Account a : all) {
            if (a.getAccountNumber().equals(account.getAccountNumber())) { out.add(toLine(account)); found = true; }
            else out.add(toLine(a));
        }
        return found && fileManager.writeLines(FILE, out);
    }

    @Override public boolean delete(String accountNumber) {
        List<String> out = new ArrayList<>();
        boolean found = false;
        for (Account a : findAll()) {
            if (a.getAccountNumber().equals(accountNumber)) found = true; else out.add(toLine(a));
        }
        return found && fileManager.writeLines(FILE, out);
    }
}
