package ascii_art;

/**
 * Exception class for invalid operations
 */
public class InvalidOperationException extends Exception {
    /**
     * Constructor for InvalidOperationException
     * @param message The error message to be displayed
     */
    public InvalidOperationException(String message) {
        super(message);
    }
}
