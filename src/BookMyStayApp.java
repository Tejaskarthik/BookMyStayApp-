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

class RoomInventory {
    private Map<String, Integer> inventory;
    public RoomInventory() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 5);
        inventory.put("Double Room", 3);
        inventory.put("Suite Room", 2);
    }
    public boolean isAvailable(String roomType) { return inventory.getOrDefault(roomType, 0) > 0; }
    public void decrement(String roomType) { inventory.put(roomType, inventory.get(roomType)-1); }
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
        while (queue.hasRequests()) {
            Reservation r = queue.pollRequest();
            String type = r.getRoomType();
            if (inventory.isAvailable(type)) {
                String roomId = generateRoomId(type);
                allocatedRooms.putIfAbsent(type, new HashSet<>());
                allocatedRooms.get(type).add(roomId);
                inventory.decrement(type);
                Reservation confirmedRes = new Reservation(r.getGuestName(), type, roomId);
                confirmed.add(confirmedRes);
                System.out.println("Reservation Confirmed: " + r.getGuestName() + " -> " + type + " [" + roomId + "]");
            } else {
                System.out.println("No availability for " + r.getGuestName() + " -> " + type);
            }
        }
        return confirmed;
    }

    private String generateRoomId(String type) {
        roomIdCounter++;
        return type.substring(0,2).toUpperCase() + roomIdCounter;
    }
}

class Service {
    private String name;
    private double cost;
    public Service(String name, double cost) { this.name = name; this.cost = cost; }
    public String getName() { return name; }
    public double getCost() { return cost; }
}

class AddOnServiceManager {
    private Map<String, List<Service>> serviceMap = new HashMap<>();
    public void addService(Reservation res, Service service) {
        serviceMap.putIfAbsent(res.getRoomId(), new ArrayList<>());
        serviceMap.get(res.getRoomId()).add(service);
    }
    public void displayServices(Reservation res) {
        List<Service> services = serviceMap.getOrDefault(res.getRoomId(), Collections.emptyList());
        System.out.println("Add-On Services for " + res.getGuestName() + " [" + res.getRoomId() + "]");
        double total = 0;
        for (Service s : services) {
            System.out.println("- " + s.getName() + " : " + s.getCost());
            total += s.getCost();
        }
        System.out.println("Total Add-On Cost: " + total);
        System.out.println();
    }
}

public class BookMyStayApp {
    public static void main(String[] args) {
        RoomInventory inventory = new RoomInventory();
        BookingQueue queue = new BookingQueue();
        queue.addRequest(new Reservation("Alice", "Single Room", ""));
        queue.addRequest(new Reservation("Bob", "Double Room", ""));
        queue.addRequest(new Reservation("Charlie", "Suite Room", ""));

        BookingService bookingService = new BookingService(inventory);
        List<Reservation> confirmed = bookingService.processBooking(queue);

        AddOnServiceManager addOnManager = new AddOnServiceManager();
        Service breakfast = new Service("Breakfast", 200);
        Service spa = new Service("Spa", 500);

        addOnManager.addService(confirmed.get(0), breakfast);
        addOnManager.addService(confirmed.get(1), breakfast);
        addOnManager.addService(confirmed.get(1), spa);

        for (Reservation res : confirmed) {
            addOnManager.displayServices(res);
        }
    }
}