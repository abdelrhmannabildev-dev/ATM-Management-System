package atm.repository;

import atm.model.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** transactions.csv : id,accountNumber,type,amount,dateTime,balanceAfter,status  (append-only) */
public class TransactionRepository implements Repository<Transaction> {
    private static final String FILE = "transactions.csv";
    private final FileManager fileManager;

    public TransactionRepository(FileManager fileManager) { this.fileManager = fileManager; }

    private static String toLine(Transaction t) {
        return String.join(",", t.getTransactionId(), t.getAccountNumber(), t.getType(),
                t.getAmount().toPlainString(), t.getDateTime().toString(),
                t.getBalanceAfter().toPlainString(), t.getStatus());
    }

    private static Transaction parse(String line) {
        String[] p = line.split(",", -1);
        if (p.length != 7) throw new IllegalArgumentException("expected 7 fields");
        BigDecimal amount = new BigDecimal(p[3]);
        LocalDateTime dt = LocalDateTime.parse(p[4]);
        BigDecimal bal = new BigDecimal(p[5]);
        if ("DEPOSIT".equals(p[2])) return new Deposit(p[0], p[1], amount, dt, bal, p[6]);
        if ("WITHDRAWAL".equals(p[2])) return new Withdrawal(p[0], p[1], amount, dt, bal, p[6]);
        throw new IllegalArgumentException("unknown type " + p[2]);
    }

    @Override public boolean save(Transaction t) { return fileManager.appendLine(FILE, toLine(t)); }

    @Override public Transaction findById(String id) {
        for (Transaction t : findAll()) if (t.getTransactionId().equals(id)) return t;
        return null;
    }

    @Override public List<Transaction> findAll() {
        List<Transaction> list = new ArrayList<>();
        int n = 0;
        for (String line : fileManager.readLines(FILE)) {
            n++;
            if (line.trim().isEmpty()) continue;
            try { list.add(parse(line)); }
            catch (Exception e) { System.err.println("Skipping bad transaction row " + n + ": " + e.getMessage()); }
        }
        return list;
    }

    public List<Transaction> findByAccount(String accountNumber) {
        List<Transaction> list = new ArrayList<>();
        for (Transaction t : findAll()) if (t.getAccountNumber().equals(accountNumber)) list.add(t);
        return list;
    }

    @Override public boolean update(Transaction item) { return false; }
    @Override public boolean delete(String id) { return false; }
}
