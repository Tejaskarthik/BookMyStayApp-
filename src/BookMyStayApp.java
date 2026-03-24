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
    private String roomId;
    public Reservation(String guestName, String roomType, String roomId) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.roomId = roomId;
    }
    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
    public String getRoomId() { return roomId; }
}

class BookingException extends Exception {
    public BookingException(String message) { super(message); }
}

class RoomInventory {
    private Map<String, Integer> inventory = new HashMap<>();
    public RoomInventory() {
        inventory.put("Single Room", 5);
        inventory.put("Double Room", 3);
        inventory.put("Suite Room", 2);
    }
    public boolean isAvailable(String roomType) { return inventory.getOrDefault(roomType,0)>0; }
    public void decrement(String roomType) throws BookingException {
        if(!inventory.containsKey(roomType)) throw new BookingException("Invalid room type: " + roomType);
        int current = inventory.get(roomType);
        if(current <= 0) throw new BookingException("No rooms available for: " + roomType);
        inventory.put(roomType, current-1);
    }
}

class BookingQueue {
    private Queue<Reservation> queue = new LinkedList<>();
    public void addRequest(Reservation r) { queue.add(r); }
    public Reservation pollRequest() { return queue.poll(); }
    public boolean hasRequests() { return !queue.isEmpty(); }
}

class BookingService {
    private RoomInventory inventory;
    private Map<String, Set<String>> allocatedRooms = new HashMap<>();
    private int roomIdCounter = 100;
    public BookingService(RoomInventory inventory) { this.inventory = inventory; }
    public List<Reservation> processBooking(BookingQueue queue) {
        List<Reservation> confirmed = new ArrayList<>();
        while(queue.hasRequests()) {
            Reservation r = queue.pollRequest();
            try {
                inventory.decrement(r.getRoomType());
                String roomId = generateRoomId(r.getRoomType());
                allocatedRooms.putIfAbsent(r.getRoomType(), new HashSet<>());
                allocatedRooms.get(r.getRoomType()).add(roomId);
                Reservation confirmedRes = new Reservation(r.getGuestName(), r.getRoomType(), roomId);
                confirmed.add(confirmedRes);
                System.out.println("Reservation Confirmed: " + r.getGuestName() + " -> " + r.getRoomType() + " [" + roomId + "]");
            } catch (BookingException e) {
                System.out.println("Booking Failed: " + e.getMessage());
            }
        }
        return confirmed;
    }
    private String generateRoomId(String type) { roomIdCounter++; return type.substring(0,2).toUpperCase()+roomIdCounter; }
}

public class BookMyStayApp {
    public static void main(String[] args) {
        RoomInventory inventory = new RoomInventory();
        BookingQueue queue = new BookingQueue();
        queue.addRequest(new Reservation("Alice","Single Room",""));
        queue.addRequest(new Reservation("Bob","Double Room",""));
        queue.addRequest(new Reservation("Charlie","Suite Room",""));
        queue.addRequest(new Reservation("David","Presidential Suite",""));

        BookingService bookingService = new BookingService(inventory);
        List<Reservation> confirmed = bookingService.processBooking(queue);
    }
}