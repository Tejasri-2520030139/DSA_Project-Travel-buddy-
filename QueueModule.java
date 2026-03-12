import java.util.Scanner;

/**
 * MODULE 4 — QUEUE
 * ==================
 * Manages a passenger waiting list using two queue implementations:
 *   1. Simple Linear Queue (array-based) — basic waiting list
 *   2. Circular Queue — ticket counter service simulation
 *
 * When a flight/train has 0 seats, passengers join the waitlist.
 * When a seat opens (cancellation), the first waiting passenger
 * is automatically dequeued and offered the seat.
 *
 * Operations:
 *   • Enqueue (join waiting list)
 *   • Dequeue (serve next passenger)
 *   • Peek front & rear
 *   • Display full queue
 *   • Circular queue demo
 *   • Simulate cancellation → auto-assign
 */
public class QueueModule {

    // ── Passenger Record ──────────────────────────────────────────
    static class Passenger {
        String name, phone, email, from, to, transport, preferredClass;
        int requestedSeats;
        long waitingSince;

        Passenger(String name, String phone, String email,
                  String from, String to, String transport,
                  String preferredClass, int seats) {
            this.name = name; this.phone = phone; this.email = email;
            this.from = from; this.to = to; this.transport = transport;
            this.preferredClass = preferredClass; this.requestedSeats = seats;
            this.waitingSince = System.currentTimeMillis();
        }

        @Override
        public String toString() {
            long waited = (System.currentTimeMillis() - waitingSince) / 1000;
            return String.format("%-16s | %-5s→%-5s | %-10s | %-12s | %d seat(s) | %ds in queue",
                    name, from, to, transport, preferredClass, requestedSeats, waited);
        }
    }

    // ── Linear Queue (Array) ──────────────────────────────────────
    static class WaitingQueue {
        private Passenger[] data;
        private int front, rear, size, capacity;

        WaitingQueue(int cap) {
            this.capacity = cap;
            data = new Passenger[cap];
            front = 0; rear = -1; size = 0;
        }

        boolean enqueue(Passenger p) {
            if (isFull()) return false;
            data[++rear] = p; size++;
            return true;
        }

        Passenger dequeue() {
            if (isEmpty()) return null;
            Passenger p = data[front];
            data[front] = null;
            front++; size--;
            // Reset when empty
            if (size == 0) { front = 0; rear = -1; }
            return p;
        }

        Passenger peekFront() { return isEmpty() ? null : data[front]; }
        Passenger peekRear()  { return isEmpty() ? null : data[rear];  }
        boolean isEmpty() { return size == 0; }
        boolean isFull()  { return rear == capacity - 1; }
        int size()        { return size; }

        void display() {
            if (isEmpty()) { System.out.println("  Queue is empty."); return; }
            System.out.println("\n  Waiting List Queue (FRONT → REAR):");
            System.out.println("  " + "─".repeat(85));
            System.out.printf("  %-3s | %-16s | %-11s | %-10s | %-12s | %-8s | %-10s%n",
                    "#","NAME","ROUTE","TRANSPORT","CLASS","SEATS","WAITING");
            System.out.println("  " + "─".repeat(85));
            int pos = 1;
            for (int i = front; i <= rear; i++) {
                if (data[i] != null) {
                    String marker = (i == front) ? " ←FRONT" : (i == rear) ? " ←REAR" : "";
                    System.out.println("  [" + pos++ + "] " + data[i] + marker);
                }
            }
            System.out.println("  " + "─".repeat(85));
            System.out.println("  Queue size: " + size + " | Front idx: " + front + " | Rear idx: " + rear);
        }
    }

    // ── Circular Queue ────────────────────────────────────────────
    static class CircularQueue {
        private Passenger[] data;
        private int front, rear, size, capacity;

        CircularQueue(int cap) {
            this.capacity = cap;
            data = new Passenger[cap];
            front = 0; rear = -1; size = 0;
        }

        boolean enqueue(Passenger p) {
            if (isFull()) return false;
            rear = (rear + 1) % capacity;
            data[rear] = p; size++;
            return true;
        }

        Passenger dequeue() {
            if (isEmpty()) return null;
            Passenger p = data[front];
            data[front] = null;
            front = (front + 1) % capacity;
            size--;
            return p;
        }

        boolean isEmpty() { return size == 0; }
        boolean isFull()  { return size == capacity; }
        int size()        { return size; }

        void display() {
            if (isEmpty()) { System.out.println("  Circular queue is empty."); return; }
            System.out.println("\n  🔄 Circular Queue (capacity=" + capacity + "):");
            System.out.println("  Slots: [front=" + front + "] → [rear=" + rear + "]");
            for (int i = 0; i < capacity; i++) {
                String slot = data[i] != null ? data[i].name : "---";
                String tag = (i == front && i == rear) ? "←F&R" : (i == front) ? "←FRONT" : (i == rear) ? "←REAR" : "";
                System.out.printf("  [%d] %-16s %s%n", i, slot, tag);
            }
        }
    }

    // ── State ─────────────────────────────────────────────────────
    static WaitingQueue waitlist = new WaitingQueue(30);
    static CircularQueue counter = new CircularQueue(6); // ticket counter

    static {
        waitlist.enqueue(new Passenger("Ananya Singh","9876543210","an@m.com","DEL","BOM","Flight","Economy",1));
        waitlist.enqueue(new Passenger("Vikram Patel","9123456780","vp@m.com","BOM","MAA","Train","2A AC",2));
        waitlist.enqueue(new Passenger("Shreya Joshi","9012345678","sj@m.com","DEL","HYD","Bus","AC Sleeper",1));
        waitlist.enqueue(new Passenger("Karan Mehra","8901234567","km@m.com","BLR","DEL","Flight","Economy",3));

        counter.enqueue(new Passenger("Counter-A","111","ca@t.com","DEL","BOM","Flight","Economy",1));
        counter.enqueue(new Passenger("Counter-B","222","cb@t.com","MAA","BLR","Train","Chair",1));
        counter.enqueue(new Passenger("Counter-C","333","cc@t.com","HYD","CCU","Ship","Deck",2));
    }

    // ── Menu ─────────────────────────────────────────────────────
    public static void menu(Scanner sc) {
        while (true) {
            System.out.println("\n  ┌─ QUEUE — Passenger Waiting List ────────┐");
            System.out.println("  │  Waiting: " + waitlist.size() + " passengers              │");
            System.out.println("  ├─────────────────────────────────────────┤");
            System.out.println("  │  1. Join Waiting List (ENQUEUE)         │");
            System.out.println("  │  2. Serve Next Passenger (DEQUEUE)      │");
            System.out.println("  │  3. View Next in Line (PEEK FRONT)      │");
            System.out.println("  │  4. View Last in Queue (PEEK REAR)      │");
            System.out.println("  │  5. Display Full Waiting List           │");
            System.out.println("  │  6. Simulate Seat Opening (Auto-Assign) │");
            System.out.println("  │  7. Circular Queue — Counter Demo       │");
            System.out.println("  │  8. Queue Status                        │");
            System.out.println("  │  0. Back to Main Menu                   │");
            System.out.println("  └─────────────────────────────────────────┘");
            int ch = Main.readInt("  Choice: ");
            sc.nextLine();
            switch (ch) {
                case 1 -> joinWaitlist(sc);
                case 2 -> serveNext();
                case 3 -> peekFront();
                case 4 -> peekRear();
                case 5 -> waitlist.display();
                case 6 -> simulateSeatOpening();
                case 7 -> circularDemo(sc);
                case 8 -> queueStatus();
                case 0 -> { return; }
                default -> System.out.println("  ⚠ Invalid option.");
            }
        }
    }

    static void joinWaitlist(Scanner sc) {
        System.out.print("  Name            : "); String name  = sc.nextLine();
        System.out.print("  Phone           : "); String phone = sc.nextLine();
        System.out.print("  Email           : "); String email = sc.nextLine();
        System.out.print("  From            : "); String from  = sc.nextLine().toUpperCase();
        System.out.print("  To              : "); String to    = sc.nextLine().toUpperCase();
        System.out.println("  Transport: 1.Flight 2.Train 3.Bus 4.Ship");
        int t = Main.readInt("  : "); sc.nextLine();
        String[] types = {"Flight","Train","Bus","Ship"};
        String transport = (t>=1&&t<=4) ? types[t-1] : "Flight";
        System.out.print("  Preferred Class : "); String cls  = sc.nextLine();
        System.out.print("  Seats needed    : "); int seats   = Integer.parseInt(sc.nextLine().trim());

        Passenger p = new Passenger(name, phone, email, from, to, transport, cls, seats);
        if (waitlist.enqueue(p)) {
            System.out.println("  ✅ " + name + " ENQUEUED. Position in queue: #" + waitlist.size());
        } else {
            System.out.println("  ⚠ Waitlist full! Cannot add more passengers.");
        }
    }

    static void serveNext() {
        System.out.println("\n  DEQUEUE — serving next passenger...");
        Passenger p = waitlist.dequeue();
        if (p != null) {
            System.out.println("  ✅ Now serving: " + p.name);
            System.out.println("     Route : " + p.from + " → " + p.to);
            System.out.println("     Mode  : " + p.transport + " | Class: " + p.preferredClass);
            System.out.println("     Seats : " + p.requestedSeats);
            System.out.println("  Remaining in queue: " + waitlist.size());
        } else {
            System.out.println("  ⚠ Queue underflow — waiting list is empty.");
        }
    }

    static void peekFront() {
        Passenger p = waitlist.peekFront();
        System.out.println(p != null ? "\n  PEEK FRONT: " + p : "\n  Queue is empty.");
    }

    static void peekRear() {
        Passenger p = waitlist.peekRear();
        System.out.println(p != null ? "\n  PEEK REAR: " + p : "\n  Queue is empty.");
    }

    static void simulateSeatOpening() {
        System.out.println("\n  🎫 Seat opened due to cancellation!");
        Passenger p = waitlist.dequeue();
        if (p != null) {
            System.out.println("  ✅ Auto-assigned to: " + p.name);
            System.out.println("     Route: " + p.from + " → " + p.to + " | " + p.transport);
            System.out.println("     SMS sent to: " + p.phone);
            System.out.println("     Email sent to: " + p.email);
            System.out.println("  Remaining waitlist: " + waitlist.size() + " passengers.");
        } else {
            System.out.println("  No passengers waiting. Seat will be listed publicly.");
        }
    }

    static void circularDemo(Scanner sc) {
        System.out.println("\n  🔄 CIRCULAR QUEUE — Ticket Counter Simulation");
        counter.display();
        System.out.println("\n  1.Add to counter  2.Serve from counter  0.Back");
        int ch = Main.readInt("  Choice: "); sc.nextLine();
        if (ch == 1) {
            System.out.print("  Passenger name: "); String n = sc.nextLine();
            System.out.print("  From: "); String f = sc.nextLine().toUpperCase();
            System.out.print("  To  : "); String t2 = sc.nextLine().toUpperCase();
            boolean ok = counter.enqueue(new Passenger(n,"000","x@x.com",f,t2,"Flight","Economy",1));
            System.out.println(ok ? "  ✅ Added to circular queue. rear wraps around." : "  ⚠ Counter full.");
        } else if (ch == 2) {
            Passenger p = counter.dequeue();
            System.out.println(p != null ? "  ✅ Served: " + p.name + " | front advanced." : "  ⚠ Empty.");
        }
        counter.display();
    }

    static void queueStatus() {
        System.out.println("\n  Queue Status:");
        System.out.println("  isEmpty : " + waitlist.isEmpty());
        System.out.println("  isFull  : " + waitlist.isFull());
        System.out.println("  Size    : " + waitlist.size());
        System.out.println("  Front   : " + (waitlist.peekFront() != null ? waitlist.peekFront().name : "null"));
        System.out.println("  Rear    : " + (waitlist.peekRear()  != null ? waitlist.peekRear().name  : "null"));
    }
}
