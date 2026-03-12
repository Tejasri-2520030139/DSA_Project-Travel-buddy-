import java.util.Scanner;

/**
 * MODULE 2 — SINGLY LINKED LIST
 * ================================
 * Models a train route as a chain of Station nodes.
 * Each node = one stop on the route with arrival/departure times.
 *
 * Operations:
 *   • Add station at beginning / end / position
 *   • Remove station by name
 *   • Display full route (forward traversal)
 *   • Reverse route (for return journey)
 *   • Search station
 *   • Count stops & calculate total travel time
 *   • Manage multiple train routes
 */
public class LinkedListModule {

    // ── Node ─────────────────────────────────────────────────────
    static class Station {
        String name, code, arrival, departure, platform;
        int distanceKm;
        Station next;

        Station(String name, String code, String arrival,
                String departure, String platform, int distanceKm) {
            this.name = name; this.code = code;
            this.arrival = arrival; this.departure = departure;
            this.platform = platform; this.distanceKm = distanceKm;
            this.next = null;
        }
    }

    // ── Train Route (Linked List) ─────────────────────────────────
    static class TrainRoute {
        String trainName, trainNo, trainClass;
        int basePrice;
        Station head;
        int stopCount;

        TrainRoute(String trainName, String trainNo, String trainClass, int basePrice) {
            this.trainName = trainName; this.trainNo = trainNo;
            this.trainClass = trainClass; this.basePrice = basePrice;
            this.head = null; this.stopCount = 0;
        }

        // Insert at end
        void addEnd(Station s) {
            if (head == null) { head = s; } else {
                Station cur = head;
                while (cur.next != null) cur = cur.next;
                cur.next = s;
            }
            stopCount++;
        }

        // Insert at beginning
        void addFront(Station s) {
            s.next = head; head = s; stopCount++;
        }

        // Insert at position (1-indexed)
        void addAt(Station s, int pos) {
            if (pos <= 1) { addFront(s); return; }
            Station cur = head;
            for (int i = 1; i < pos - 1 && cur != null; i++) cur = cur.next;
            if (cur == null) { addEnd(s); return; }
            s.next = cur.next; cur.next = s; stopCount++;
        }

        // Remove by station name
        boolean remove(String stationName) {
            if (head == null) return false;
            if (head.name.equalsIgnoreCase(stationName)) {
                head = head.next; stopCount--; return true;
            }
            Station cur = head;
            while (cur.next != null) {
                if (cur.next.name.equalsIgnoreCase(stationName)) {
                    cur.next = cur.next.next; stopCount--; return true;
                }
                cur = cur.next;
            }
            return false;
        }

        // Search
        int search(String stationName) {
            Station cur = head; int idx = 1;
            while (cur != null) {
                if (cur.name.equalsIgnoreCase(stationName) || cur.code.equalsIgnoreCase(stationName))
                    return idx;
                cur = cur.next; idx++;
            }
            return -1;
        }

        // Reverse the list (return journey)
        void reverse() {
            Station prev = null, cur = head, next;
            while (cur != null) { next = cur.next; cur.next = prev; prev = cur; cur = next; }
            head = prev;
        }

        // Display
        void display() {
            System.out.println("\n  ╔══ 🚆 " + trainName + " (" + trainNo + ") — " + trainClass + " | ₹" + basePrice + " base ══╗");
            Station cur = head; int i = 1;
            while (cur != null) {
                String arrow = cur.next != null ? "  │  ↓  (" + cur.distanceKm + " km to next)" : "  ╚══ DESTINATION";
                System.out.printf("  │  [%d] %-22s %-5s  Arr:%-6s  Dep:%-6s  PF:%s%n",
                        i, cur.name, "("+cur.code+")", cur.arrival, cur.departure, cur.platform);
                System.out.println(arrow);
                cur = cur.next; i++;
            }
            System.out.println("  Total stops: " + stopCount);
        }
    }

    // ── State ─────────────────────────────────────────────────────
    static TrainRoute[] routes = new TrainRoute[10];
    static int routeCount = 0;
    static TrainRoute active = null;

    static {
        // Pre-load Rajdhani Express
        TrainRoute r1 = new TrainRoute("Rajdhani Express","12951","1A AC",1850);
        r1.addEnd(new Station("New Delhi","NDLS","--:--","16:55","16",0));
        r1.addEnd(new Station("Mathura Jn","MTJ","18:37","18:39","3",141));
        r1.addEnd(new Station("Kota Jn","KOTA","22:17","22:22","1",453));
        r1.addEnd(new Station("Ratlam Jn","RTM","01:13","01:18","1",724));
        r1.addEnd(new Station("Vadodara Jn","BRC","04:36","04:41","3",1000));
        r1.addEnd(new Station("Surat","ST","06:04","06:06","2",1163));
        r1.addEnd(new Station("Mumbai Central","BCT","08:35","--:--","1",1384));
        routes[routeCount++] = r1;

        // Pre-load Vande Bharat
        TrainRoute r2 = new TrainRoute("Vande Bharat Express","20901","Chair Car",750);
        r2.addEnd(new Station("Bengaluru","SBC","--:--","06:00","1",0));
        r2.addEnd(new Station("Krishnarajapuram","KJM","06:16","06:18","1",18));
        r2.addEnd(new Station("Mysuru Jn","MYS","07:40","--:--","1",139));
        routes[routeCount++] = r2;

        active = routes[0];
    }

    // ── Menu ─────────────────────────────────────────────────────
    public static void menu(Scanner sc) {
        while (true) {
            System.out.println("\n  ┌─ LINKED LIST — Train Routes ────────────┐");
            System.out.println("  │  Active: " + (active != null ? active.trainName : "None") + "         ".repeat(2) + "│");
            System.out.println("  ├─────────────────────────────────────────┤");
            System.out.println("  │  1. Show All Train Routes               │");
            System.out.println("  │  2. Select Active Route                 │");
            System.out.println("  │  3. Display Active Route                │");
            System.out.println("  │  4. Add Station (End)                   │");
            System.out.println("  │  5. Add Station (Front)                 │");
            System.out.println("  │  6. Add Station at Position             │");
            System.out.println("  │  7. Remove Station                      │");
            System.out.println("  │  8. Search Station                      │");
            System.out.println("  │  9. Reverse Route (Return Journey)      │");
            System.out.println("  │  10. Create New Train Route             │");
            System.out.println("  │  0.  Back to Main Menu                  │");
            System.out.println("  └─────────────────────────────────────────┘");
            int ch = Main.readInt("  Choice: ");
            sc.nextLine();
            switch (ch) {
                case 1  -> listAllRoutes();
                case 2  -> selectRoute(sc);
                case 3  -> { if (check()) active.display(); }
                case 4  -> addStation(sc, "end");
                case 5  -> addStation(sc, "front");
                case 6  -> addAtPos(sc);
                case 7  -> removeStation(sc);
                case 8  -> searchStation(sc);
                case 9  -> reverseRoute();
                case 10 -> createRoute(sc);
                case 0  -> { return; }
                default -> System.out.println("  ⚠ Invalid option.");
            }
        }
    }

    static boolean check() {
        if (active == null) { System.out.println("  ⚠ No active route selected."); return false; }
        return true;
    }

    static void listAllRoutes() {
        System.out.println("\n  Available Train Routes:");
        for (int i = 0; i < routeCount; i++)
            System.out.printf("  [%d] %s (%s) — %d stops%n",
                    i+1, routes[i].trainName, routes[i].trainNo, routes[i].stopCount);
    }

    static void selectRoute(Scanner sc) {
        listAllRoutes();
        int idx = Main.readInt("  Select route number: ") - 1;
        sc.nextLine();
        if (idx >= 0 && idx < routeCount) { active = routes[idx]; System.out.println("  ✅ Active: " + active.trainName); }
        else System.out.println("  ⚠ Invalid selection.");
    }

    static Station readStation(Scanner sc, int distKm) {
        System.out.print("  Station Name : "); String name = sc.nextLine();
        System.out.print("  Code         : "); String code = sc.nextLine().toUpperCase();
        System.out.print("  Arrival      : "); String arr  = sc.nextLine();
        System.out.print("  Departure    : "); String dep  = sc.nextLine();
        System.out.print("  Platform     : "); String pf   = sc.nextLine();
        return new Station(name, code, arr, dep, pf, distKm);
    }

    static void addStation(Scanner sc, String where) {
        if (!check()) return;
        System.out.print("  Distance from previous stop (km): ");
        int dist = Integer.parseInt(sc.nextLine().trim());
        Station s = readStation(sc, dist);
        if (where.equals("end")) active.addEnd(s);
        else active.addFront(s);
        System.out.println("  ✅ Station added. Total stops: " + active.stopCount);
    }

    static void addAtPos(Scanner sc) {
        if (!check()) return;
        System.out.print("  Position (1-" + active.stopCount + "): ");
        int pos = Integer.parseInt(sc.nextLine().trim());
        System.out.print("  Distance (km): ");
        int dist = Integer.parseInt(sc.nextLine().trim());
        Station s = readStation(sc, dist);
        active.addAt(s, pos);
        System.out.println("  ✅ Inserted at position " + pos + ". Stops: " + active.stopCount);
    }

    static void removeStation(Scanner sc) {
        if (!check()) return;
        System.out.print("  Station name to remove: ");
        String name = sc.nextLine();
        boolean ok = active.remove(name);
        System.out.println(ok ? "  ✅ Removed. Stops: " + active.stopCount : "  ⚠ Station not found.");
    }

    static void searchStation(Scanner sc) {
        if (!check()) return;
        System.out.print("  Station name or code: ");
        String key = sc.nextLine();
        System.out.println("\n  Traversing linked list...");
        int pos = active.search(key);
        if (pos != -1) System.out.println("  ✅ Found at stop #" + pos + " (node " + pos + " in chain)");
        else System.out.println("  ✗ Not found after traversing all " + active.stopCount + " nodes.");
    }

    static void reverseRoute() {
        if (!check()) return;
        active.reverse();
        System.out.println("  ✅ Route reversed (pointer directions flipped). Now showing return journey:");
        active.display();
    }

    static void createRoute(Scanner sc) {
        if (routeCount >= 10) { System.out.println("  ⚠ Max 10 routes."); return; }
        System.out.print("  Train Name  : "); String name  = sc.nextLine();
        System.out.print("  Train No.   : "); String no    = sc.nextLine();
        System.out.print("  Class       : "); String cls   = sc.nextLine();
        System.out.print("  Base Price  : "); int price    = Integer.parseInt(sc.nextLine().trim());
        TrainRoute r = new TrainRoute(name, no, cls, price);
        routes[routeCount++] = r;
        active = r;
        System.out.println("  ✅ New route created and set as active. Now add stations.");
    }
}
