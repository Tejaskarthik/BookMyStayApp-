import java.util.*;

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

class SingleRoom extends Room { public SingleRoom() { super("Single Room", 1, 1000); } }
class DoubleRoom extends Room { public DoubleRoom() { super("Double Room", 2, 1800); } }
class SuiteRoom extends Room { public SuiteRoom() { super("Suite Room", 3, 3000); } }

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

class RoomInventory {
    private Map<String, Integer> inventory;

    public RoomInventory() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 5);
        inventory.put("Double Room", 3);
        inventory.put("Suite Room", 2);
    }

    public boolean isAvailable(String roomType) {
        return inventory.getOrDefault(roomType, 0) > 0;
    }

    public void decrement(String roomType) {
        inventory.put(roomType, inventory.get(roomType) - 1);
    }

    public void displayInventory() {
        System.out.println("===== Room Inventory =====");
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }
}

class BookingQueue {
    private Queue<Reservation> queue;

    public BookingQueue() { queue = new LinkedList<>(); }
    public void addRequest(Reservation reservation) { queue.add(reservation); }
    public Reservation pollRequest() { return queue.poll(); }
    public boolean hasRequests() { return !queue.isEmpty(); }
}

class BookingService {
    private RoomInventory inventory;
    private Map<String, Set<String>> allocatedRooms;
    private int roomIdCounter;

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
        this.allocatedRooms = new HashMap<>();
        roomIdCounter = 100;
    }

    public void processBooking(BookingQueue queue) {
        while (queue.hasRequests()) {
            Reservation res = queue.pollRequest();
            String type = res.getRoomType();

            if (inventory.isAvailable(type)) {
                String roomId = generateRoomId(type);

                allocatedRooms.putIfAbsent(type, new HashSet<>());
                allocatedRooms.get(type).add(roomId);

                inventory.decrement(type);

                System.out.println("Reservation Confirmed: " + res.getGuestName() +
                        " -> " + type + " [" + roomId + "]");
            } else {
                System.out.println("No availability for " + res.getGuestName() +
                        " -> " + type);
            }
        }
    }

    private String generateRoomId(String type) {
        roomIdCounter++;
        return type.substring(0, 2).toUpperCase() + roomIdCounter;
    }
}

public class BookMyStayApp {
    public static void main(String[] args) {
        RoomInventory inventory = new RoomInventory();

        BookingQueue queue = new BookingQueue();
        queue.addRequest(new Reservation("Alice", "Single Room"));
        queue.addRequest(new Reservation("Bob", "Double Room"));
        queue.addRequest(new Reservation("Charlie", "Suite Room"));
        queue.addRequest(new Reservation("David", "Single Room"));

        BookingService bookingService = new BookingService(inventory);
        bookingService.processBooking(queue);

        System.out.println();
        inventory.displayInventory();
    }
}