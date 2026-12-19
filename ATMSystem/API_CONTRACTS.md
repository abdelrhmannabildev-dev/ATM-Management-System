# API Contracts (agreed conventions)

- Money: BigDecimal, 2 decimals. PIN: String, exactly 4 digits, stored as SHA-256 hash (atm.util.Hasher).
- Login failure: `AuthService.login / adminLogin` return **null**.
- Validator: `TransactionValidator.*` returns **null when valid**, else an error message.
- ATMService/TransactionService withdraw/deposit return a Transaction: `isSuccess()` true => stored;
  status "FAILED" => NOT stored, balances untouched, reason in `getMessage()`.
- ATM rule: deposits INCREASE ATM cash. Default ATM: 20000 cash, 2000 max per withdrawal.
- Deactivate instead of delete (history stays valid).
- Added beyond the spec (documented): Account.customerName, AccountService.openAccount(...),
  AtmRepository (persists ATM cash), AppContext (wiring), Ui/ReceiptDialog/ChangePinPanel (GUI helpers).

## Files (data/)
- accounts.csv:     accountNumber,customerId,customerName,balance,active,pinHash
- transactions.csv: id,accountNumber,type,amount,dateTime,balanceAfter,status
- atm.csv:          atmId,availableCash,maxWithdrawalPerTransaction

## Demo logins
- Customer: 1001 / 1234 , 1002 / 4321
- Admin: admin / 1234
