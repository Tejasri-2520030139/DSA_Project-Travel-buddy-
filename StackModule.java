import java.util.Scanner;

/**
 * MODULE 3 — STACK
 * ===================
 * Uses a custom Stack (array-based) to manage booking history.
 * Supports UNDO (cancel last booking) and full history view.
 *
 * Stack = LIFO — the most recent booking is cancelled first.
 *
 * Operations:
 *   • Make booking (PUSH)
 *   • Cancel last booking (POP / Undo)
 *   • Peek at latest booking (PEEK)
 *   • View full booking history
 *   • Check if bookings exist (isEmpty)
 *   • Price freeze stack (nested stack demo)
 */
public class StackModule {

    // ── Booking Record ────────────────────────────────────────────
    static class Booking {
        String bookingId, passengerName, email, transport;
        String from, to, operator, travelClass, date;
        int passengers, totalPrice;

        Booking(String bookingId, String passengerName, String email,
                String transport, String from, String to,
                String operator, String travelClass, String date,
                int passengers, int totalPrice) {
            this.bookingId = bookingId; this.passengerName = passengerName;
            this.email = email; this.transport = transport;
            this.from = from; this.to = to; this.operator = operator;
            this.travelClass = travelClass; this.date = date;
            this.passengers = passengers; this.totalPrice = totalPrice;
        }

        @Override
        public String toString() {
            return String.format(
                "[%s] %s %s→%s | %s | %s | %d pax | ₹%,d | %s | %s",
                bookingId, transport, from, to, operator,
                travelClass, passengers, totalPrice, date, passengerName);
        }
    }

    // ── Custom Stack (Array-based) ────────────────────────────────
    static class BookingStack {
        private Booking[] data;
        private int top;
        private final int capacity;

        BookingStack(int capacity) {
            this.capacity = capacity;
            this.data = new Booking[capacity];
            this.top = -1;
        }

        boolean push(Booking b) {
            if (isFull()) return false;
            data[++top] = b;
            return true;
        }

        Booking pop() {
            if (isEmpty()) return null;
            Booking b = data[top];
            data[top--] = null;
            return b;
        }

        Booking peek() {
            if (isEmpty()) return null;
            return data[top];
        }

        boolean isEmpty() { return top == -1; }
        boolean isFull()  { return top == capacity - 1; }
        int size()        { return top + 1; }

        void displayAll() {
            if (isEmpty()) { System.out.println("  Stack is empty."); return; }
            System.out.println("\n  Booking Stack (TOP → BOTTOM):");
            System.out.println("  " + "─".repeat(80));
            for (int i = top; i >= 0; i--) {
                String marker = (i == top) ? " ← TOP" : "";
                System.out.println("  [" + i + "] " + data[i] + marker);
            }
            System.out.println("  " + "─".repeat(80));
            System.out.println("  Stack size: " + size() + " | Capacity: " + capacity);
        }
    }

    // ── Price Freeze Stack ─────────────────────────────────────────
    static class FreezeStack {
        static class FreezeRecord {
            String id, from, to, operator;
            int price, freezeFee;
            String expiresIn, tier;

            FreezeRecord(String id, String from, String to, String operator,
                         int price, int fee, String expires, String tier) {
                this.id = id; this.from = from; this.to = to;
                this.operator = operator; this.price = price;
                this.freezeFee = fee; this.expiresIn = expires; this.tier = tier;
            }

            @Override
            public String toString() {
                return String.format("[%s] %s→%s | %s | ₹%,d locked | Fee:₹%d | %s | Expires:%s",
                        id, from, to, operator, price, freezeFee, tier, expiresIn);
            }
        }

        private FreezeRecord[] data = new FreezeRecord[20];
        private int top = -1;

        void push(FreezeRecord f) { if (top < 19) data[++top] = f; }
        FreezeRecord pop() { return top >= 0 ? data[top--] : null; }
        FreezeRecord peek() { return top >= 0 ? data[top] : null; }
        boolean isEmpty() { return top == -1; }
        int size() { return top + 1; }

        void display() {
            if (isEmpty()) { System.out.println("  No active price freezes."); return; }
            System.out.println("\n  🔒 Price Freeze Stack:");
            for (int i = top; i >= 0; i--)
                System.out.println("  " + data[i] + (i == top ? " ← LATEST" : ""));
        }
    }

    // ── State ─────────────────────────────────────────────────────
    static BookingStack history = new BookingStack(50);
    static FreezeStack  freezes = new FreezeStack();
    static int          nextId  = 1001;

    static {
        // Pre-load sample bookings
        history.push(new Booking("NX1001","Amit Sharma","amit@email.com",
            "✈ Flight","DEL","BOM","NexusAir","Economy","2026-03-15",2,6400));
        history.push(new Booking("NX1002","Priya Verma","priya@email.com",
            "🚆 Train","DEL","BOM","Rajdhani Express","2A AC","2026-03-18",1,1850));
        history.push(new Booking("NX1003","Rahul Kumar","rahul@email.com",
            "✈ Flight","BOM","MAA","SkyWave","Economy","2026-03-20",3,8400));

        freezes.push(new FreezeStack.FreezeRecord("FZ001","DEL","TYO","AeroFuture",18500,199,"23:45:00","Basic"));
        freezes.push(new FreezeStack.FreezeRecord("FZ002","BLR","DXB","AtlasJet",12000,399,"47:12:00","Plus"));
    }

    // ── Menu ─────────────────────────────────────────────────────
    public static void menu(Scanner sc) {
        while (true) {
            System.out.println("\n  ┌─ STACK — Booking History (LIFO) ────────┐");
            System.out.println("  │  Bookings in stack: " + history.size() + "                   │");
            System.out.println("  ├─────────────────────────────────────────┤");
            System.out.println("  │  1. Make New Booking (PUSH)             │");
            System.out.println("  │  2. Cancel Last Booking (POP/Undo)      │");
            System.out.println("  │  3. View Latest Booking (PEEK)          │");
            System.out.println("  │  4. View Full Booking History           │");
            System.out.println("  │  5. Check Stack Status                  │");
            System.out.println("  │  6. Price Freeze — Add (PUSH)           │");
            System.out.println("  │  7. Price Freeze — Remove (POP)         │");
            System.out.println("  │  8. View All Price Freezes              │");
            System.out.println("  │  0. Back to Main Menu                   │");
            System.out.println("  └─────────────────────────────────────────┘");
            int ch = Main.readInt("  Choice: ");
            sc.nextLine();
            switch (ch) {
                case 1 -> makeBooking(sc);
                case 2 -> cancelLast();
                case 3 -> peekLatest();
                case 4 -> history.displayAll();
                case 5 -> stackStatus();
                case 6 -> addFreeze(sc);
                case 7 -> removeFreeze();
                case 8 -> freezes.display();
                case 0 -> { return; }
                default -> System.out.println("  ⚠ Invalid option.");
            }
        }
    }

    static void makeBooking(Scanner sc) {
        System.out.println("\n  Transport: 1.Flight  2.Train  3.Bus  4.Ship");
        int t = Main.readInt("  Choice: "); sc.nextLine();
        String[] types = {"✈ Flight","🚆 Train","🚌 Bus","🚢 Ship"};
        String type = (t >= 1 && t <= 4) ? types[t-1] : "✈ Flight";

        System.out.print("  Passenger Name : "); String name  = sc.nextLine();
        System.out.print("  Email          : "); String email = sc.nextLine();
        System.out.print("  From           : "); String from  = sc.nextLine().toUpperCase();
        System.out.print("  To             : "); String to    = sc.nextLine().toUpperCase();
        System.out.print("  Operator       : "); String op    = sc.nextLine();
        System.out.print("  Class          : "); String cls   = sc.nextLine();
        System.out.print("  Travel Date    : "); String date  = sc.nextLine();
        System.out.print("  Passengers     : "); int pax      = Integer.parseInt(sc.nextLine().trim());
        System.out.print("  Price/Person ₹ : "); int price    = Integer.parseInt(sc.nextLine().trim());

        String id = "NX" + (nextId++);
        Booking b = new Booking(id, name, email, type, from, to, op, cls, date, pax, price * pax);

        if (history.push(b)) {
            System.out.println("\n  ✅ Booking PUSHED onto stack!");
            System.out.println("  📋 " + b);
            System.out.println("  Stack depth: " + history.size());
        } else {
            System.out.println("  ⚠ Stack overflow! Maximum bookings reached.");
        }
    }

    static void cancelLast() {
        System.out.println("\n  STACK POP — cancelling most recent booking...");
        Booking b = history.pop();
        if (b != null) {
            System.out.println("  ✅ Cancelled (POPPED): " + b);
            System.out.println("  Stack depth now: " + history.size());
        } else {
            System.out.println("  ⚠ Stack underflow! No bookings to cancel.");
        }
    }

    static void peekLatest() {
        System.out.println("\n  STACK PEEK — viewing top without removing...");
        Booking b = history.peek();
        if (b != null) System.out.println("  📋 Latest: " + b);
        else System.out.println("  ⚠ Stack is empty.");
    }

    static void stackStatus() {
        System.out.println("\n  Stack Status:");
        System.out.println("  isEmpty  : " + history.isEmpty());
        System.out.println("  isFull   : " + history.isFull());
        System.out.println("  Size     : " + history.size());
        System.out.println("  Capacity : 50");
        System.out.println("  Top      : " + (history.peek() != null ? history.peek().bookingId : "null"));
    }

    static void addFreeze(Scanner sc) {
        System.out.print("  Route From   : "); String from = sc.nextLine().toUpperCase();
        System.out.print("  Route To     : "); String to   = sc.nextLine().toUpperCase();
        System.out.print("  Operator     : "); String op   = sc.nextLine();
        System.out.print("  Price (₹)    : "); int price   = Integer.parseInt(sc.nextLine().trim());
        System.out.println("  Tier: 1.Basic(₹199/24hr)  2.Plus(₹399/24hr)  3.Elite(₹599/48hr)");
        int t = Main.readInt("  Tier: "); sc.nextLine();
        int[] fees = {199,399,599}; String[] tiers = {"Basic","Plus","Elite"};
        String[] hrs = {"24:00:00","24:00:00","48:00:00"};
        int fee = fees[Math.max(0,Math.min(2,t-1))];
        String tier = tiers[Math.max(0,Math.min(2,t-1))];
        String exp = hrs[Math.max(0,Math.min(2,t-1))];
        String id = "FZ" + String.format("%03d", freezes.size()+1);
        freezes.push(new FreezeStack.FreezeRecord(id, from, to, op, price, fee, exp, tier));
        System.out.println("  🔒 Price freeze PUSHED. ID: " + id);
    }

    static void removeFreeze() {
        FreezeStack.FreezeRecord f = freezes.pop();
        if (f != null) System.out.println("  ✅ Freeze released (POPPED): " + f);
        else System.out.println("  ⚠ No price freezes active.");
    }
}
