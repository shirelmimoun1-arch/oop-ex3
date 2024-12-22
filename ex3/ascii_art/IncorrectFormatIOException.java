package ascii_art;


/**
 * Exception class for incorrect format of the input file.
 */
public class IncorrectFormatIOException extends Exception {
    /**
     * Constructor for IncorrectFormatIOException.
     * @param message - The error message to be displayed.
     */
    public IncorrectFormatIOException(String message) {
        super(message);
    }
}
