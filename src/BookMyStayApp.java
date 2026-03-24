import java.io.*;
import java.util.*;

abstract class Room implements Serializable {
    private String type;
    public Room(String type) { this.type = type; }
    public String getType() { return type; }
}

class SingleRoom extends Room { public SingleRoom() { super("Single Room"); } }
class DoubleRoom extends Room { public DoubleRoom() { super("Double Room"); } }
class SuiteRoom extends Room { public SuiteRoom() { super("Suite Room"); } }

class Reservation implements Serializable {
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

class RoomInventory implements Serializable {
    private Map<String,Integer> inventory = new HashMap<>();
    public RoomInventory() { inventory.put("Single Room",5); inventory.put("Double Room",3); inventory.put("Suite Room",2); }
    public void decrement(String roomType) { inventory.put(roomType, inventory.get(roomType)-1); }
    public void increment(String roomType) { inventory.put(roomType, inventory.getOrDefault(roomType,0)+1); }
    public boolean isAvailable(String roomType) { return inventory.getOrDefault(roomType,0) > 0; }
    public Map<String,Integer> getInventory() { return inventory; }
}

class BookingHistory implements Serializable {
    private List<Reservation> history = new ArrayList<>();
    public void addReservation(Reservation r) { history.add(r); }
    public List<Reservation> getAllReservations() { return history; }
}

class PersistenceService {
    private static final String FILE_NAME = "booking_system_state.ser";
    public static void saveState(RoomInventory inventory, BookingHistory history) {
        try(ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(inventory);
            out.writeObject(history);
            System.out.println("System state saved successfully.");
        } catch(IOException e) { System.out.println("Failed to save state: " + e.getMessage()); }
    }
    public static Object[] restoreState() {
        try(ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            RoomInventory inventory = (RoomInventory) in.readObject();
            BookingHistory history = (BookingHistory) in.readObject();
            System.out.println("System state restored successfully.");
            return new Object[]{inventory, history};
        } catch(IOException | ClassNotFoundException e) {
            System.out.println("No previous state found or failed to restore: " + e.getMessage());
            return null;
        }
    }
}

public class BookMyStayApp {
    public static void main(String[] args) {
        Object[] restored = PersistenceService.restoreState();
        RoomInventory inventory;
        BookingHistory history;

        if(restored != null) {
            inventory = (RoomInventory) restored[0];
            history = (BookingHistory) restored[1];
        } else {
            inventory = new RoomInventory();
            history = new BookingHistory();
        }

        Reservation r1 = new Reservation("Alice","Single Room","S101");
        Reservation r2 = new Reservation("Bob","Double Room","D101");
        inventory.decrement(r1.getRoomType());
        inventory.decrement(r2.getRoomType());
        history.addReservation(r1);
        history.addReservation(r2);

        System.out.println("Current Reservations:");
        for(Reservation r : history.getAllReservations()) {
            System.out.println(r.getGuestName() + " -> " + r.getRoomType() + " [" + r.getRoomId() + "]");
        }

        PersistenceService.saveState(inventory, history);
    }
}