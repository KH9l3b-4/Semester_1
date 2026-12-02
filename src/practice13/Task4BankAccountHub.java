package practice13;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Завдання 4: міні-система банківських рахунків. */

public class Task4BankAccountHub {

    public static void main(String[] args) {
        Bank bank = new Bank();
        bank.openAccount(new StandardAccount("UA-01", "Ірина", 5050.0));
        bank.openAccount(new SavingsAccount("UA-02", "Ірина", 3000.0));
        bank.openAccount(new StandardAccount("UA-03", "Богдан", 2000.0));
        bank.openAccount(new StandardAccount("UA-04", "Олег", 0.0));

        System.out.println("================ 💳 БАНКІВСЬКА СИСТЕМА (HASHMAP + ООП) ================");
        System.out.println("--- Виконання переказів ---");

        double firstAmount = 1000.0;
        boolean first = bank.transfer("UA-01", "UA-03", firstAmount);
        System.out.printf("  %s Переказ UA-01 -> UA-03 на %.2f грн %s (з комісією 1%%: списано %.2f)%n",
                first ? "✅" : "❌", firstAmount, first ? "виконано" : "відхилено",
                bank.getWithdrawalTotal("UA-01", firstAmount));

        double secondAmount = 2500.0;
        boolean second = bank.transfer("UA-02", "UA-03", secondAmount);
        System.out.printf("  %s Переказ UA-02 -> UA-03 на %.2f грн %s (порушення мін. залишку 1000.00)%n",
                second ? "✅" : "❌", secondAmount, second ? "виконано" : "відхилено");

        double thirdAmount = 1500.0;
        boolean third = bank.transfer("UA-02", "UA-01", thirdAmount);
        System.out.printf("  %s Переказ UA-02 -> UA-01 на %.2f грн %s (Savings: комісія 0%%)%n%n",
                third ? "✅" : "❌", thirdAmount, third ? "виконано" : "відхилено");

        int closed = bank.closeZeroBalanceAccounts();
        System.out.println("--- Закриття порожніх рахунків через Iterator ---");
        System.out.printf("  🗑️ Закрито рахунків із балансом 0.00: %d (UA-04)%n%n", closed);

        System.out.println("--- Активні рахунки та лічильники операцій ---");
        bank.printActiveAccounts();

        HashMap<String, Double> balances = bank.getBalanceByOwner();
        System.out.println("--- Сумарний капітал по власниках (HashMap) ---");
        double total = 0.0;
        for (Map.Entry<String, Double> entry : balances.entrySet()) {
            System.out.printf("  • %s:  %.2f грн%n", entry.getKey(), entry.getValue());
            total += entry.getValue();
        }
        System.out.printf("  💰 Загальний фонд банку: %.2f грн%n", total);
        System.out.println("========================================================================");
    }
}

abstract class Account {
    private final String iban;
    private final String owner;
    protected double balance;

    protected Account(String iban, String owner, double initialBalance) {
        if (iban == null || iban.isBlank() || owner == null || owner.isBlank()
                || initialBalance < 0.0) {
            throw new IllegalArgumentException("Некоректні дані рахунку");
        }
        this.iban = iban;
        this.owner = owner;
        this.balance = initialBalance;
    }

    public boolean deposit(double amount) {
        if (amount <= 0.0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
            return false;
        }
        balance += amount;
        return true;
    }

    public abstract boolean withdraw(double amount);

    /** Повна сума, яка буде списана з рахунку з урахуванням комісії. */
    public abstract double getWithdrawalTotal(double amount);

    public abstract String getAccountType();

    public String getIban() {
        return iban;
    }

    public String getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }
}

class StandardAccount extends Account {
    StandardAccount(String iban, String owner, double initialBalance) {
        super(iban, owner, initialBalance);
    }

    @Override
    public boolean withdraw(double amount) {
        double total = getWithdrawalTotal(amount);
        if (amount <= 0.0 || Double.isNaN(amount) || Double.isInfinite(amount)
                || balance < total) {
            return false;
        }
        balance -= total;
        return true;
    }

    @Override
    public double getWithdrawalTotal(double amount) {
        return amount * 1.01;
    }

    @Override
    public String getAccountType() {
        return "Standard";
    }
}

class SavingsAccount extends Account {
    SavingsAccount(String iban, String owner, double initialBalance) {
        super(iban, owner, initialBalance);
    }

    @Override
    public boolean withdraw(double amount) {
        double total = getWithdrawalTotal(amount);
        if (amount <= 0.0 || Double.isNaN(amount) || Double.isInfinite(amount)
                || balance - total < 1000.0) {
            return false;
        }
        balance -= total;
        return true;
    }

    @Override
    public double getWithdrawalTotal(double amount) {
        return amount;
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }
}

class Bank {
    private final HashMap<String, Account> accounts = new HashMap<>();
    private final HashMap<String, Integer> txCountByIban = new HashMap<>();

    public boolean openAccount(Account account) {
        if (account == null || accounts.containsKey(account.getIban())) {
            return false;
        }
        accounts.put(account.getIban(), account);
        txCountByIban.put(account.getIban(), 0);
        return true;
    }

    public boolean transfer(String fromIban, String toIban, double amount) {
        Account from = accounts.get(fromIban);
        Account to = accounts.get(toIban);
        if (from == null || to == null || fromIban.equals(toIban) || amount <= 0.0) {
            return false;
        }
        if (!from.withdraw(amount)) {
            return false;
        }
        if (!to.deposit(amount)) {
            return false;
        }
        txCountByIban.put(fromIban, txCountByIban.getOrDefault(fromIban, 0) + 1);
        txCountByIban.put(toIban, txCountByIban.getOrDefault(toIban, 0) + 1);
        return true;
    }

    public double getWithdrawalTotal(String iban, double amount) {
        Account account = accounts.get(iban);
        return account == null ? 0.0 : account.getWithdrawalTotal(amount);
    }

    public int closeZeroBalanceAccounts() {
        int closed = 0;
        Iterator<Map.Entry<String, Account>> iterator = accounts.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Account> entry = iterator.next();
            if (entry.getValue().getBalance() == 0.0) {
                txCountByIban.remove(entry.getKey());
                iterator.remove();
                closed++;
            }
        }
        return closed;
    }

    public HashMap<String, Double> getBalanceByOwner() {
        HashMap<String, Double> result = new HashMap<>();
        for (Account account : accounts.values()) {
            result.put(account.getOwner(),
                    result.getOrDefault(account.getOwner(), 0.0) + account.getBalance());
        }
        return result;
    }

    public HashMap<String, Integer> getTxCountsCopy() {
        return new HashMap<>(txCountByIban);
    }

    void printActiveAccounts() {
        HashMap<String, Integer> txCounts = getTxCountsCopy();
        for (Map.Entry<String, Account> entry : accounts.entrySet()) {
            Account account = entry.getValue();
            System.out.printf("  • %s [%-8s | %s]: %7.2f грн | Операцій: %d%n",
                    account.getIban(), account.getAccountType(), account.getOwner(),
                    account.getBalance(), txCounts.getOrDefault(account.getIban(), 0));
        }
    }
}
