package practice09;

import java.util.Arrays;
import java.util.Locale;

/**
 * Завдання 2: конфігуратор робочої станції.
 */

public class Task2WorkstationConfigurator {

    public static void main(String[] args) {
        System.out.println("================ КОНФІГУРАТОР РОБОЧОЇ СТАНЦІЇ (КОМПОЗИЦІЯ) ================");

        Motherboard motherboard = new Motherboard("ASUS ROG B650", "AM5", 4);
        PowerSupplyUnit powerSupply = new PowerSupplyUnit("Seasonic 750W Gold", 750, 0.90);
        WorkstationPC workstation = new WorkstationPC("DeepLearning-Rig", motherboard, powerSupply);

        ProcessorUnit incompatibleCpu = new ProcessorUnit(
                "Intel Core i9", 78900.0, "LGA1700", 24, 5.8, 253);
        ProcessorUnit processor = new ProcessorUnit(
                "AMD Ryzen 9 7950X", 25800.0, "AM5", 16, 5.7, 170);
        GraphicsAccelerator graphicsCard = new GraphicsAccelerator(
                "NVIDIA RTX 4080 Super", 49200.0, 16, 456, 320);
        GraphicsAccelerator tooPowerfulGraphicsCard = new GraphicsAccelerator(
                "NVIDIA RTX 5090 Prototype", 90000.0, 32, 768, 500);

        System.out.println("[ПЕРЕВІРКА СУМІСНОСТІ]:");
        workstation.installComponent(incompatibleCpu);
        workstation.installComponent(processor);
        workstation.installComponent(graphicsCard);
        workstation.installComponent(tooPowerfulGraphicsCard);

        int[] samples = {7400, 7200, 7350};
        NvmeSsdDrive ssd = new NvmeSsdDrive(
                "Samsung 990 Pro 2TB", 3900.0, 2000, 7450, samples);
        samples[0] = 1;
        workstation.installComponent(ssd);
        System.out.println("Захисне копіювання NVMe: перший тест після зміни зовнішнього масиву = "
                + ssd.getSpeedSamples()[0] + " МБ/с");

        System.out.println();
        System.out.println(workstation);
    }
}

final class Motherboard {
    private final String model;
    private final String socketType;
    private final int maxExpansionSlots;

    public Motherboard(String model, String socketType, int maxExpansionSlots) {
        this.model = requireText(model, "Модель материнської плати");
        this.socketType = requireText(socketType, "Тип сокета");
        if (maxExpansionSlots < 1 || maxExpansionSlots > 8) {
            throw new IllegalArgumentException("Кількість слотів має бути від 1 до 8");
        }
        this.maxExpansionSlots = maxExpansionSlots;
    }

    public boolean isSocketCompatible(String cpuSocket) {
        return cpuSocket != null && socketType.equalsIgnoreCase(cpuSocket.trim());
    }

    public String getModel() {
        return model;
    }

    public String getSocketType() {
        return socketType;
    }

    public int getMaxExpansionSlots() {
        return maxExpansionSlots;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " не може бути порожньою");
        }
        return value.trim();
    }
}

final class PowerSupplyUnit {
    private final String model;
    private final int maxOutputWatts;
    private final double efficiencyCoefficient;

    public PowerSupplyUnit(String model, int maxOutputWatts, double efficiencyCoefficient) {
        this.model = requireText(model, "Модель БЖ");
        if (maxOutputWatts <= 0) {
            throw new IllegalArgumentException("Потужність БЖ має бути додатною");
        }
        if (efficiencyCoefficient < 0.80 || efficiencyCoefficient > 0.96) {
            throw new IllegalArgumentException("ККД БЖ має бути в межах [0.80; 0.96]");
        }
        this.maxOutputWatts = maxOutputWatts;
        this.efficiencyCoefficient = efficiencyCoefficient;
    }

    public int getSafeContinuousWatts() {
        return (int) (maxOutputWatts * 0.85);
    }

    public double calculateWallPowerDraw(int internalLoadWatts) {
        if (internalLoadWatts < 0) {
            throw new IllegalArgumentException("Внутрішнє навантаження не може бути від'ємним");
        }
        return internalLoadWatts / efficiencyCoefficient;
    }

    public String getModel() {
        return model;
    }

    public int getMaxOutputWatts() {
        return maxOutputWatts;
    }

    public double getEfficiencyCoefficient() {
        return efficiencyCoefficient;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " не може бути порожньою");
        }
        return value.trim();
    }
}

abstract class AbstractHardwareComponent {
    private final String modelName;
    private final double priceUah;

    protected AbstractHardwareComponent(String modelName, double priceUah) {
        if (modelName == null || modelName.isBlank()) {
            throw new IllegalArgumentException("Назва комплектуючої не може бути порожньою");
        }
        if (priceUah < 0 || !Double.isFinite(priceUah)) {
            throw new IllegalArgumentException("Ціна не може бути від'ємною або нескінченною");
        }
        this.modelName = modelName.trim();
        this.priceUah = priceUah;
    }

    public String getModelName() {
        return modelName;
    }

    public double getPriceUah() {
        return priceUah;
    }

    public abstract int getPowerWatts();

    public abstract double getBenchmarkScore();

    public abstract String getCategory();

    @Override
    public String toString() {
        return String.format(Locale.US, "[%s] %s (%,d Вт | Score: %.1f | %.2f грн)",
                getCategory(), modelName, getPowerWatts(), getBenchmarkScore(), priceUah);
    }
}

final class ProcessorUnit extends AbstractHardwareComponent {
    private final String socket;
    private final int cores;
    private final double boostClockGhz;
    private final int tdpWatts;

    public ProcessorUnit(String modelName, double priceUah, String socket,
                         int cores, double boostClockGhz, int tdpWatts) {
        super(modelName, priceUah);
        if (socket == null || socket.isBlank() || cores <= 0 || boostClockGhz <= 0 || tdpWatts < 0) {
            throw new IllegalArgumentException("Некоректні параметри процесора");
        }
        this.socket = socket.trim();
        this.cores = cores;
        this.boostClockGhz = boostClockGhz;
        this.tdpWatts = tdpWatts;
    }

    @Override
    public int getPowerWatts() {
        return tdpWatts;
    }

    @Override
    public double getBenchmarkScore() {
        return cores * boostClockGhz * 120.0;
    }

    @Override
    public String getCategory() {
        return "CPU";
    }

    public String getSocket() {
        return socket;
    }
}

final class GraphicsAccelerator extends AbstractHardwareComponent {
    private final int vramGb;
    private final int tensorCores;
    private final int boardPowerWatts;

    public GraphicsAccelerator(String modelName, double priceUah, int vramGb,
                               int tensorCores, int boardPowerWatts) {
        super(modelName, priceUah);
        if (vramGb <= 0 || tensorCores < 0 || boardPowerWatts < 0) {
            throw new IllegalArgumentException("Некоректні параметри відеокарти");
        }
        this.vramGb = vramGb;
        this.tensorCores = tensorCores;
        this.boardPowerWatts = boardPowerWatts;
    }

    @Override
    public int getPowerWatts() {
        return boardPowerWatts;
    }

    @Override
    public double getBenchmarkScore() {
        return vramGb * 250.0 + tensorCores * 1.5;
    }

    @Override
    public String getCategory() {
        return "GPU";
    }
}

final class NvmeSsdDrive extends AbstractHardwareComponent {
    private final int capacityGb;
    private final int readSpeedMbSec;
    private final int[] speedSamples;

    public NvmeSsdDrive(String modelName, double priceUah, int capacityGb,
                        int readSpeedMbSec, int[] speedSamples) {
        super(modelName, priceUah);
        if (capacityGb <= 0 || readSpeedMbSec <= 0 || speedSamples == null || speedSamples.length == 0) {
            throw new IllegalArgumentException("Некоректні параметри NVMe SSD");
        }
        this.capacityGb = capacityGb;
        this.readSpeedMbSec = readSpeedMbSec;
        this.speedSamples = speedSamples.clone();
    }

    @Override
    public int getPowerWatts() {
        return 12;
    }

    @Override
    public double getBenchmarkScore() {
        return readSpeedMbSec * 0.25;
    }

    @Override
    public String getCategory() {
        return "NVMe SSD";
    }

    public int[] getSpeedSamples() {
        return speedSamples.clone();
    }

    public double getAverageSpeedSample() {
        return Arrays.stream(speedSamples).average().orElse(0.0);
    }
}

final class WorkstationPC {
    private final String buildName;
    private final Motherboard motherboard;
    private final PowerSupplyUnit psu;
    private final AbstractHardwareComponent[] components;
    private int componentCount;

    public WorkstationPC(String buildName, Motherboard motherboard, PowerSupplyUnit psu) {
        if (buildName == null || buildName.isBlank() || motherboard == null || psu == null) {
            throw new IllegalArgumentException("Некоректні параметри робочої станції");
        }
        this.buildName = buildName.trim();
        this.motherboard = motherboard;
        this.psu = psu;
        this.components = new AbstractHardwareComponent[motherboard.getMaxExpansionSlots()];
    }

    public boolean installComponent(AbstractHardwareComponent component) {
        if (component == null) {
            System.out.println("❌ Відмова: не можна встановити порожню комплектуючу.");
            return false;
        }
        if (componentCount >= components.length) {
            System.out.println("❌ Відмова: усі слоти розширення вже зайняті.");
            return false;
        }
        if (component instanceof ProcessorUnit processor
                && !motherboard.isSocketCompatible(processor.getSocket())) {
            System.out.printf("❌ Відмова: Процесор %s (%s) несумісний із платою %s (Сокет %s)!%n",
                    processor.getModelName(), processor.getSocket(), motherboard.getModel(),
                    motherboard.getSocketType());
            return false;
        }
        int newPower = getTotalPowerWatts() + component.getPowerWatts();
        if (newPower > psu.getSafeContinuousWatts()) {
            System.out.printf("❌ Відмова: встановлення %s створює навантаження %d Вт, "
                            + "що перевищує безпечний ліміт БЖ %d Вт.%n",
                    component.getModelName(), newPower, psu.getSafeContinuousWatts());
            return false;
        }
        components[componentCount++] = component;
        System.out.printf("✅ Встановлено: %s%n", component);
        return true;
    }

    public int getTotalPowerWatts() {
        int total = 0;
        for (int i = 0; i < componentCount; i++) {
            total += components[i].getPowerWatts();
        }
        return total;
    }

    public double getTotalSystemScore() {
        double total = 0.0;
        for (int i = 0; i < componentCount; i++) {
            total += components[i].getBenchmarkScore();
        }
        return total;
    }

    public double getTotalBuildPrice() {
        double total = 0.0;
        for (int i = 0; i < componentCount; i++) {
            total += components[i].getPriceUah();
        }
        return total;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();
        result.append("[ПАСПОРТ ЗБІРКИ '").append(buildName).append("']\n")
                .append(String.format(Locale.US, "  Материнська плата: %s (Socket: %s, Слотів: %d/%d)%n",
                        motherboard.getModel(), motherboard.getSocketType(), componentCount,
                        motherboard.getMaxExpansionSlots()))
                .append(String.format(Locale.US, "  Блок живлення:     %s (Безпечний ліміт 85%%: %d Вт, ККД: %.0f%%)%n",
                        psu.getModel(), psu.getSafeContinuousWatts(), psu.getEfficiencyCoefficient() * 100))
                .append(String.format(Locale.US, "  Внутрішнє споживання: %d Вт (З розетки з урахуванням ККД: %.2f Вт) -> %s%n",
                        getTotalPowerWatts(), psu.calculateWallPowerDraw(getTotalPowerWatts()),
                        getTotalPowerWatts() <= psu.getSafeContinuousWatts() ? "СТАБІЛЬНО!" : "НЕБЕЗПЕЧНО!"))
                .append(String.format(Locale.US, "  Сумарний індекс продуктивності: %.2f балів%n", getTotalSystemScore()))
                .append(String.format(Locale.US, "  Загальна вартість конфігурації: %.2f грн%n", getTotalBuildPrice()))
                .append("===========================================================================");
        return result.toString();
    }
}
