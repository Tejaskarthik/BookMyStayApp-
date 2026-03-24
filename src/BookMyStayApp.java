import java.util.*;

abstract class Room {
    private String type;
    public Room(String type) { this.type = type; }
    public String getType() { return type; }
}

class SingleRoom extends Room { public SingleRoom() { super("Single Room"); } }
class DoubleRoom extends Room { public DoubleRoom() { super("Double Room"); } }
class SuiteRoom extends Room { public SuiteRoom() { super("Suite Room"); } }

class Reservation {
    private String guestName;
    private String roomType;
    private String roomId;
    public Reservation(String guestName, String roomType, String roomId) {
        this.guestName = guestName; this.roomType = roomType; this.roomId = roomId;
    }
    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
    public String getRoomId() { return roomId; }
}

class RoomInventory {
    private Map<String, Integer> inventory = new HashMap<>();
    public RoomInventory() { inventory.put("Single Room",5); inventory.put("Double Room",3); inventory.put("Suite Room",2); }
    public synchronized boolean isAvailable(String roomType) { return inventory.getOrDefault(roomType,0)>0; }
    public synchronized void decrement(String roomType) { inventory.put(roomType, inventory.get(roomType)-1); }
}

class BookingQueue {
    private Queue<Reservation> queue = new LinkedList<>();
    public synchronized void addRequest(Reservation r) { queue.add(r); }
    public synchronized Reservation pollRequest() { return queue.poll(); }
    public synchronized boolean hasRequests() { return !queue.isEmpty(); }
}

class BookingService {
    private RoomInventory inventory;
    private int roomIdCounter = 100;
    public BookingService(RoomInventory inventory) { this.inventory = inventory; }
    public synchronized Reservation confirmBooking(String guestName, String roomType) {
        if(!inventory.isAvailable(roomType)) return null;
        inventory.decrement(roomType);
        roomIdCounter++;
        String roomId = roomType.substring(0,2).toUpperCase()+roomIdCounter;
        return new Reservation(guestName, roomType, roomId);
    }
}

public class BookMyStayApp {
    public static void main(String[] args) throws InterruptedException {
        RoomInventory inventory = new RoomInventory();
        BookingQueue queue = new BookingQueue();
        queue.addRequest(new Reservation("Alice","Single Room",""));
        queue.addRequest(new Reservation("Bob","Double Room",""));
        queue.addRequest(new Reservation("Charlie","Suite Room",""));
        queue.addRequest(new Reservation("David","Single Room",""));

        BookingService bookingService = new BookingService(inventory);

        Runnable processor = () -> {
            Reservation res;
            while(true) {
                synchronized(queue) {
                    if(!queue.hasRequests()) break;
                    res = queue.pollRequest();
                }
                Reservation confirmed = bookingService.confirmBooking(res.getGuestName(), res.getRoomType());
                if(confirmed != null) {
                    System.out.println("Reservation Confirmed: " + confirmed.getGuestName() + " -> " + confirmed.getRoomType() + " [" + confirmed.getRoomId() + "]");
                } else {
                    System.out.println("Booking Failed: " + res.getGuestName() + " -> " + res.getRoomType() + " (No availability)");
                }
            }
        };

        Thread t1 = new Thread(processor);
        Thread t2 = new Thread(processor);

        t1.start(); t2.start();
        t1.join(); t2.join();
    }
}