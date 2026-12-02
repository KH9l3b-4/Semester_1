package practice12;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;

/** Завдання 2: платіжний фільтр банку та фінансовий аудит. */

public class Task2PaymentFilterAndAudit {

    public static void main(String[] args) {
        HashSet<String> blockedShops = new HashSet<>();
        blockedShops.add("ScamShop");
        blockedShops.add("FakeStore");

        PaymentProcessor processor = new PaymentProcessor(blockedShops, 20_000.0);
        processor.addPayment(new CardPayment("P-01", "Rozetka", 4_000.0));
        processor.addPayment(new CardPayment("P-01", "Rozetka", 4_000.0));
        processor.addPayment(new TransferPayment("P-02", "Comfy", 10_000.0));
        processor.addPayment(new CardPayment("P-03", "ScamShop", 5_000.0));
        processor.addPayment(new CardPayment("P-04", "LuxWatch", 25_000.0));
        processor.addPayment(new CardPayment("P-05", "Rozetka", 2_000.0));
        processor.addPayment(new TransferPayment("P-06", "Allo", 5_000.0));

        System.out.println("================ 🛡️ БАНКІВСЬКИЙ ПЛАТІЖНИЙ ФІЛЬТР 🛡️ ================");
        System.out.printf("Чорний список магазинів [%d]: %s%n", blockedShops.size(), blockedShops);
        System.out.printf("Ліміт одного платежу: %.2f грн | Вхідних платежів: %d%n%n",
                processor.getMaxLimit(), processor.getPaymentsCopy().size());

        System.out.println("--- Очищення черги через Iterator.remove() ---");
        int removed = processor.cleanPayments();

        ArrayList<Payment> approved = processor.getPaymentsCopy();
        System.out.printf("%n--- Схвалені платежі (залишилось %d) ---%n", approved.size());
        for (Payment payment : approved) {
            System.out.printf("  ✅ %-4s | %-7s | Сума: %8.2f | Комісія: %6.2f | Нетто: %8.2f грн%n",
                    payment.getId(), payment.getShopName(), payment.getAmount(),
                    payment.calculateFee(), payment.getNetAmount());
        }

        System.out.println("\n--- Фінансовий підсумок ---");
        System.out.printf("Видалено платежів: %d | Схвалено: %d%n", removed, approved.size());
        System.out.printf("Загальна сума (брутто): %.2f грн%n", processor.getTotalGross());
        System.out.printf("Загальна комісія:       %.2f грн%n", processor.getTotalFees());
        System.out.printf("Чиста сума (нетто):     %.2f грн%n",
                processor.getTotalGross() - processor.getTotalFees());
        System.out.printf("Унікальні магазини [%d]: %s%n", processor.getApprovedShops().size(),
                processor.getApprovedShops());
        System.out.println("====================================================================");
    }
}

abstract class Payment {
    private final String id;
    private final String shopName;
    private final double amount;

    protected Payment(String id, String shopName, double amount) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Ідентифікатор платежу не може бути порожнім");
        }
        if (shopName == null || shopName.isBlank()) {
            throw new IllegalArgumentException("Назва магазину не може бути порожньою");
        }
        if (!Double.isFinite(amount) || amount <= 0.0) {
            throw new IllegalArgumentException("Сума платежу має бути додатною");
        }
        this.id = id;
        this.shopName = shopName;
        this.amount = amount;
    }

    public String getId() { return id; }

    public String getShopName() { return shopName; }

    public double getAmount() { return amount; }

    public abstract double calculateFee();

    public double getNetAmount() { return amount - calculateFee(); }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Payment payment)) return false;
        return id.equals(payment.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}

class CardPayment extends Payment {
    CardPayment(String id, String shopName, double amount) {
        super(id, shopName, amount);
    }

    @Override
    public double calculateFee() { return getAmount() * 0.015; }
}

class TransferPayment extends Payment {
    TransferPayment(String id, String shopName, double amount) {
        super(id, shopName, amount);
    }

    @Override
    public double calculateFee() { return getAmount() * 0.02 + 20.0; }
}

class PaymentProcessor {
    private final ArrayList<Payment> payments = new ArrayList<>();
    private final HashSet<String> blockedShops;
    private final double maxLimit;

    PaymentProcessor(HashSet<String> blockedShops, double maxLimit) {
        if (blockedShops == null) {
            throw new IllegalArgumentException("Чорний список не може бути null");
        }
        if (!Double.isFinite(maxLimit) || maxLimit <= 0.0) {
            throw new IllegalArgumentException("Ліміт має бути додатним");
        }
        this.blockedShops = new HashSet<>(blockedShops);
        this.maxLimit = maxLimit;
    }

    public void addPayment(Payment payment) {
        payments.add(Objects.requireNonNull(payment, "Платіж не може бути null"));
    }

    public double getMaxLimit() { return maxLimit; }

    public HashSet<String> getBlockedShopsCopy() { return new HashSet<>(blockedShops); }

    public ArrayList<Payment> getPaymentsCopy() { return new ArrayList<>(payments); }

    public int cleanPayments() {
        HashSet<String> seenIds = new HashSet<>();
        int removed = 0;
        Iterator<Payment> iterator = payments.iterator();
        while (iterator.hasNext()) {
            Payment payment = iterator.next();
            if (!seenIds.add(payment.getId())) {
                System.out.printf("  ❌ [ДУБЛІКАТ]      %s | %s (%.2f грн) — видалено!%n",
                        payment.getId(), payment.getShopName(), payment.getAmount());
                iterator.remove();
                removed++;
            } else if (blockedShops.contains(payment.getShopName())) {
                System.out.printf("  ❌ [ЧОРНИЙ СПИСОК] %s | %s (%.2f грн) — видалено!%n",
                        payment.getId(), payment.getShopName(), payment.getAmount());
                iterator.remove();
                removed++;
            } else if (payment.getAmount() > maxLimit) {
                System.out.printf("  ❌ [ПОНАД ЛІМІТ]   %s | %s (%.2f грн) — видалено!%n",
                        payment.getId(), payment.getShopName(), payment.getAmount());
                iterator.remove();
                removed++;
            }
        }
        return removed;
    }

    public double getTotalGross() {
        double total = 0.0;
        for (Payment payment : payments) total += payment.getAmount();
        return total;
    }

    public double getTotalFees() {
        double total = 0.0;
        for (Payment payment : payments) total += payment.calculateFee();
        return total;
    }

    public HashSet<String> getApprovedShops() {
        HashSet<String> shops = new HashSet<>();
        for (Payment payment : payments) shops.add(payment.getShopName());
        return shops;
    }
}
