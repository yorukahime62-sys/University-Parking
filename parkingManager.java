import java.io.File;                        //file path
import java.io.FileInputStream;             //Read
import java.io.FileOutputStream;            //Write
import java.io.IOException;                 //handle errors
import java.io.ObjectInputStream;           //deserialize
import java.io.ObjectOutputStream;          //serialize
import java.time.LocalTime;                 //activity timestamp
import java.time.format.DateTimeFormatter;  //timestamp format
import java.util.ArrayDeque;                //double-ended queue for history
import java.util.ArrayList;                 //resizable list
import java.util.Collections;               //unmodifiable/empty collections
import java.util.Deque;                     //history queue interface
import java.util.HashSet;                   //unique license plates
import java.util.LinkedHashMap;             //ordered map lookups
import java.util.List;                      //list
import java.util.Locale;                    //uppercase conversion
import java.util.Map;                       //map interface
import java.util.Scanner;                   //Scan
import java.util.Set;                       //set interface
import java.util.TreeSet;                   //sorted display of plates


public class parkingManager {
    private static final String DATA_FILE = "parking_data.ser"; //filename
    private static final int MAX_HISTORY_ENTRIES = 50;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private List<ParkingSlot> parkingSlots;                     //collection of all slots
    private transient Map<Integer, ParkingSlot> slotByNumber;   //O(1) slot lookup by slot number
    private transient Map<String, List<ParkingSlot>> slotsByType; //slots grouped by vehicle type
    private transient Set<String> parkedLicensePlates;          //O(1) duplicate license plate tracking
    private transient Deque<String> parkingHistory;             //recent park/unpark activity log

    public parkingManager() {
        this.parkingSlots = new ArrayList<>();
        this.slotByNumber = new LinkedHashMap<>();
        this.slotsByType = new LinkedHashMap<>();
        this.parkedLicensePlates = new HashSet<>();
        this.parkingHistory = new ArrayDeque<>();
    }

    // Rebuilds transient map/set indexes from the persisted parkingSlots list
    private void rebuildCollections() {
        if (slotByNumber == null) {
            slotByNumber = new LinkedHashMap<>();
        } else {
            slotByNumber.clear();
        }
        if (slotsByType == null) {
            slotsByType = new LinkedHashMap<>();
        } else {
            slotsByType.clear();
        }
        if (parkedLicensePlates == null) {
            parkedLicensePlates = new HashSet<>();
        } else {
            parkedLicensePlates.clear();
        }
        if (parkingHistory == null) {
            parkingHistory = new ArrayDeque<>();
        }

        for (ParkingSlot slot : parkingSlots) {
            slotByNumber.put(slot.getSlotNumber(), slot);
            slotsByType.computeIfAbsent(slot.getVehicleType(), k -> new ArrayList<>()).add(slot);
            if (slot.isOccupied() && slot.getVehicle() != null) {
                parkedLicensePlates.add(slot.getVehicle().getLicensePlate().trim().toUpperCase(Locale.ROOT));
            }
        }
    }

    private void recordHistory(String message) {
        String entry = "[" + LocalTime.now().format(TIME_FORMAT) + "] " + message;
        if (parkingHistory.size() >= MAX_HISTORY_ENTRIES) {
            parkingHistory.removeFirst();
        }
        parkingHistory.addLast(entry);
    }

    private int findSlotByLicensePlate(String licensePlate) {
        for (ParkingSlot slot : slotByNumber.values()) {
            if (slot.isOccupied() && slot.getVehicle() != null
                    && slot.getVehicle().getLicensePlate().equalsIgnoreCase(licensePlate)) {
                return slot.getSlotNumber();
            }
        }
        return -1;
    }

    @SuppressWarnings("unchecked")                              //remove warning from printing
    public void loadOrInitializeSlots() {
        File file = new File(DATA_FILE);                        //file reference
        if (file.exists()) {                                    //check if file exist
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {     //opens file to read
                Object data = in.readObject(); //reads from file
                if (!(data instanceof List<?>)) {
                    throw new ClassCastException("Saved data does not contain a valid slot list.");
                }
                parkingSlots = (List<ParkingSlot>) data;
                rebuildCollections();
                return;
            } catch (IOException | ClassNotFoundException | ClassCastException e) { //prevents program crash
                System.out.println("Could not load saved data (" + e.getMessage() + "). Starting fresh.");
            }
        }
        initializeParkingSlots(); //when no file loaded, builds default slot
        saveParkingData();        //saves to serialization file after creation of slots
    }

    public void saveParkingData() { //writes to the file serialization
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(parkingSlots);
        } catch (IOException e) {
            System.out.println("Error saving parking data: " + e.getMessage());
        }
    }

    // 1 to 4 for motorcycles, 5 to 10 for cars
    public void initializeParkingSlots() {
        parkingSlots = new ArrayList<>();

        for (int i = 1; i <= 4; i++) {
            parkingSlots.add(new ParkingSlot(i, "Motorcycle"));
        }

        for (int i = 5; i <= 10; i++) {
            parkingSlots.add(new ParkingSlot(i, "Car"));
        }

        rebuildCollections();
    }

    public void displayAvailableSlots() {
        System.out.println("Available Parking Slots:");
        boolean anyAvailable = false;
        for (ParkingSlot slot : slotByNumber.values()) {
            if (!slot.isOccupied()) {   //only prints slot not occupied
                System.out.println("Slot Number: " + slot.getSlotNumber() + ", Vehicle Type: " + slot.getVehicleType());
                anyAvailable = true;
            }
        }
        if (!anyAvailable) {
            System.out.println("No available parking slots.");
        }
    }

    public void displayOccupiedSlots() {
        System.out.println("Occupied Parking Slots:");
        boolean anyOccupied = false;
        for (ParkingSlot slot : slotByNumber.values()) { //checks every slot
            if (slot.isOccupied()) {        //only those occupied
                System.out.println("Slot Number: " + slot.getSlotNumber() + ", Vehicle Type: " + slot.getVehicleType());
                slot.getVehicle().logVehicleDetails(); //calls polymorphic
                anyOccupied = true;
            }
        }
        if (!anyOccupied) {
            System.out.println("No parking slots are currently occupied.");
        }
    }

    public void displayParkingSummaryAndHistory() {
        System.out.println("Parking Summary:");
        for (Map.Entry<String, List<ParkingSlot>> entry : slotsByType.entrySet()) {
            List<ParkingSlot> slots = entry.getValue();
            int total = slots.size();
            int occupied = 0;
            for (ParkingSlot slot : slots) {
                if (slot.isOccupied()) {
                    occupied++;
                }
            }
            System.out.println(entry.getKey() + " Slots - Occupied: " + occupied
                    + ", Available: " + (total - occupied) + ", Total: " + total);
        }

        Set<String> sortedPlates = new TreeSet<>(parkedLicensePlates);
        System.out.println("Parked License Plates (" + sortedPlates.size() + "): "
                + (sortedPlates.isEmpty() ? "None" : String.join(", ", sortedPlates)));

        System.out.println("Recent Activity:");
        if (parkingHistory.isEmpty()) {
            System.out.println("No activity recorded in this session.");
        } else {
            for (String entry : parkingHistory) {
                System.out.println("  " + entry);
            }
        }
    }

    public void parkVehicle(Scanner scanner) throws ParkingException {
        System.out.print("Enter vehicle type (Motorcycle/Car): ");
        if (!scanner.hasNextLine()) {
            throw new InvalidVehicleException("No vehicle type input provided.");
        }
        String inputType = scanner.nextLine().trim();   //reads then trims space surrounding

        String vehicleType; //holding vehicle type
        if (inputType.equalsIgnoreCase("Motorcycle") || inputType.equalsIgnoreCase("M")) {
            vehicleType = "Motorcycle";
        } else if (inputType.equalsIgnoreCase("Car") || inputType.equalsIgnoreCase("C")) {
            vehicleType = "Car";
        } else {
            throw new InvalidVehicleException(
                    "Invalid vehicle type '" + inputType + "'. Please enter Motorcycle or Car.");
        }

        System.out.print("Enter license plate: ");
        if (!scanner.hasNextLine()) {
            throw new InvalidVehicleException("No license plate input provided.");
        }
        String licensePlate = scanner.nextLine().trim().toUpperCase(Locale.ROOT); //trims whitespace then CAPS
        if (licensePlate.isEmpty()) {
            throw new InvalidVehicleException("License plate cannot be empty.");
        }
        if (parkedLicensePlates.contains(licensePlate)) {
            int existingSlot = findSlotByLicensePlate(licensePlate);
            throw new DuplicateVehicleException(
                    "Vehicle " + licensePlate + " is already parked in slot number: " + existingSlot);
        }

        List<ParkingSlot> candidateSlots = slotsByType.getOrDefault(vehicleType, Collections.emptyList());
        ParkingSlot targetSlot = null;
        for (ParkingSlot slot : candidateSlots) { //search for first open slot of matching type
            if (!slot.isOccupied()) {
                targetSlot = slot;
                break;
            }
        }
        if (targetSlot == null) {
            throw new ParkingFullException("No available slots for " + vehicleType + ".");
        }

        System.out.print("Enter color: ");
        if (!scanner.hasNextLine()) {
            throw new InvalidVehicleException("No color input provided.");
        }
        String color = scanner.nextLine().trim();
        if (color.isEmpty()) {
            throw new InvalidVehicleException("Vehicle color cannot be empty.");
        }

        System.out.print("Enter model: ");
        if (!scanner.hasNextLine()) {
            throw new InvalidVehicleException("No model input provided.");
        }
        String model = scanner.nextLine().trim();
        if (model.isEmpty()) {
            throw new InvalidVehicleException("Vehicle model cannot be empty.");
        }

        Vehicle vehicle;
        if (vehicleType.equals("Motorcycle")) {
            vehicle = new Motorcycle(licensePlate, vehicleType, color, model);
        } else {
            vehicle = new car(licensePlate, vehicleType, color, model);
        }

        targetSlot.occupySlot(vehicle);
        parkedLicensePlates.add(licensePlate);
        recordHistory("Parked " + vehicleType + " (" + licensePlate + ") in slot #" + targetSlot.getSlotNumber());
        saveParkingData();
        vehicle.logVehicleDetails();
        System.out.println("Slot number: " + targetSlot.getSlotNumber());
    }

    public void unparkVehicle(Scanner scanner) throws ParkingException { //removes from park
        System.out.print("Enter slot number to unpark: ");
        if (!scanner.hasNextLine()) {
            throw new InvalidSlotException("No slot number input provided.");
        }

        int slotNumber;
        try {
            slotNumber = Integer.parseInt(scanner.nextLine().trim()); //trims surrounding space
        } catch (NumberFormatException e) { //catch invalid non-numeric input
            throw new InvalidSlotException("Invalid slot number. Please enter a valid integer.", e);
        }

        ParkingSlot slot = slotByNumber.get(slotNumber);
        if (slot == null) {
            throw new InvalidSlotException("Slot number " + slotNumber + " does not exist.");
        }

        Vehicle parkedVehicle = slot.getVehicle();
        slot.freeSlot(); //throws InvalidSlotException if already free
        if (parkedVehicle != null) {
            parkedLicensePlates.remove(parkedVehicle.getLicensePlate().trim().toUpperCase(Locale.ROOT));
            recordHistory("Unparked " + parkedVehicle.getVehicleType()
                    + " (" + parkedVehicle.getLicensePlate() + ") from slot #" + slotNumber);
        }
        saveParkingData(); //update the file
        System.out.println("Vehicle unparked from slot number: " + slotNumber);
    }
}
