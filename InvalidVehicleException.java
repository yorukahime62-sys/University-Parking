/**
 * Thrown when vehicle details or vehicle type are invalid or incompatible with a slot.
 */
public class InvalidVehicleException extends ParkingException {
    private static final long serialVersionUID = 1L;

    public InvalidVehicleException(String message) {
        super(message);
    }
}
