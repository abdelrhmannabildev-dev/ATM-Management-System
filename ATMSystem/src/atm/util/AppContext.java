package atm.util;

import atm.model.ATM;
import atm.repository.*;
import atm.service.*;
import java.math.BigDecimal;

/** Wires repositories and services together (used by the GUI and tests). */
public class AppContext {
    public final FileManager fileManager;
    public final AccountRepository accountRepository;
    public final TransactionRepository transactionRepository;
    public final AtmRepository atmRepository;
    public final ATM atm;
    public final TransactionValidator validator;
    public final AccountService accountService;
    public final PINService pinService;
    public final TransactionService transactionService;
    public final ATMService atmService;
    public final AuthService authService;

    public AppContext(String dataDir) {
        fileManager = new FileManager(dataDir);
        accountRepository = new AccountRepository(fileManager);
        transactionRepository = new TransactionRepository(fileManager);
        atmRepository = new AtmRepository(fileManager);
        atm = atmRepository.load();
        validator = new TransactionValidator();
        accountService = new AccountService(accountRepository);
        pinService = new PINService(accountRepository);
        transactionService = new TransactionService(accountRepository, transactionRepository, atmRepository, atm, validator);
        atmService = new ATMService(accountService, transactionService, atm, validator, pinService);
        authService = new AuthService(accountRepository);
    }
}
