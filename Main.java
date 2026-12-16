import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        parkingManager parkingSystem = new parkingManager();
        parkingSystem.loadOrInitializeSlots();
        int choice = 0;

        do {
            System.out.println("\n=====University Parking System=====");
            System.out.println("1. Display Available Parking Slots");
            System.out.println("2. Park a Vehicle");
            System.out.println("3. Unpark a Vehicle");
            System.out.println("4. Display Occupied Parking Slots");
            System.out.println("5. Display Parking Summary & History");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");
            if (!scanner.hasNextLine()) {
                break;
            }
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Please enter a number from 1 to 6.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.println();
                    parkingSystem.displayAvailableSlots();
                    break;
                case 2:
                    System.out.println();
                    try {
                        parkingSystem.parkVehicle(scanner);
                    } catch (InvalidVehicleException | DuplicateVehicleException | ParkingFullException | InvalidSlotException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (ParkingException e) {
                        System.out.println("Parking error: " + e.getMessage());
                    }
                    break;
                case 3:
                    System.out.println();
                    try {
                        parkingSystem.unparkVehicle(scanner);
                    } catch (InvalidSlotException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (ParkingException e) {
                        System.out.println("Unparking error: " + e.getMessage());
                    }
                    break;
                case 4:
                    System.out.println();
                    parkingSystem.displayOccupiedSlots();
                    break;
                case 5:
                    System.out.println();
                    parkingSystem.displayParkingSummaryAndHistory();
                    break;
                case 6:
                    parkingSystem.saveParkingData();
                    System.out.println();
                    System.out.println("Saved data. Exiting the system.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 6);

        scanner.close();
    }
}
