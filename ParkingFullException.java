/**
 * Thrown when no parking slots are available for the requested vehicle type.
 */
public class ParkingFullException extends ParkingException {
    private static final long serialVersionUID = 1L;

    public ParkingFullException(String message) {
        super(message);
    }
}
