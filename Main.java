import java.util.Scanner;

/**
 * NEXUS TRAVEL — DSA-Driven Travel Booking System
 * ================================================
 * Main menu that routes to each DSA module:
 *   1. Arrays       — Flight schedule management
 *   2. Linked List  — Train route management
 *   3. Stack        — Booking history (undo)
 *   4. Queue        — Passenger waiting list
 *   5. Heap         — Priority seat allocation
 *   6. Hash Map     — Bus & Ship fare lookup
 */
public class Main {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║       NEXUS TRAVEL — Booking System      ║");
        System.out.println("║         DSA-Powered Java Edition          ║");
        System.out.println("╚══════════════════════════════════════════╝");

        while (true) {
            printMainMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> ArrayModule.menu(sc);
                case 2 -> LinkedListModule.menu(sc);
                case 3 -> StackModule.menu(sc);
                case 4 -> QueueModule.menu(sc);
                case 5 -> HeapModule.menu(sc);
                case 6 -> HashModule.menu(sc);
                case 0 -> {
                    System.out.println("\n✈  Thank you for flying with NEXUS TRAVEL. Goodbye!\n");
                    return;
                }
                default -> System.out.println("⚠  Invalid option. Try again.");
            }
        }
    }

    static void printMainMenu() {
        System.out.println("\n══════════════════════════════════════════");
        System.out.println("  MAIN MENU");
        System.out.println("══════════════════════════════════════════");
        System.out.println("  1. ✈  Arrays      — Flight Schedule");
        System.out.println("  2. 🚆 Linked List  — Train Routes");
        System.out.println("  3. 🧾 Stack        — Booking History");
        System.out.println("  4. 🪑 Queue        — Waiting List");
        System.out.println("  5. ⭐ Heap         — Priority Seats");
        System.out.println("  6. 🔍 Hash Map     — Fare Lookup");
        System.out.println("  0.    Exit");
        System.out.println("══════════════════════════════════════════");
    }

    static int readInt(String prompt) {
        System.out.print(prompt);
        while (!sc.hasNextInt()) { sc.next(); System.out.print(prompt); }
        return sc.nextInt();
    }
}
