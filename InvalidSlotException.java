/**
 * Thrown when a parking slot number is invalid, does not exist, or cannot undergo the requested state change.
 */
public class InvalidSlotException extends ParkingException {
    private static final long serialVersionUID = 1L;

    public InvalidSlotException(String message) {
        super(message);
    }

    public InvalidSlotException(String message, Throwable cause) {
        super(message, cause);
    }
}
