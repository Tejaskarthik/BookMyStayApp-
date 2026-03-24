import java.util.*;

abstract class Room {
    private String type;
    private int beds;
    private double price;
    public Room(String type, int beds, double price) { this.type = type; this.beds = beds; this.price = price; }
    public String getType() { return type; }
}

class SingleRoom extends Room { public SingleRoom() { super("Single Room", 1, 1000); } }
class DoubleRoom extends Room { public DoubleRoom() { super("Double Room", 2, 1800); } }
class SuiteRoom extends Room { public SuiteRoom() { super("Suite Room", 3, 3000); } }

class Reservation {
    private String guestName;
    private String roomType;
    private String roomId;
    public Reservation(String guestName, String roomType, String roomId) { this.guestName = guestName; this.roomType = roomType; this.roomId = roomId; }
    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
    public String getRoomId() { return roomId; }
}

class RoomInventory {
    private Map<String, Integer> inventory = new HashMap<>();
    public RoomInventory() { inventory.put("Single Room",5); inventory.put("Double Room",3); inventory.put("Suite Room",2); }
    public void increment(String roomType) { inventory.put(roomType, inventory.getOrDefault(roomType,0)+1); }
    public boolean isAvailable(String roomType) { return inventory.getOrDefault(roomType,0) > 0; }
}

class BookingService {
    private RoomInventory inventory;
    private Map<String, Set<String>> allocatedRooms = new HashMap<>();
    private int roomIdCounter = 100;
    public BookingService(RoomInventory inventory) { this.inventory = inventory; }
    public Reservation confirmBooking(String guest, String type) {
        if(!inventory.isAvailable(type)) return null;
        roomIdCounter++;
        String roomId = type.substring(0,2).toUpperCase()+roomIdCounter;
        allocatedRooms.putIfAbsent(type,new HashSet<>());
        allocatedRooms.get(type).add(roomId);
        inventory.increment(type); // increment temporarily removed in cancellation flow
        return new Reservation(guest,type,roomId);
    }
    public void releaseRoom(Reservation res) { allocatedRooms.get(res.getRoomType()).remove(res.getRoomId()); inventory.increment(res.getRoomType()); }
}

class BookingHistory {
    private List<Reservation> history = new ArrayList<>();
    public void addReservation(Reservation r) { history.add(r); }
    public void removeReservation(Reservation r) { history.remove(r); }
    public List<Reservation> getAllReservations() { return Collections.unmodifiableList(history); }
    public Reservation findReservationById(String roomId) {
        for(Reservation r : history) if(r.getRoomId().equals(roomId)) return r;
        return null;
    }
}

class CancellationService {
    private Stack<String> rollbackStack = new Stack<>();
    private BookingHistory history;
    private BookingService bookingService;
    public CancellationService(BookingHistory history, BookingService bookingService) {
        this.history = history;
        this.bookingService = bookingService;
    }
    public void cancelReservation(String roomId) {
        Reservation res = history.findReservationById(roomId);
        if(res == null) { System.out.println("Cancellation Failed: Reservation not found or already cancelled"); return; }
        rollbackStack.push(res.getRoomId());
        bookingService.releaseRoom(res);
        history.removeReservation(res);
        System.out.println("Cancellation Successful: " + res.getGuestName() + " [" + res.getRoomId() + "]");
    }
}

public class BookMyStayApp {
    public static void main(String[] args) {
        RoomInventory inventory = new RoomInventory();
        BookingService bookingService = new BookingService(inventory);
        BookingHistory history = new BookingHistory();

        Reservation r1 = bookingService.confirmBooking("Alice","Single Room");
        Reservation r2 = bookingService.confirmBooking("Bob","Double Room");
        Reservation r3 = bookingService.confirmBooking("Charlie","Suite Room");

        history.addReservation(r1);
        history.addReservation(r2);
        history.addReservation(r3);

        CancellationService cancellationService = new CancellationService(history, bookingService);
        cancellationService.cancelReservation(r2.getRoomId());
        cancellationService.cancelReservation("NONEXISTENT");
    }
}