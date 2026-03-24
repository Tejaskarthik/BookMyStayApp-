public class BookMyStayApp {

    public static void main(String[] args) {

        Room single = new SingleRoom();
        Room doubleRoom = new DoubleRoom();
        Room suite = new SuiteRoom();

        int singleAvailable = 5;
        int doubleAvailable = 3;
        int suiteAvailable = 2;

        System.out.println("===== Room Availability =====");

        System.out.println(single.getType());
        System.out.println("Beds: " + single.getBeds());
        System.out.println("Price: " + single.getPrice());
        System.out.println("Available: " + singleAvailable);
        System.out.println();

        System.out.println(doubleRoom.getType());
        System.out.println("Beds: " + doubleRoom.getBeds());
        System.out.println("Price: " + doubleRoom.getPrice());
        System.out.println("Available: " + doubleAvailable);
        System.out.println();

        System.out.println(suite.getType());
        System.out.println("Beds: " + suite.getBeds());
        System.out.println("Price: " + suite.getPrice());
        System.out.println("Available: " + suiteAvailable);
    }
}