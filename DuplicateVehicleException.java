/**
 * Thrown when attempting to park a vehicle whose license plate is already parked.
 */
public class DuplicateVehicleException extends ParkingException {
    private static final long serialVersionUID = 1L;

    public DuplicateVehicleException(String message) {
        super(message);
    }
}
