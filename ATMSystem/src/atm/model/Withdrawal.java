package atm.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Withdrawal extends Transaction {
    public Withdrawal(String id, String acc, BigDecimal amount, LocalDateTime dt, BigDecimal balAfter, String status) {
        super(id, acc, amount, dt, balAfter, status);
    }
    @Override public String getType() { return "WITHDRAWAL"; }
}
