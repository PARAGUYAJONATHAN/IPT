import java.util.*;

// A defender you can hire
class Unit {
    String name;
    int attack, price;
    boolean traitor = false;   // secretly works for the enemy?

    Unit(String name, int attack, int price) {
        this.name = name;
        this.attack = attack;
        this.price = price;
    }
}

class Main {

    // ===== SETTINGS (tweak these to change difficulty) =====
    static final int WAVES = 5, INCOME = 30, MAX_ARMY = 6;
    static final int MAX_WALL = 100, REPAIR_COST = 20, SPY_COST = 15;
    static final int ARMOR_PER_WAVE = 2;        // enemies get tougher every wave
    static final double TRAITOR_CHANCE = 0.4;   // chance of a new traitor each wave (from wave 2)
    static final double WARNING_CHANCE = 0.7;   // chance you are warned when there is one
    static final double FALSE_ALARM = 0.2;      // chance you are warned when there is none

    static final Unit[] SHOP = {
        new Unit("Archer", 8, 25),
        new Unit("Knight", 15, 45),
        new Unit("Catapult", 30, 80)
    };

    static List<Unit> army = new ArrayList<>();
    static int gold = 50, wall = 50, wave = 0;
    static Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== CASTLE DEFENSE ===\nSurvive " + WAVES + " waves. Beware of traitors!");

        while (wall > 0 && wave < WAVES) {
            wave++;
            gold += INCOME;
            System.out.println("\n=== Wave " + wave + " of " + WAVES + " (+" + INCOME + " gold) ===");
            if (wave >= 2) traitorEvent();
            prepare();
            battle();
        }

        System.out.println(wall > 0 ? "\n*** VICTORY! The castle survived! *"
                                    : "\n*** DEFEAT! The wall fell on wave " + wave + ". *");
    }

    // The player can act as many times as they like, then starts the battle
    static void prepare() {
        while (true) {
            showStatus();
            System.out.println("1: Hire defender\n2: Repair wall (" + REPAIR_COST + " gold = +10 HP)"
                    + "\n3: Ready! Let the wave come\n4: Spy check (" + SPY_COST + " gold)");

            int choice = readNumber("Choice: ");
             if (choice == 1) hire();    
            else if (choice == 2) repair();
            else if (choice == 3) return;
            else if (choice == 4) spyCheck();
            else System.out.println("Pick 1, 2, 3 or 4.");
        }
    }

    static void battle() {
        int enemy = enemyBase() + dice(10);
        int yours = armyAttack();
        System.out.println("\nEnemy strength: " + enemy + "\nYour army deals: " + yours);

        if (yours >= enemy) {
            gold += 10 + wave * 2;
            System.out.println("Wave crushed! Loot: +" + (10 + wave * 2) + " gold");
        } else {
            wall -= enemy - yours;
            System.out.println("Enemies break through! The wall takes " + (enemy - yours) + " damage.");
        }
    }

    // Loyal units add damage, traitors subtract it. Enemy armor weakens every hit.
    static int armyAttack() {
        int total = 0;
        for (Unit u : army) {
            int power = Math.max(1, u.attack + dice(6) - ARMOR_PER_WAVE * wave);
            total += u.traitor ? -power : power;
        }
        return Math.max(total, 0);
    }

    static void hire() {
        for (int i = 0; i < SHOP.length; i++) {
            System.out.println((i + 1) + ": " + SHOP[i].name + " (" + SHOP[i].price + " gold, attack " + SHOP[i].attack + ")");
        }
        int pick = readNumber("Who do you hire? (0 = cancel) ");
        if (pick < 1 || pick > SHOP.length) return;

        Unit u = SHOP[pick - 1];
        if (army.size() >= MAX_ARMY) System.out.println("Your castle is full!");
        else if (gold < u.price) System.out.println("Not enough gold!");
        else {
            gold -= u.price;
            army.add(new Unit(u.name, u.attack, u.price));
            System.out.println("Hired: " + u.name + "!");
        }
    }

    static void repair() {
        if (wall >= MAX_WALL) System.out.println("The wall is already in perfect shape.");
        else if (gold < REPAIR_COST) System.out.println("Not enough gold!");
        else {
            gold -= REPAIR_COST;
            wall = Math.min(wall + 10, MAX_WALL);
            System.out.println("Wall repaired to " + wall + " HP.");
        }
    }

    // Banish all traitors and get half of their price back
    static void spyCheck() {
        if (gold < SPY_COST) {
            System.out.println("Not enough gold!");
            return;
        }
        gold -= SPY_COST;

        int caught = 0, refund = 0;
        for (int i = army.size() - 1; i >= 0; i--) {   // backwards, so removing is safe
            if (army.get(i).traitor) {
                caught++;
                refund += army.get(i).price / 2;
                army.remove(i);
            }
        }
        gold += refund;

        System.out.println(caught == 0 ? "Nothing found. Everyone is loyal (gold wasted)."
                : "Caught " + caught + " traitor(s)! Banished. Refund: " + refund + " gold.");
    }

    // A loyal defender may turn traitor. The warning is unreliable: it can be missing or false.
    static void traitorEvent() {
        List<Unit> loyal = new ArrayList<>();
        for (Unit u : army) {
            if (!u.traitor) loyal.add(u);
        }

        boolean planted = !loyal.isEmpty() && Math.random() < TRAITOR_CHANCE;
        if (planted) loyal.get((int) (Math.random() * loyal.size())).traitor = true;

        if (Math.random() < (planted ? WARNING_CHANCE : FALSE_ALARM)) {
            System.out.println("Strange whispers drift through the barracks...");
        }
    }

    static int enemyBase() { return 12 + wave * 5; }

    static int dice(int max) { return (int) (Math.random() * max) + 1; }   // 1 to max

    static void showStatus() {
        System.out.println("\n----------------------------------");
        System.out.println("Gold: " + gold + "   Wall: " + wall + "/" + MAX_WALL
                + "   Defenders: " + army.size() + "/" + MAX_ARMY);

        for (Unit type : SHOP) {
            int count = 0;
            for (Unit u : army) {
                if (u.name.equals(type.name)) count++;
            }
            System.out.print(type.name + " x" + count + "   ");
        }

        System.out.println("\nEnemy strength: " + (enemyBase() + 1) + " to " + (enemyBase() + 10)
                + "   Armor: " + ARMOR_PER_WAVE * wave);
        System.out.println("----------------------------------");
    }

    // Keeps asking until the player types a number
    static int readNumber(String question) {
        while (true) {
            System.out.print(question);
            if (!in.hasNextLine()) System.exit(0);
            try {
                return Integer.parseInt(in.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please type a number.");
            }
        }
    }
}