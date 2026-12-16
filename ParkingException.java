/**
 * Base checked exception for errors in the university parking system.
 */
public class ParkingException extends Exception {
    private static final long serialVersionUID = 1L;

    public ParkingException(String message) {
        super(message);
    }

    public ParkingException(String message, Throwable cause) {
        super(message, cause);
    }
}
