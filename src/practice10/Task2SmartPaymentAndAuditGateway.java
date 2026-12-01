package practice10;

/** Завдання 2: поліморфний FinTech-шлюз платежів. */

public class Task2SmartPaymentAndAuditGateway {

    public static void main(String[] args) {
        AbstractPaymentTransaction[] ledger = {
                new PremiumCardPayment("TX-101", 20_000.0, "Visa Infinite", 0.03),
                new CryptoUsdtPayment("TX-102", 8_500.0, "USDT TRC-20", "0x9f8a...c4", 18),
                new TaxTreasuryPayment("TX-103", 5_000.0, "ДержКазначейство")
        };

        System.out.println("================ ПРОЦЕСИНГОВИЙ ЦЕНТР FINTECH (POLYMORPHISM & INTERFACES) ================");
        AuditReport report = auditLedger(ledger);
        System.out.printf("%n[ПІДСУМКОВИЙ ЗВІТ ШЛЮЗУ]:%n"
                        + "  Сумарний базовий оборот: %8.2f грн%n"
                        + "  Сумарна комісія шлюзу:   %8.2f грн%n"
                        + "  Сумарний виплачений кешбек: %4.2f грн%n",
                report.totalBaseAmount(), report.totalFees(), report.totalCashback());
        System.out.println("=========================================================================================");
    }

    /** Проводить пакет платежів і виконує аудит їхніх додаткових можливостей. */
    public static AuditReport auditLedger(AbstractPaymentTransaction[] ledger) {
        double turnover = 0.0;
        double fees = 0.0;
        double cashback = 0.0;

        System.out.println("[1. ПРОВЕДЕННЯ ПАКЕТУ ТРАНЗАКЦІЙ (final process())]:");
        for (AbstractPaymentTransaction tx : ledger) {
            boolean processed = tx.process();
            double fee = tx.calculateFee();
            if (processed) {
                turnover += tx.getBaseAmountUah();
                fees += fee;
            }
            System.out.printf("  %s [%s | %s] Сума: %8.2f грн | Комісія: %6.2f грн | Всього: %8.2f грн%n",
                    processed ? "✅" : "❌", tx.getTxId(), tx.getPaymentChannel(),
                    tx.getBaseAmountUah(), fee, tx.getTotalCharged());
        }

        System.out.println("\n[2. АВТОМАТИЧНИЙ АУДИТ МОЖЛИВОСТЕЙ (Pattern Matching instanceof)]:");
        for (AbstractPaymentTransaction tx : ledger) {
            if (tx instanceof CashbackCapable cashbackPayment) {
                double calculated = tx.getBaseAmountUah() * cashbackPayment.getCashbackRate();
                double awarded = cashbackPayment.calculateCashback(tx.getBaseAmountUah());
                cashback += awarded;
                System.out.printf("  💰 [CashbackCapable] %s: розрахунковий %.0f%% = %.2f грн -> нараховано %.2f грн%s%n",
                        tx.getTxId(), cashbackPayment.getCashbackRate() * 100, calculated, awarded,
                        calculated > CashbackCapable.MAX_CASHBACK_UAH ? " (Ліміт MAX_CASHBACK_UAH!)" : "");
            }
            if (tx instanceof BlockchainVerifiable blockchain) {
                System.out.printf("  ⛓️ [BlockchainVerifiable] %s: Hash=%s, Підтверджень=%d (Finalized: %s)%n",
                        tx.getTxId(), blockchain.getTxHash(), blockchain.getConfirmations(), blockchain.isFinalized());
            }
            if (tx instanceof Refundable refundable && "TX-101".equals(tx.getTxId())) {
                boolean refunded = refundable.requestRefund("Подвійне списання");
                System.out.printf("  🔄 [Refundable] Спроба повернення %s ('Подвійне списання'): %s%n",
                        tx.getTxId(), refunded ? "УСПІШНО ПОВЕРНЕНО!" : "ВІДХИЛЕНО");
            }
        }
        return new AuditReport(turnover, fees, cashback);
    }

    public record AuditReport(double totalBaseAmount, double totalFees, double totalCashback) { }
}

interface CashbackCapable {
    double MAX_CASHBACK_UAH = 500.0;

    double getCashbackRate();

    default double calculateCashback(double baseAmount) {
        return Math.min(MAX_CASHBACK_UAH, Math.max(0.0, baseAmount * getCashbackRate()));
    }
}

interface Refundable {
    boolean requestRefund(String reason);

    boolean isRefunded();
}

interface BlockchainVerifiable {
    String getTxHash();

    int getConfirmations();

    default boolean isFinalized() {
        return getConfirmations() >= 12;
    }
}

abstract class AbstractPaymentTransaction {
    private final String txId;
    private final double baseAmountUah;
    private boolean processed;

    protected AbstractPaymentTransaction(String txId, double baseAmountUah) {
        if (txId == null || txId.isBlank()) {
            throw new IllegalArgumentException("Ідентифікатор транзакції не може бути порожнім");
        }
        this.txId = txId;
        this.baseAmountUah = baseAmountUah;
    }

    public abstract double calculateFee();

    public abstract String getPaymentChannel();

    public final boolean process() {
        if (baseAmountUah <= 0.0 || processed) {
            return false;
        }
        double fee = calculateFee();
        if (!Double.isFinite(fee) || fee < 0.0) {
            return false;
        }
        processed = true;
        return true;
    }

    public final double getTotalCharged() {
        return baseAmountUah + calculateFee();
    }

    public final String getTxId() { return txId; }

    public final double getBaseAmountUah() { return baseAmountUah; }

    public final boolean isProcessed() { return processed; }
}

class PremiumCardPayment extends AbstractPaymentTransaction implements CashbackCapable, Refundable {
    private final String maskedPan;
    private final double cashbackRate;
    private boolean refunded;

    PremiumCardPayment(String txId, double amount, String maskedPan, double cashbackRate) {
        super(txId, amount);
        this.maskedPan = maskedPan;
        this.cashbackRate = cashbackRate;
    }

    @Override public double calculateFee() { return getBaseAmountUah() * 0.01; }

    @Override public String getPaymentChannel() { return maskedPan; }

    @Override public double getCashbackRate() { return cashbackRate; }

    @Override public boolean requestRefund(String reason) {
        if (reason == null || reason.isBlank() || !isProcessed() || refunded) return false;
        refunded = true;
        return true;
    }

    @Override public boolean isRefunded() { return refunded; }
}

class CryptoUsdtPayment extends AbstractPaymentTransaction implements CashbackCapable, BlockchainVerifiable {
    private final String channel;
    private final String txHash;
    private final int confirmations;

    CryptoUsdtPayment(String txId, double amount, String channel, String txHash, int confirmations) {
        super(txId, amount);
        this.channel = channel;
        this.txHash = txHash;
        this.confirmations = confirmations;
    }

    @Override public double calculateFee() { return 40.0; }

    @Override public String getPaymentChannel() { return channel; }

    @Override public double getCashbackRate() { return 0.01; }

    @Override public String getTxHash() { return txHash; }

    @Override public int getConfirmations() { return confirmations; }
}

final class TaxTreasuryPayment extends AbstractPaymentTransaction implements Refundable {
    private final String channel;
    private boolean refunded;

    TaxTreasuryPayment(String txId, double amount, String channel) {
        super(txId, amount);
        this.channel = channel;
    }

    @Override public double calculateFee() { return 0.0; }

    @Override public String getPaymentChannel() { return channel; }

    @Override public boolean requestRefund(String reason) {
        if (reason == null || reason.isBlank() || !isProcessed() || refunded) return false;
        refunded = true;
        return true;
    }

    @Override public boolean isRefunded() { return refunded; }
}
