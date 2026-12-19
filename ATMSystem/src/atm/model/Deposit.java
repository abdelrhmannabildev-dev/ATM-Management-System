package atm.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Deposit extends Transaction {
    public Deposit(String id, String acc, BigDecimal amount, LocalDateTime dt, BigDecimal balAfter, String status) {
        super(id, acc, amount, dt, balAfter, status);
    }
    @Override public String getType() { return "DEPOSIT"; }
}
