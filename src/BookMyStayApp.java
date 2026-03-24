import java.util.LinkedList;
import java.util.Queue;

abstract class Room {
    private String type;
    private int beds;
    private double price;

    public Room(String type, int beds, double price) {
        this.type = type;
        this.beds = beds;
        this.price = price;
    }

    public String getType() { return type; }
    public int getBeds() { return beds; }
    public double getPrice() { return price; }
}

class SingleRoom extends Room {
    public SingleRoom() { super("Single Room", 1, 1000); }
}

class DoubleRoom extends Room {
    public DoubleRoom() { super("Double Room", 2, 1800); }
}

class SuiteRoom extends Room {
    public SuiteRoom() { super("Suite Room", 3, 3000); }
}

class Reservation {
    private String guestName;
    private String roomType;

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
}

class BookingQueue {
    private Queue<Reservation> queue;

    public BookingQueue() {
        queue = new LinkedList<>();
    }

    public void addRequest(Reservation reservation) {
        queue.add(reservation);
    }

    public void displayQueue() {
        System.out.println("===== Booking Requests Queue =====");
        for (Reservation r : queue) {
            System.out.println("Guest: " + r.getGuestName() + ", Room: " + r.getRoomType());
        }
    }
}

public class BookMyStayApp {
    public static void main(String[] args) {
        BookingQueue bookingQueue = new BookingQueue();

        bookingQueue.addRequest(new Reservation("Alice", "Single Room"));
        bookingQueue.addRequest(new Reservation("Bob", "Double Room"));
        bookingQueue.addRequest(new Reservation("Charlie", "Suite Room"));

        bookingQueue.displayQueue();
    }
}