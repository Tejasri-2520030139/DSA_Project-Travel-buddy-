import java.util.Scanner;

/**
 * MODULE 5 — HEAP (Min-Heap & Max-Heap)
 * =======================================
 * Priority-based seat allocation for NEXUS TRAVEL.
 *
 * Min-Heap → cheapest seat offered first (budget travellers)
 * Max-Heap → most expensive/premium seat offered first (VIP/upgrade)
 *
 * Priority queue scenarios:
 *   • Economy seats: Min-heap on price → cheapest first
 *   • VIP Lounge:    Max-heap on loyalty points → highest priority first
 *   • Heap Sort on available seats
 *
 * Operations:
 *   • Insert seat / passenger
 *   • Extract min (cheapest) / max (VIP)
 *   • Peek without removing
 *   • Heap sort seats by price
 *   • Display heap as tree
 */
public class HeapModule {

    // ── Seat Record ───────────────────────────────────────────────
    static class Seat {
        String seatId, flight, seatClass, from, to;
        int price, loyaltyPoints;

        Seat(String seatId, String flight, String seatClass,
             String from, String to, int price, int loyaltyPoints) {
            this.seatId = seatId; this.flight = flight;
            this.seatClass = seatClass; this.from = from;
            this.to = to; this.price = price; this.loyaltyPoints = loyaltyPoints;
        }

        @Override
        public String toString() {
            return String.format("%-6s | %-8s | %-5s→%-5s | %-14s | ₹%,6d | 🌟%d pts",
                    seatId, flight, from, to, seatClass, price, loyaltyPoints);
        }
    }

    // ── Min-Heap (price) ──────────────────────────────────────────
    static class MinHeap {
        private Seat[] data;
        private int size, capacity;

        MinHeap(int cap) { this.capacity = cap; data = new Seat[cap]; size = 0; }

        void insert(Seat s) {
            if (size == capacity) { System.out.println("  ⚠ Heap full!"); return; }
            data[size] = s;
            heapifyUp(size);
            size++;
        }

        Seat extractMin() {
            if (size == 0) return null;
            Seat min = data[0];
            data[0] = data[--size];
            data[size] = null;
            heapifyDown(0);
            return min;
        }

        Seat peekMin() { return size > 0 ? data[0] : null; }

        void heapifyUp(int i) {
            while (i > 0) {
                int parent = (i - 1) / 2;
                if (data[i].price < data[parent].price) {
                    swap(i, parent); i = parent;
                } else break;
            }
        }

        void heapifyDown(int i) {
            while (true) {
                int left = 2*i+1, right = 2*i+2, smallest = i;
                if (left  < size && data[left].price  < data[smallest].price) smallest = left;
                if (right < size && data[right].price < data[smallest].price) smallest = right;
                if (smallest != i) { swap(i, smallest); i = smallest; }
                else break;
            }
        }

        void swap(int a, int b) { Seat t = data[a]; data[a] = data[b]; data[b] = t; }

        void display() {
            if (size == 0) { System.out.println("  Min-Heap is empty."); return; }
            System.out.println("\n  🔽 MIN-HEAP (cheapest seat at root):");
            System.out.println("  Root (cheapest) → " + data[0]);
            System.out.println("\n  Array representation:");
            for (int i = 0; i < size; i++) {
                int parent = (i > 0) ? (i-1)/2 : -1;
                System.out.printf("  [%2d] %-6s ₹%,6d  parent=[%d]%n",
                        i, data[i].seatId, data[i].price, parent);
            }
            printTree();
        }

        void printTree() {
            System.out.println("\n  Heap Tree (level-order):");
            int level = 0, count = 0, levelSize = 1;
            System.out.print("  ");
            for (int i = 0; i < size; i++) {
                System.out.printf("₹%d ", data[i].price);
                count++;
                if (count == levelSize && i < size - 1) {
                    System.out.println();
                    System.out.print("  ");
                    count = 0; levelSize *= 2;
                }
            }
            System.out.println();
        }

        int size() { return size; }
        boolean isEmpty() { return size == 0; }

        // Heap sort (destructive — sorts a copy)
        void heapSort() {
            Seat[] copy = java.util.Arrays.copyOf(data, size);
            int n = size;
            System.out.println("\n  HEAP SORT (ascending by price):");
            for (int i = 0; i < n; i++) {
                Seat s = extractMin();
                System.out.println("  Step " + (i+1) + ": extracted min ₹" + s.price + " → " + s);
            }
            // Restore
            for (Seat s : copy) if (s != null) insert(s);
            System.out.println("  Heap restored.");
        }
    }

    // ── Max-Heap (loyalty points for VIP) ────────────────────────
    static class MaxHeap {
        private Seat[] data;
        private int size, capacity;

        MaxHeap(int cap) { this.capacity = cap; data = new Seat[cap]; size = 0; }

        void insert(Seat s) {
            if (size == capacity) { System.out.println("  ⚠ Heap full!"); return; }
            data[size] = s; heapifyUp(size); size++;
        }

        Seat extractMax() {
            if (size == 0) return null;
            Seat max = data[0];
            data[0] = data[--size]; data[size] = null;
            heapifyDown(0); return max;
        }

        Seat peekMax() { return size > 0 ? data[0] : null; }

        void heapifyUp(int i) {
            while (i > 0) {
                int p = (i-1)/2;
                if (data[i].loyaltyPoints > data[p].loyaltyPoints) { swap(i,p); i=p; }
                else break;
            }
        }

        void heapifyDown(int i) {
            while (true) {
                int l=2*i+1, r=2*i+2, largest=i;
                if (l<size && data[l].loyaltyPoints > data[largest].loyaltyPoints) largest=l;
                if (r<size && data[r].loyaltyPoints > data[largest].loyaltyPoints) largest=r;
                if (largest!=i) { swap(i,largest); i=largest; } else break;
            }
        }

        void swap(int a, int b) { Seat t=data[a]; data[a]=data[b]; data[b]=t; }

        void display() {
            if (size == 0) { System.out.println("  Max-Heap is empty."); return; }
            System.out.println("\n  🔼 MAX-HEAP — VIP Priority (highest loyalty points at root):");
            System.out.println("  Root (highest priority) → " + data[0]);
            for (int i = 0; i < size; i++)
                System.out.printf("  [%2d] %-6s 🌟%4d pts  ₹%,d%n",
                        i, data[i].seatId, data[i].loyaltyPoints, data[i].price);
        }

        int size() { return size; }
        boolean isEmpty() { return size == 0; }
    }

    // ── State ─────────────────────────────────────────────────────
    static MinHeap economyHeap = new MinHeap(30);
    static MaxHeap vipHeap     = new MaxHeap(20);

    static {
        economyHeap.insert(new Seat("E-01","FL001","Economy","DEL","BOM",3200,100));
        economyHeap.insert(new Seat("E-02","FL003","Economy","BOM","MAA",2800,80));
        economyHeap.insert(new Seat("E-03","FL007","Economy","MAA","BLR",1800,60));
        economyHeap.insert(new Seat("E-04","FL004","Economy Flex","DEL","HYD",4100,120));
        economyHeap.insert(new Seat("E-05","FL006","Economy","HYD","DEL",3500,95));
        economyHeap.insert(new Seat("E-06","FL002","Business","DEL","BOM",5800,200));
        economyHeap.insert(new Seat("E-07","FL008","Business","DEL","TYO",18500,500));

        vipHeap.insert(new Seat("V-01","FL005","First Class","BLR","CCU",6200,9500));
        vipHeap.insert(new Seat("V-02","FL008","Business","DEL","TYO",18500,8200));
        vipHeap.insert(new Seat("V-03","FL002","Business","DEL","BOM",5800,7100));
        vipHeap.insert(new Seat("V-04","FL004","Economy Flex","DEL","HYD",4100,3500));
    }

    // ── Menu ─────────────────────────────────────────────────────
    public static void menu(Scanner sc) {
        while (true) {
            System.out.println("\n  ┌─ HEAP — Priority Seat Allocation ───────┐");
            System.out.println("  │  Economy seats: " + economyHeap.size() + " | VIP seats: " + vipHeap.size() + "        │");
            System.out.println("  ├─────────────────────────────────────────┤");
            System.out.println("  │  MIN-HEAP (Cheapest First)              │");
            System.out.println("  │  1. Insert Economy Seat                 │");
            System.out.println("  │  2. Extract Cheapest Seat               │");
            System.out.println("  │  3. Peek Cheapest Seat                  │");
            System.out.println("  │  4. Display Economy Heap                │");
            System.out.println("  │  5. Heap Sort (by price)                │");
            System.out.println("  ├─────────────────────────────────────────┤");
            System.out.println("  │  MAX-HEAP (VIP Priority)                │");
            System.out.println("  │  6. Insert VIP Seat                     │");
            System.out.println("  │  7. Serve Highest-Priority Passenger    │");
            System.out.println("  │  8. Display VIP Heap                    │");
            System.out.println("  │  0. Back to Main Menu                   │");
            System.out.println("  └─────────────────────────────────────────┘");
            int ch = Main.readInt("  Choice: ");
            sc.nextLine();
            switch (ch) {
                case 1 -> insertEconomy(sc);
                case 2 -> extractCheapest();
                case 3 -> peekCheapest();
                case 4 -> economyHeap.display();
                case 5 -> economyHeap.heapSort();
                case 6 -> insertVip(sc);
                case 7 -> serveVip();
                case 8 -> vipHeap.display();
                case 0 -> { return; }
                default -> System.out.println("  ⚠ Invalid option.");
            }
        }
    }

    static void insertEconomy(Scanner sc) {
        System.out.print("  Seat ID    : "); String sid = sc.nextLine();
        System.out.print("  Flight No  : "); String fn  = sc.nextLine().toUpperCase();
        System.out.print("  From       : "); String fr  = sc.nextLine().toUpperCase();
        System.out.print("  To         : "); String to  = sc.nextLine().toUpperCase();
        System.out.print("  Class      : "); String cls = sc.nextLine();
        System.out.print("  Price (₹)  : "); int price  = Integer.parseInt(sc.nextLine().trim());
        System.out.print("  Loyalty pts: "); int pts    = Integer.parseInt(sc.nextLine().trim());
        economyHeap.insert(new Seat(sid, fn, cls, fr, to, price, pts));
        System.out.println("  ✅ Inserted into Min-Heap. Heapify-up complete.");
        System.out.println("  New cheapest seat: ₹" + (economyHeap.peekMin() != null ? economyHeap.peekMin().price : "N/A"));
    }

    static void extractCheapest() {
        System.out.println("\n  EXTRACT-MIN — removing cheapest seat from heap...");
        Seat s = economyHeap.extractMin();
        if (s != null) {
            System.out.println("  ✅ Cheapest seat allocated: " + s);
            System.out.println("  Heapify-down complete. New cheapest: ₹"
                    + (economyHeap.peekMin() != null ? economyHeap.peekMin().price : "N/A"));
        } else System.out.println("  ⚠ No seats available.");
    }

    static void peekCheapest() {
        Seat s = economyHeap.peekMin();
        System.out.println(s != null ? "\n  PEEK-MIN: " + s : "\n  Heap is empty.");
    }

    static void insertVip(Scanner sc) {
        System.out.print("  Seat ID      : "); String sid = sc.nextLine();
        System.out.print("  Flight No    : "); String fn  = sc.nextLine().toUpperCase();
        System.out.print("  From         : "); String fr  = sc.nextLine().toUpperCase();
        System.out.print("  To           : "); String to  = sc.nextLine().toUpperCase();
        System.out.print("  Class        : "); String cls = sc.nextLine();
        System.out.print("  Price (₹)    : "); int price  = Integer.parseInt(sc.nextLine().trim());
        System.out.print("  Loyalty pts  : "); int pts    = Integer.parseInt(sc.nextLine().trim());
        vipHeap.insert(new Seat(sid, fn, cls, fr, to, price, pts));
        System.out.println("  ✅ Inserted into Max-Heap.");
    }

    static void serveVip() {
        System.out.println("\n  EXTRACT-MAX — serving highest priority VIP...");
        Seat s = vipHeap.extractMax();
        if (s != null) System.out.println("  🌟 VIP Served: " + s);
        else System.out.println("  ⚠ No VIP passengers.");
    }
}
