package ascii_art;

/**
 * This class represents an exception that is thrown when an error occurs during the addition of an image.
 * It extends the Exception class.
 */
public class AddIOException extends Exception {
    /**
     * Constructs an AddIOException with the specified error message.
     * @param message The error message to be displayed when the exception is thrown.
     */
    public AddIOException(String message) {
        super(message);
    }
}
