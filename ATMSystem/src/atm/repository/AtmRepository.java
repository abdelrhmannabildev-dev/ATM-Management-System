package atm.repository;

import atm.model.ATM;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AtmRepository {
    private static final String FILE = "atm.csv";
    private final FileManager fileManager;

    public AtmRepository(FileManager fileManager) { this.fileManager = fileManager; }

    public ATM load() {
        for (String line : fileManager.readLines(FILE)) {
            try {
                String[] p = line.split(",", -1);
                if (p.length == 3) return new ATM(p[0], new BigDecimal(p[1]), new BigDecimal(p[2]));
            } catch (Exception e) { System.err.println("Bad atm row: " + e.getMessage()); }
        }
        ATM atm = new ATM("ATM-01", new BigDecimal("200000.00"), new BigDecimal("2000.00"));
        save(atm);
        return atm;
    }

    public boolean save(ATM atm) {
        List<String> out = new ArrayList<>();
        out.add(String.join(",", atm.getAtmId(), atm.getAvailableCash().toPlainString(),
                atm.getMaxWithdrawalPerTransaction().toPlainString()));
        return fileManager.writeLines(FILE, out);
    }
}
