import java.util.Arrays;
import java.util.Scanner;

/**
 * MODULE 1 — ARRAYS
 * ==================
 * Manages a fixed-capacity flight schedule using raw arrays.
 *
 * Operations:
 *   • Add flight
 *   • Remove flight by ID
 *   • Linear search by route (from→to)
 *   • Binary search by price (after sort)
 *   • Sort flights by price (Bubble Sort)
 *   • Sort flights by departure time (Selection Sort)
 *   • Display all flights
 */
public class ArrayModule {

    // ── Flight record (stored in array) ─────────────────────────
    static class Flight {
        String id, from, to, operator, departure, status, travelClass;
        int price, seats;

        Flight(String id, String from, String to, String operator,
               String departure, int price, int seats,
               String travelClass, String status) {
            this.id = id; this.from = from; this.to = to;
            this.operator = operator; this.departure = departure;
            this.price = price; this.seats = seats;
            this.travelClass = travelClass; this.status = status;
        }

        @Override
        public String toString() {
            return String.format(
                "| %-6s | %-5s→%-5s | %-14s | %-6s | ₹%-7d | %-4d seats | %-12s | %-10s |",
                id, from, to, operator, departure, price, seats, travelClass, status);
        }
    }

    static final int CAPACITY = 20;
    static Flight[] flights = new Flight[CAPACITY];
    static int size = 0;

    // Pre-load sample data
    static {
        addFlight("FL001","DEL","BOM","NexusAir",    "06:00", 3200, 45, "Economy",      "On Time");
        addFlight("FL002","DEL","BOM","AeroFuture",  "08:30", 5800, 12, "Business",     "On Time");
        addFlight("FL003","BOM","MAA","SkyWave",     "10:15", 2800, 80, "Economy",      "Delayed");
        addFlight("FL004","DEL","HYD","ZenithFly",   "12:00", 4100, 30, "Economy Flex", "On Time");
        addFlight("FL005","BLR","CCU","PolarWings",  "14:45", 6200, 8,  "First Class",  "Boarding");
        addFlight("FL006","HYD","DEL","AtlasJet",    "16:30", 3500, 55, "Economy",      "On Time");
        addFlight("FL007","MAA","BLR","NexusAir",    "18:00", 1800, 95, "Economy",      "On Time");
        addFlight("FL008","DEL","TYO","AeroFuture",  "22:00",18500, 20, "Business",     "On Time");
    }

    static void addFlight(String id, String from, String to, String op,
                          String dep, int price, int seats, String cls, String status) {
        if (size < CAPACITY)
            flights[size++] = new Flight(id, from, to, op, dep, price, seats, cls, status);
    }

    // ── Menu ─────────────────────────────────────────────────────
    public static void menu(Scanner sc) {
        while (true) {
            System.out.println("\n  ┌─ ARRAYS — Flight Schedule ──────────────┐");
            System.out.println("  │  1. Display All Flights                  │");
            System.out.println("  │  2. Add Flight                           │");
            System.out.println("  │  3. Remove Flight by ID                  │");
            System.out.println("  │  4. Search by Route (Linear)             │");
            System.out.println("  │  5. Sort by Price (Bubble Sort)          │");
            System.out.println("  │  6. Sort by Departure (Selection Sort)   │");
            System.out.println("  │  7. Binary Search by Price (after sort)  │");
            System.out.println("  │  0. Back to Main Menu                    │");
            System.out.println("  └──────────────────────────────────────────┘");
            int ch = Main.readInt("  Choice: ");
            sc.nextLine();
            switch (ch) {
                case 1 -> displayAll();
                case 2 -> addNew(sc);
                case 3 -> remove(sc);
                case 4 -> searchByRoute(sc);
                case 5 -> sortByPrice();
                case 6 -> sortByDeparture();
                case 7 -> binarySearchByPrice(sc);
                case 0 -> { return; }
                default -> System.out.println("  ⚠ Invalid option.");
            }
        }
    }

    // ── Operations ───────────────────────────────────────────────

    static void displayAll() {
        if (size == 0) { System.out.println("  No flights available."); return; }
        printHeader();
        for (int i = 0; i < size; i++) System.out.println("  " + flights[i]);
        System.out.println("  Total: " + size + " flights | Array capacity: " + CAPACITY);
    }

    static void addNew(Scanner sc) {
        if (size == CAPACITY) { System.out.println("  ⚠ Array full! Cannot add more."); return; }
        System.out.print("  Flight ID   : "); String id   = sc.nextLine().toUpperCase();
        System.out.print("  From (code) : "); String from = sc.nextLine().toUpperCase();
        System.out.print("  To   (code) : "); String to   = sc.nextLine().toUpperCase();
        System.out.print("  Operator    : "); String op   = sc.nextLine();
        System.out.print("  Departure   : "); String dep  = sc.nextLine();
        System.out.print("  Price (₹)   : "); int price   = Integer.parseInt(sc.nextLine().trim());
        System.out.print("  Seats       : "); int seats   = Integer.parseInt(sc.nextLine().trim());
        System.out.print("  Class       : "); String cls  = sc.nextLine();
        addFlight(id, from, to, op, dep, price, seats, cls, "On Time");
        System.out.println("  ✅ Flight " + id + " added at index [" + (size-1) + "]");
    }

    static void remove(Scanner sc) {
        System.out.print("  Enter Flight ID to remove: ");
        String id = sc.nextLine().toUpperCase();
        for (int i = 0; i < size; i++) {
            if (flights[i].id.equals(id)) {
                System.out.println("  Removed: " + flights[i]);
                // Shift left
                for (int j = i; j < size - 1; j++) flights[j] = flights[j + 1];
                flights[--size] = null;
                System.out.println("  ✅ Array shifted. Size now: " + size);
                return;
            }
        }
        System.out.println("  ⚠ Flight " + id + " not found.");
    }

    static void searchByRoute(Scanner sc) {
        System.out.print("  From (code): "); String from = sc.nextLine().toUpperCase();
        System.out.print("  To   (code): "); String to   = sc.nextLine().toUpperCase();
        System.out.println("\n  LINEAR SEARCH — scanning all " + size + " records...");
        boolean found = false;
        for (int i = 0; i < size; i++) {
            System.out.println("    Checking index [" + i + "]: " + flights[i].id);
            if (flights[i].from.equals(from) && flights[i].to.equals(to)) {
                System.out.println("    ✅ MATCH → " + flights[i]);
                found = true;
            }
        }
        if (!found) System.out.println("  No flights found for " + from + " → " + to);
    }

    static void sortByPrice() {
        System.out.println("\n  BUBBLE SORT by Price — O(n²)");
        int passes = 0, swaps = 0;
        for (int i = 0; i < size - 1; i++) {
            passes++;
            for (int j = 0; j < size - i - 1; j++) {
                if (flights[j].price > flights[j+1].price) {
                    Flight tmp = flights[j]; flights[j] = flights[j+1]; flights[j+1] = tmp;
                    swaps++;
                }
            }
        }
        System.out.println("  Done. Passes: " + passes + " | Swaps: " + swaps);
        displayAll();
    }

    static void sortByDeparture() {
        System.out.println("\n  SELECTION SORT by Departure Time — O(n²)");
        for (int i = 0; i < size - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < size; j++)
                if (flights[j].departure.compareTo(flights[minIdx].departure) < 0)
                    minIdx = j;
            if (minIdx != i) {
                Flight tmp = flights[i]; flights[i] = flights[minIdx]; flights[minIdx] = tmp;
            }
            System.out.println("  Pass " + (i+1) + " — Min: " + flights[i].departure + " placed at [" + i + "]");
        }
        System.out.println("  ✅ Sorted by departure time.");
        displayAll();
    }

    static void binarySearchByPrice(Scanner sc) {
        System.out.println("  Note: Array must be sorted by price first (option 5).");
        System.out.print("  Target price (₹): "); int target = Integer.parseInt(sc.nextLine().trim());
        int lo = 0, hi = size - 1;
        System.out.println("\n  BINARY SEARCH — O(log n)");
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            System.out.printf("    lo=%d hi=%d mid=%d → price=₹%d%n", lo, hi, mid, flights[mid].price);
            if (flights[mid].price == target) {
                System.out.println("  ✅ Found at index [" + mid + "]: " + flights[mid]);
                return;
            } else if (flights[mid].price < target) lo = mid + 1;
            else hi = mid - 1;
        }
        System.out.println("  ✗ No flight at exactly ₹" + target + ". Try sorting first.");
    }

    static void printHeader() {
        System.out.println("\n  " + "─".repeat(95));
        System.out.printf("  | %-6s | %-11s | %-14s | %-6s | %-8s | %-10s | %-12s | %-10s |%n",
                "ID","ROUTE","OPERATOR","DEP","PRICE","SEATS","CLASS","STATUS");
        System.out.println("  " + "─".repeat(95));
    }
}
