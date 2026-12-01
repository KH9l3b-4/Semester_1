package practice10;

/** Завдання 5: поліморфне полювання Відьмака на монстрів. */

public class Task5WitcherBestiaryAndMutagenSim {

    public static void main(String[] args) {
        AbstractMonster[] contracts = {
                new RoyalGriffin("Королівський Грифон", "Гібриди", 400),
                new Noonwraith("Полудниця з Білого Саду", "Примари", 300),
                new HigherVampire("Вищий Вампір Детлафф", "Вампіри", 650),
                new AncientLeshen("Прадавній Лісовик", "Релікти", 700)
        };
        WitcherHunter geralt = new WitcherHunter("Ґеральт із Рівії", "Школа Вовка", 220, 150);

        System.out.println("================ 🐺 ВІДЬМАК 3: БЕСТІАРІЙ ТА ПОЛІМОРФНЕ ПОЛЮВАННЯ 🐺 ================");
        System.out.printf("Мисливець: %s (%s | Срібний меч: %d ATK | Інтенсивність Знаків: %d%%)%n%n",
                geralt.getName(), geralt.getSchoolName(), geralt.getSilverSwordAttack(), geralt.getSignIntensity());

        int number = 1;
        for (AbstractMonster monster : contracts) {
            System.out.printf("--- КОНТРАКТ №%d: %s ---%n", number++, monster);
            System.out.println(monster.getBattleCry());
            int damage = geralt.executeSilverStrike(monster);
            System.out.printf("⚔️ [final executeSilverStrike] Срібний удар завдає %d шкоди! (Залишок HP: %d/%d)%n%n",
                    damage, monster.getHp(), monster.getMaxHp());
        }
        System.out.println("====================================================================================");
    }
}

interface FlyingMonster {
    boolean isAirborne();

    void knockDownToGround();
}

interface RegeneratingMonster {
    int regenerateHealth();

    void applyMoonDustBomb();
}

interface SpectralPhantom {
    boolean isIncorporeal();

    void bindWithYrdenSign();
}

abstract class AbstractMonster {
    private final String name;
    private final String bestiaryCategory;
    protected int hp;
    protected final int maxHp;

    protected AbstractMonster(String name, String bestiaryCategory, int maxHp) {
        if (name == null || name.isBlank() || bestiaryCategory == null || bestiaryCategory.isBlank() || maxHp <= 0) {
            throw new IllegalArgumentException("Некоректні дані монстра");
        }
        this.name = name;
        this.bestiaryCategory = bestiaryCategory;
        this.maxHp = maxHp;
        this.hp = maxHp;
    }

    public abstract int calculateMonsterAttack();

    public abstract String getBattleCry();

    public final boolean isAlive() {
        return hp > 0;
    }

    /** Срібло завдає менше шкоди істотам, які ще мають активний захист. */
    public void receiveDamage(int damage) {
        if (damage <= 0 || !isAlive()) return;
        int effectiveDamage = damage;
        if (this instanceof FlyingMonster flying && flying.isAirborne()) {
            effectiveDamage = (int) Math.ceil(effectiveDamage * 0.5);
        }
        if (this instanceof SpectralPhantom phantom && phantom.isIncorporeal()) {
            effectiveDamage = (int) Math.ceil(effectiveDamage * 0.2);
        }
        hp = Math.max(0, hp - effectiveDamage);
    }

    public final String getName() { return name; }

    public final String getBestiaryCategory() { return bestiaryCategory; }

    public final int getHp() { return hp; }

    public final int getMaxHp() { return maxHp; }

    @Override
    public String toString() {
        return String.format("%s [%s | HP: %d/%d]", name, bestiaryCategory, hp, maxHp);
    }
}

class RoyalGriffin extends AbstractMonster implements FlyingMonster {
    private boolean airborne = true;

    public RoyalGriffin(String name, String category, int maxHp) {
        super(name, category, maxHp);
    }

    @Override public int calculateMonsterAttack() { return 250; }

    @Override public String getBattleCry() {
        return "🦅 Грифон ширяє високо в небі! Удар мечем без підготовки завдав би лише 50% шкоди.";
    }

    @Override public boolean isAirborne() { return airborne; }

    @Override public void knockDownToGround() {
        if (airborne) {
            airborne = false;
            System.out.println("💨 [instanceof FlyingMonster] Ґеральт складає пальці у Знак ААРД! Грифона збито на землю!");
        }
    }
}

class Noonwraith extends AbstractMonster implements SpectralPhantom {
    private boolean incorporeal = true;

    public Noonwraith(String name, String category, int maxHp) {
        super(name, category, maxHp);
    }

    @Override public int calculateMonsterAttack() { return 260; }

    @Override public String getBattleCry() {
        return "👻 Примара нематеріальна (поглинає 80% ударів).";
    }

    @Override public boolean isIncorporeal() { return incorporeal; }

    @Override public void bindWithYrdenSign() {
        if (incorporeal) {
            incorporeal = false;
            System.out.println("🟣 [instanceof SpectralPhantom] Ґеральт креслить на землі магічне коло Знаку ІРДЕН! Примару матеріалізовано!");
        }
    }
}

class HigherVampire extends AbstractMonster implements FlyingMonster, RegeneratingMonster {
    private boolean airborne = true;
    private boolean regenerationBlocked;
    private final int regenerationAmount;

    public HigherVampire(String name, String category, int maxHp) {
        this(name, category, maxHp, 120);
    }

    public HigherVampire(String name, String category, int maxHp, int regenerationAmount) {
        super(name, category, maxHp);
        this.regenerationAmount = regenerationAmount;
    }

    @Override public int calculateMonsterAttack() { return 330; }

    @Override public String getBattleCry() {
        return "🦇 Множинний контракт (FlyingMonster + RegeneratingMonster)!";
    }

    @Override public boolean isAirborne() { return airborne; }

    @Override public void knockDownToGround() {
        airborne = false;
        System.out.println("💨 [instanceof FlyingMonster] Телеїнетичний імпульс Аарду перериває піке вампіра!");
    }

    @Override public int regenerateHealth() {
        if (regenerationBlocked || !isAlive()) return 0;
        int restored = Math.min(regenerationAmount, getMaxHp() - getHp());
        hp += restored;
        return restored;
    }

    @Override public void applyMoonDustBomb() {
        regenerationBlocked = true;
        System.out.println("💣 [instanceof RegeneratingMonster] Ґеральт підриває бомбу 'Місячний Пил'! Срібні ошурки блокують регенерацію!");
    }
}

final class AncientLeshen extends AbstractMonster implements RegeneratingMonster {
    private boolean regenerationBlocked;

    public AncientLeshen(String name, String category, int maxHp) {
        super(name, category, maxHp);
    }

    @Override public int calculateMonsterAttack() { return 400; }

    @Override public String getBattleCry() {
        return "🌲 Прадавній Лісовик скликає коріння лісу!";
    }

    @Override public int regenerateHealth() {
        if (regenerationBlocked || !isAlive()) return 0;
        int restored = Math.min(80, getMaxHp() - getHp());
        hp += restored;
        return restored;
    }

    @Override public void applyMoonDustBomb() {
        regenerationBlocked = true;
        System.out.println("💣 [instanceof RegeneratingMonster] Місячний пил блокує відновлення Лісовика!");
    }
}

class WitcherHunter {
    private final String name;
    private final String schoolName;
    private final int silverSwordAttack;
    private final int signIntensity;

    public WitcherHunter(String name, String schoolName, int silverSwordAttack, int signIntensity) {
        this.name = name;
        this.schoolName = schoolName;
        this.silverSwordAttack = silverSwordAttack;
        this.signIntensity = signIntensity;
    }

    public void applyBestiaryTactics(AbstractMonster target) {
        if (target instanceof SpectralPhantom phantom && phantom.isIncorporeal()) {
            phantom.bindWithYrdenSign();
        }
        if (target instanceof FlyingMonster flying && flying.isAirborne()) {
            flying.knockDownToGround();
        }
        if (target instanceof RegeneratingMonster regenerating) {
            regenerating.applyMoonDustBomb();
        }
    }

    public final int executeSilverStrike(AbstractMonster target) {
        if (target == null || !target.isAlive()) return 0;
        applyBestiaryTactics(target);
        int damage = target.calculateMonsterAttack();
        target.receiveDamage(damage);
        return damage;
    }

    public String getName() { return name; }

    public String getSchoolName() { return schoolName; }

    public int getSilverSwordAttack() { return silverSwordAttack; }

    public int getSignIntensity() { return signIntensity; }
}
