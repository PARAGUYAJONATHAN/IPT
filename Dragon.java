import java.util.Random;
import java.util.Scanner;

public class Dragon {
    static Random rand = new Random();

    // Reads a number from the player. Returns -1 if the input is not a valid number
    static int readNumber(Scanner sc) {
        if (!sc.hasNextLine()) System.exit(0);
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            
            return -1;
        }
    }

    // Shows the HP and mana of both dragons
    static void printStatus(int turn, String[] names, int[] hp, int maxHp,
                            int[] mana, int maxMana) {
        System.out.println("\n------------- TURN " + turn + " -------------");
        for (int i = 0; i < 2; i++) {
            System.out.println(names[i] + " : HP " + Math.max(0, hp[i]) + "/" + maxHp
                    + " | Mana " + mana[i] + "/" + maxMana);
        }
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {

            // Game numbers, can be changed to balance the game
            final int MAX_HP = 150;
            final int MAX_MANA = 100;
            final int START_MANA = 50;

            // Each dragon has its own HP and mana
            String[] names = new String[2];
            int[] hp = {MAX_HP, MAX_HP};
            int[] mana = {START_MANA, START_MANA};
            int turn = 1;

            // Attacks and the mana cost of each one
            String[] attackNames = {"Fire Breath", "Tail Swipe", "Roar", "Heal"};
            int[] attackCosts = {20, 15, 10, 25};

            System.out.println("=========================================");
            System.out.println("           DRAGON vs DRAGON");
            System.out.println("=========================================");

            // Names of the two dragons
            for (int i = 0; i < 2; i++) {
                System.out.print("Name of Dragon " + (i + 1) + ": ");
                if (!scanner.hasNextLine()) System.exit(0);
                String input = scanner.nextLine().trim();
                names[i] = input.isEmpty() ? "Dragon " + (i + 1) : input;
            }

            // The game keeps going until one dragon loses
            while (hp[0] > 0 && hp[1] > 0) {
                // Players take turns: one is the attacker, the other is the defender
                int attacker = (turn - 1) % 2;
                int defender = 1 - attacker;

                printStatus(turn, names, hp, MAX_HP, mana, MAX_MANA);

                // ----- The attacker chooses an attack -----
                System.out.println("\n>> " + names[attacker] + ", it's your turn to attack!");
                System.out.println(" 1. Fire Breath - 35 dmg (20 mana)");
                System.out.println(" 2. Tail Swipe  - 25 dmg (15 mana)");
                System.out.println(" 3. Roar        - 15 dmg (10 mana)");
                System.out.println(" 4. Heal        - +30 HP (25 mana)");

                int attack;
                while (true) {
                    System.out.print(names[attacker] + ", choose an attack (1-4): ");
                    attack = readNumber(scanner) - 1; // 0 = Fire Breath, 1 = Tail Swipe, 2 = Roar, 3 = Heal
                    if (attack < 0 || attack > 3) {
                        System.out.println("Only 1 to 4, please!");
                    } else if (mana[attacker] < attackCosts[attack]) {
                        System.out.println("Not enough mana for " + attackNames[attack] + "!");
                    } else {
                        break;
                    }
                }
                mana[attacker] -= attackCosts[attack];
                System.out.println();

                if (attack == 3) {
                    // Heal: no defense needed because it is not an attack
                    hp[attacker] = Math.min(MAX_HP, hp[attacker] + 30);
                    System.out.println(names[attacker] + " healed 30 HP.");
                } else {
                    // ----- The attack is shown, so the defender chooses a defense -----
                    System.out.println(">> " + names[attacker] + " uses " + attackNames[attack] + "!");
                    System.out.println("\n" + names[defender] + ", how will you defend?");
                    System.out.println(" 1. Shield  - blocks 70% dmg            (15 mana)");
                    System.out.println(" 2. Dodge   - 50% chance to avoid attack (10 mana)");
                    System.out.println(" 3. Take it - no defense                (free)");

                    int defense;
                    while (true) {
                        System.out.print(names[defender] + ", choose a defense (1-3): ");
                        defense = readNumber(scanner);
                        if (defense < 1 || defense > 3) {
                            System.out.println("Only 1 to 3, please!");
                        } else if (defense == 1 && mana[defender] < 15) {
                            System.out.println("Not enough mana for Shield!");
                        } else if (defense == 2 && mana[defender] < 10) {
                            System.out.println("Not enough mana for Dodge!");
                        } else {
                            break;
                        }
                    }

                    boolean shielded = (defense == 1);
                    boolean dodging = (defense == 2);
                    if (shielded) mana[defender] -= 15;
                    if (dodging) mana[defender] -= 10;
                    System.out.println();

                    // ----- Calculate the damage -----
                    int damage;

                    switch (attack) {
                        case 0 -> {
                            damage = 35;
                            System.out.println(names[attacker] + " breathed fire at " + names[defender] + "!");
                        }
                        case 1 -> {
                            damage = 25;
                            System.out.println(names[attacker] + " swung its tail at " + names[defender] + "!");
                        }
                        default -> {
                            damage = 15;
                            System.out.println(names[attacker] + " roared at " + names[defender] + "!");
                        }
                    }

                    // Defense: Shield and Dodge work against every attack
                    if (shielded) {
                        damage = (int) (damage * 0.3); // 70% of the damage is blocked
                        System.out.println("The shield blocked most of the damage!");
                    } else if (dodging) {
                        if (rand.nextBoolean()) { // 50% chance to avoid the attack
                            damage = 0;
                            System.out.println("Dodged! No damage.");
                        } else {
                            System.out.println("The dodge failed!");
                        }
                    }

                    if (damage > 0) {
                        hp[defender] -= damage;
                        System.out.println(names[defender] + " took " + damage + " damage!");
                    }
                }

                // If a dragon is defeated, the game ends right away
                if (hp[defender] <= 0) break;

                // Both dragons regain 15 mana every turn
                for (int i = 0; i < 2; i++) {
                    mana[i] = Math.min(MAX_MANA, mana[i] + 15);
                }
                turn++;
            }

            // ----- Game result -----
            int winner = (hp[0] > 0) ? 0 : 1;
            System.out.println("\n=========================================");
            System.out.println("  " + names[winner] + " WINS! (" + turn + " turns)");
            System.out.println("=========================================");
        }
    }
}