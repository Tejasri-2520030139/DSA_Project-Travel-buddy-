import java.util.Scanner;

/**
 * MODULE 6 — HASH MAP (with Chaining)
 * =======================================
 * Fast O(1) fare lookup for Bus & Ship routes using a custom HashMap.
 * Collision handling: Separate Chaining (linked list per bucket).
 *
 * Key   = "FROM-TO" (e.g., "DEL-BOM")
 * Value = FareEntry (operator, price, duration, etc.)
 *
 * Operations:
 *   • Insert fare entry (PUT)
 *   • Lookup fare (GET)
 *   • Delete fare (REMOVE)
 *   • Display all entries + bucket structure
 *   • Collision demo & load factor
 *   • Search by operator name
 */
public class HashModule {

    // ── Fare Entry ────────────────────────────────────────────────
    static class FareEntry {
        String key, from, to, operator, operatorCode;
        String duration, transportType, travelClass, bayBerth;
        int price, seats;

        FareEntry(String from, String to, String operator, String operatorCode,
                  String transportType, int price, String duration,
                  String travelClass, String bayBerth, int seats) {
            this.key = from + "-" + to;
            this.from = from; this.to = to;
            this.operator = operator; this.operatorCode = operatorCode;
            this.transportType = transportType; this.price = price;
            this.duration = duration; this.travelClass = travelClass;
            this.bayBerth = bayBerth; this.seats = seats;
        }

        @Override
        public String toString() {
            return String.format("%-10s | %-5s→%-5s | %-18s | %-5s | ₹%,6d | %s | %-14s | %-6s | %d seats",
                    transportType, from, to, operator, operatorCode,
                    price, duration, travelClass, bayBerth, seats);
        }
    }

    // ── Hash Map (Separate Chaining) ─────────────────────────────
    static class TravelHashMap {
        private static final int BUCKET_COUNT = 16;
        private Node[] buckets;
        private int size;

        static class Node {
            String key;
            FareEntry value;
            Node next;
            Node(String key, FareEntry value) {
                this.key = key; this.value = value; this.next = null;
            }
        }

        TravelHashMap() {
            buckets = new Node[BUCKET_COUNT];
            size = 0;
        }

        // Hash function
        int hash(String key) {
            int h = 0;
            for (char c : key.toCharArray()) h = (h * 31 + c) % BUCKET_COUNT;
            return Math.abs(h);
        }

        // PUT
        void put(FareEntry entry) {
            int idx = hash(entry.key);
            Node cur = buckets[idx];
            while (cur != null) {
                if (cur.key.equals(entry.key)) {
                    // Update if same key exists
                    System.out.println("  ♻ Key " + entry.key + " exists — updating value.");
                    cur.value = entry; return;
                }
                cur = cur.next;
            }
            // Insert at front of chain
            Node newNode = new Node(entry.key, entry);
            newNode.next = buckets[idx];
            buckets[idx] = newNode;
            size++;
            int chainLen = chainLength(idx);
            System.out.println("  → Bucket[" + idx + "] | Chain length: " + chainLen
                    + (chainLen > 1 ? " (COLLISION handled by chaining)" : ""));
        }

        // GET
        FareEntry get(String key) {
            int idx = hash(key);
            Node cur = buckets[idx];
            int steps = 0;
            while (cur != null) {
                steps++;
                if (cur.key.equals(key)) {
                    System.out.println("  Found in Bucket[" + idx + "] after " + steps + " step(s).");
                    return cur.value;
                }
                cur = cur.next;
            }
            return null;
        }

        // REMOVE
        boolean remove(String key) {
            int idx = hash(key);
            Node cur = buckets[idx], prev = null;
            while (cur != null) {
                if (cur.key.equals(key)) {
                    if (prev == null) buckets[idx] = cur.next;
                    else prev.next = cur.next;
                    size--; return true;
                }
                prev = cur; cur = cur.next;
            }
            return false;
        }

        // Display all buckets
        void displayAll() {
            System.out.println("\n  Hash Table (Separate Chaining) — " + BUCKET_COUNT + " buckets:");
            System.out.println("  " + "─".repeat(90));
            for (int i = 0; i < BUCKET_COUNT; i++) {
                System.out.printf("  [B%02d] ", i);
                if (buckets[i] == null) {
                    System.out.println("(empty)");
                } else {
                    Node cur = buckets[i];
                    while (cur != null) {
                        System.out.print(cur.value);
                        if (cur.next != null) System.out.print("\n         → (chained) ");
                        cur = cur.next;
                    }
                    System.out.println();
                }
            }
            System.out.println("  " + "─".repeat(90));
            System.out.printf("  Size: %d | Buckets: %d | Load Factor: %.2f%n",
                    size, BUCKET_COUNT, (double) size / BUCKET_COUNT);
        }

        int chainLength(int idx) {
            int len = 0;
            Node cur = buckets[idx];
            while (cur != null) { len++; cur = cur.next; }
            return len;
        }

        void searchByOperator(String opName) {
            System.out.println("\n  Scanning all buckets for operator: " + opName);
            boolean found = false;
            for (int i = 0; i < BUCKET_COUNT; i++) {
                Node cur = buckets[i];
                while (cur != null) {
                    if (cur.value.operator.toLowerCase().contains(opName.toLowerCase())) {
                        System.out.println("  ✅ [B" + i + "] " + cur.value);
                        found = true;
                    }
                    cur = cur.next;
                }
            }
            if (!found) System.out.println("  ✗ Operator not found.");
        }

        void showCollisions() {
            System.out.println("\n  Collision Report:");
            for (int i = 0; i < BUCKET_COUNT; i++) {
                int len = chainLength(i);
                if (len > 1) {
                    System.out.print("  Bucket[" + i + "] has " + len + " entries (collision): ");
                    Node cur = buckets[i];
                    while (cur != null) { System.out.print(cur.key + " "); cur = cur.next; }
                    System.out.println();
                }
            }
        }

        int size() { return size; }
    }

    // ── State ─────────────────────────────────────────────────────
    static TravelHashMap busMap  = new TravelHashMap();
    static TravelHashMap shipMap = new TravelHashMap();

    static {
        System.out.println(); // suppress startup output
        // Buses
        busMap.put(new FareEntry("DEL","AGR","VolvoGlide","BUS-101","🚌 Bus",650,"3h 30m","AC Sleeper","Bay 4",42));
        busMap.put(new FareEntry("DEL","JAI","RedExpress","BUS-202","🚌 Bus",480,"5h 00m","Non-AC","Bay 7",55));
        busMap.put(new FareEntry("BOM","PNQ","NightRider","BUS-303","🚌 Bus",350,"3h 45m","Volvo AC","Bay 2",40));
        busMap.put(new FareEntry("BLR","GOA","CityLink Ultra","BUS-404","🚌 Bus",1200,"9h 30m","Luxury AC","Bay 1",36));
        busMap.put(new FareEntry("HYD","BOM","EcoBus","BUS-505","🚌 Bus",900,"14h 00m","Semi-Sleeper","Bay 9",50));
        busMap.put(new FareEntry("DEL","LKO","SilkRoute","BUS-606","🚌 Bus",720,"8h 15m","AC Seater","Bay 3",45));
        busMap.put(new FareEntry("MAA","BLR","NexBus Pro","BUS-707","🚌 Bus",550,"5h 30m","Volvo AC","Bay 5",40));
        busMap.put(new FareEntry("CCU","PAT","RoyalCruiser","BUS-808","🚌 Bus",420,"4h 00m","Non-AC","Bay 6",50));

        // Ships
        shipMap.put(new FareEntry("MUM","GOA","Neptune Cruises","VS-101","🚢 Ship",2800,"14h 00m","Economy Cabin","Berth A1",180));
        shipMap.put(new FareEntry("KOC","LKD","BlueWave Ferry","VS-202","🚢 Ship",1200,"10h 30m","Deck","Berth B3",400));
        shipMap.put(new FareEntry("MUM","DIU","OceanLink","VS-303","🚢 Ship",3500,"18h 00m","Business Cabin","Berth C2",80));
        shipMap.put(new FareEntry("CHE","POR","SeaRider Exp","VS-404","🚢 Ship",4200,"22h 00m","Suite","Berth D5",30));
        shipMap.put(new FareEntry("MUM","GOA","AquaJet","VS-505","🚢 Ship",3200,"13h 00m","Business Cabin","Berth A4",60));
        shipMap.put(new FareEntry("KOC","MAL","CoastalCross","VS-606","🚢 Ship",800,"5h 00m","Deck","Berth E1",300));
        shipMap.put(new FareEntry("GOA","MUM","AzureVoyage","VS-707","🚢 Ship",28000,"72h 00m","Luxury Suite","Berth F2",10));
    }

    // ── Menu ─────────────────────────────────────────────────────
    public static void menu(Scanner sc) {
        while (true) {
            System.out.println("\n  ┌─ HASH MAP — Bus & Ship Fare Lookup ─────┐");
            System.out.println("  │  Bus routes: " + busMap.size() + " | Ship routes: " + shipMap.size() + "       │");
            System.out.println("  ├─────────────────────────────────────────┤");
            System.out.println("  │  BUS ROUTES (Hash Map)                  │");
            System.out.println("  │  1. Lookup Bus Fare (GET)               │");
            System.out.println("  │  2. Add Bus Route (PUT)                 │");
            System.out.println("  │  3. Remove Bus Route (DELETE)           │");
            System.out.println("  │  4. Display All Bus Routes              │");
            System.out.println("  ├─────────────────────────────────────────┤");
            System.out.println("  │  SHIP ROUTES (Hash Map)                 │");
            System.out.println("  │  5. Lookup Ship Fare (GET)              │");
            System.out.println("  │  6. Add Ship Route (PUT)                │");
            System.out.println("  │  7. Display All Ship Routes             │");
            System.out.println("  ├─────────────────────────────────────────┤");
            System.out.println("  │  8. Search by Operator Name             │");
            System.out.println("  │  9. Show Hash Collisions & Load Factor  │");
            System.out.println("  │  0. Back to Main Menu                   │");
            System.out.println("  └─────────────────────────────────────────┘");
            int ch = Main.readInt("  Choice: ");
            sc.nextLine();
            switch (ch) {
                case 1 -> lookup(sc, busMap,  "Bus");
                case 2 -> addRoute(sc, busMap,  "🚌 Bus");
                case 3 -> deleteRoute(sc, busMap);
                case 4 -> busMap.displayAll();
                case 5 -> lookup(sc, shipMap, "Ship");
                case 6 -> addRoute(sc, shipMap, "🚢 Ship");
                case 7 -> shipMap.displayAll();
                case 8 -> searchByOp(sc);
                case 9 -> showCollisions();
                case 0 -> { return; }
                default -> System.out.println("  ⚠ Invalid option.");
            }
        }
    }

    static void lookup(Scanner sc, TravelHashMap map, String label) {
        System.out.print("  From (code): "); String from = sc.nextLine().toUpperCase();
        System.out.print("  To   (code): "); String to   = sc.nextLine().toUpperCase();
        String key = from + "-" + to;
        System.out.println("\n  HASH GET — key: \"" + key + "\"");
        System.out.println("  Hash index  : " + map.hash(key) + " (key % " + 16 + ")");
        FareEntry f = map.get(key);
        if (f != null) System.out.println("  ✅ " + f);
        else System.out.println("  ✗ Route " + key + " not in " + label + " map.");
    }

    static void addRoute(Scanner sc, TravelHashMap map, String type) {
        System.out.print("  From        : "); String from = sc.nextLine().toUpperCase();
        System.out.print("  To          : "); String to   = sc.nextLine().toUpperCase();
        System.out.print("  Operator    : "); String op   = sc.nextLine();
        System.out.print("  Code        : "); String code = sc.nextLine().toUpperCase();
        System.out.print("  Price (₹)   : "); int price   = Integer.parseInt(sc.nextLine().trim());
        System.out.print("  Duration    : "); String dur  = sc.nextLine();
        System.out.print("  Class       : "); String cls  = sc.nextLine();
        System.out.print("  Bay/Berth   : "); String bay  = sc.nextLine();
        System.out.print("  Seats       : "); int seats   = Integer.parseInt(sc.nextLine().trim());
        String key = from + "-" + to;
        System.out.println("\n  HASH PUT — key: \"" + key + "\" → bucket[" + map.hash(key) + "]");
        map.put(new FareEntry(from, to, op, code, type, price, dur, cls, bay, seats));
        System.out.println("  ✅ Route added. Total entries: " + map.size());
    }

    static void deleteRoute(Scanner sc, TravelHashMap map) {
        System.out.print("  From: "); String from = sc.nextLine().toUpperCase();
        System.out.print("  To  : "); String to   = sc.nextLine().toUpperCase();
        String key = from + "-" + to;
        boolean ok = map.remove(key);
        System.out.println(ok ? "  ✅ Deleted key: " + key : "  ⚠ Key not found: " + key);
    }

    static void searchByOp(Scanner sc) {
        System.out.print("  Operator name (partial): ");
        String op = sc.nextLine();
        System.out.println("  Searching Bus Map:");
        busMap.searchByOperator(op);
        System.out.println("  Searching Ship Map:");
        shipMap.searchByOperator(op);
    }

    static void showCollisions() {
        System.out.println("  ── Bus Map ──");
        busMap.showCollisions();
        System.out.printf("  Load factor: %.2f%n", (double) busMap.size() / 16);
        System.out.println("  ── Ship Map ──");
        shipMap.showCollisions();
        System.out.printf("  Load factor: %.2f%n", (double) shipMap.size() / 16);
    }
}
